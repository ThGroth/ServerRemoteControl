package com.groth.android.videotoserver.connection.ssh;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.groth.android.videotoserver.R;
import com.groth.android.videotoserver.connection.ConnectionConfig;
import com.groth.android.videotoserver.connection.ConnectionState;
import com.jcraft.jsch.Channel;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;

public class ConnectionAsyncTask extends AsyncTask<Void , Void , Boolean> {

    private static final String TAG = ConnectionAsyncTask.class.getName();

    // The shell channel output is never used by the app. It has to be consumed anyway,
    // otherwise the SSH flow-control window fills up (the shell echoes every command) and
    // the connection stalls under command bursts such as a drag/mouse-move stream.
    private static final OutputStream DISCARD_OUTPUT = new OutputStream() {
        @Override
        public void write(int b) {
        }

        @Override
        public void write(byte[] b, int off, int len) {
        }
    };

    private Session sshSession;
    private String errorMsg = "";
    private final ServerConnectionSSHImpl callingConnectionImpl;

    private PipedOutputStream cmdStream;
    private final ConnectionCallbacks connectionCallbackManager;
    private final Context context;
    private final ConnectionConfig connectionConfig;

    private Channel channel;


    public ConnectionAsyncTask(ServerConnectionSSHImpl connectionImp,
                               final Context context,
                               final ConnectionCallbacks connectionCallbackManager,
                               final ConnectionConfig connectionConfig)
    {
        this.context = context;
        this.connectionCallbackManager = connectionCallbackManager;
        this.connectionConfig = connectionConfig;
        this.callingConnectionImpl = connectionImp;
    }


    /*
        During connect show some status indication.
         */
    @Override
    protected void onPreExecute()
    {
        super.onPreExecute();
        String text = context.getResources().getString(R.string.status_connecting);
        connectionCallbackManager.setupStatusPanel(ConnectionState.Connecting,
                String.format(text, connectionConfig.getServer().toString() ));
    }

    /*
    After trying to connect hide the progress bar and update the connection status.
     */
    @Override
    protected void onPostExecute(Boolean result)
    {
        super.onPostExecute(result);

        // and update the status text:
        if (Boolean.TRUE.equals(result))
        {
            // register the channel and the session and start the worker thread.
            callingConnectionImpl.startConnectionThread(sshSession,channel,cmdStream);
            callingConnectionImpl.setIsConnected(ServerConnectionSSHImpl.ConnectionState.CONNECTED);
            String text = context.getResources().getString(R.string.status_connected);
            connectionCallbackManager.setupStatusPanel(ConnectionState.Connected,
                    String.format(text, connectionConfig.getServer().toString() ));
            connectionCallbackManager.successfullyConnected();
        }
        else {
            String text = context.getResources().getString(R.string.readyToConnect);
            connectionCallbackManager.setupStatusPanel(ConnectionState.ReadyToConnect,text );
            connectionCallbackManager.displayErrorMessage(errorMsg);
            callingConnectionImpl.setIsConnected(ServerConnectionSSHImpl.ConnectionState.FAILURE);
        }

    }



    @Override
    protected Boolean doInBackground(Void... args) // args not used
    {
        JSch jsch = new JSch();
        // Handle known hosts
        /*
        try
        {
            jsch.setKnownHosts(new ByteArrayInputStream(new byte[8192]));
            String hostKey = connectionConfig.getServerHostKey();
            jsch.getHostKeyRepository()
                .add(new HostKey(hostKey, Base64.getDecoder().decode(hostKey.getBytes())), null);
        } catch (JSchException e) {
            Log.w(TAG,"Failed to add host key.");
        } */
        /* temporary until hostKey management is implemented */
        jsch.setConfig("StrictHostKeyChecking", "no");
        if ( connectionConfig.isKeyBased() ) {
            try {
                if (connectionConfig.getPassphrase() != null
                        && !connectionConfig.getPassphrase().isEmpty()) {
                    jsch.addIdentity(connectionConfig.getPrivateKeyFile(), connectionConfig.getPassphrase());
                } else {
                    jsch.addIdentity(connectionConfig.getPrivateKeyFile());
                }
            } catch (JSchException e) {
                Log.w(TAG, "Adding identity failed.");
                Log.w(TAG, Log.getStackTraceString(e));
            }
        }

        try {
            sshSession=jsch.getSession(connectionConfig.getUser(),
                    connectionConfig.getHostIP(),
                    connectionConfig.getHostPort());
        } catch (JSchException e) {
            Log.w(TAG,"loading Session failed.");
            Log.w(TAG,Log.getStackTraceString(e));
            errorMsg = e.getLocalizedMessage();
            return Boolean.FALSE;
        }
        //Set password if not key file based
        if (!connectionConfig.isKeyBased())
        {
            sshSession.setPassword(connectionConfig.getPassword());
        }
        try{
            Log.d(TAG,"Connecting to " + connectionConfig);
            sshSession.connect();

            channel = sshSession.openChannel("shell");
            PipedInputStream in = new PipedInputStream(ServerConnectionSSHImpl.COMMAND_PIPE_SIZE);
            try {
                cmdStream = new PipedOutputStream(in);
            } catch (IOException e)
            {
                Log.e(TAG,"Error init comand stream",e);
                errorMsg = e.getLocalizedMessage();
                disconnectQuietly();
                return Boolean.FALSE;
            }
            channel.setInputStream(in);
            // Drain stdout/stderr so the remote window cannot fill and block the shell.
            channel.setOutputStream(DISCARD_OUTPUT);
            channel.setExtOutputStream(DISCARD_OUTPUT);
            channel.connect(3000);
        }
        catch( JSchException e){
            Log.w(TAG,"Connection failed.");
            Log.w(TAG,Log.getStackTraceString(e));
            errorMsg = e.getLocalizedMessage();
            disconnectQuietly();
            return Boolean.FALSE;
        }
        if (!sshSession.isConnected()) {
            disconnectQuietly();
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    private void disconnectQuietly() {
        try {
            if (channel != null && channel.isConnected()) {
                channel.disconnect();
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "Error disconnecting channel after failed connect.", e);
        }
        try {
            if (sshSession != null && sshSession.isConnected()) {
                sshSession.disconnect();
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "Error disconnecting session after failed connect.", e);
        }
    }
}
