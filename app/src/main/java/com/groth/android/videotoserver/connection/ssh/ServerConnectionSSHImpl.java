package com.groth.android.videotoserver.connection.ssh;

import static com.groth.android.videotoserver.connection.ServerConnection.ConnectionState.CONNECTED;
import static com.groth.android.videotoserver.connection.ServerConnection.ConnectionState.UNCONNECTED;

import android.content.Context;
import android.util.Log;

import com.groth.android.videotoserver.R;
import com.groth.android.videotoserver.connection.ConnectionConfig;
import com.groth.android.videotoserver.connection.ServerConnection;
import com.jcraft.jsch.Channel;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;


public abstract class ServerConnectionSSHImpl implements ServerConnection, SSHServerLinuxCommands {

    private static final String TAG = ServerConnectionSSHImpl.class.getName();
    // Large enough to absorb a burst of mouse-move commands without blocking the UI thread.
    static final int COMMAND_PIPE_SIZE = 64 * 1024;
    private final Context context;
    private final ConnectionCallbacks callbackManager;
    private volatile ConnectionThread connectionThread;

    private BufferedWriter cmdOutputStream;
    private PipedInputStream cmdInputStream;
    private volatile ConnectionState connectionState = UNCONNECTED;

    private ConnectionConfig connectionConfig = null;

    public ServerConnectionSSHImpl(final ConnectionConfig connectionConfig, final Context context,
                                   ConnectionCallbacks callbackManager)
    {
        this.connectionConfig = connectionConfig;
        this.callbackManager = callbackManager;
        this.context = context;


        PipedOutputStream pipedOutputStream = new PipedOutputStream();
        cmdOutputStream = new BufferedWriter(new OutputStreamWriter(pipedOutputStream));
        try {
            cmdInputStream = new PipedInputStream(pipedOutputStream, COMMAND_PIPE_SIZE);
        } catch (IOException e) {
            Log.e(TAG,"Error initializing command output stream",e);
        }
    }

    public void connect()
    {
        ConnectionAsyncTask connectionTask = new ConnectionAsyncTask(this,
                context, callbackManager, connectionConfig);
        connectionTask.execute();
        // The connection flag will be set by the Post Method of the AsyncTask.
    }

    public void startConnectionThread(Session session, Channel channel, PipedOutputStream sshCmdStream)
    {
        connectionThread = new ConnectionThread(session, channel, cmdInputStream, sshCmdStream);
        connectionThread.start();

    }

    @Override
    public void disconnect()
    {
        callbackManager.setupStatusPanel(com.groth.android.videotoserver.connection.ConnectionState.ReadyToConnect,
                context.getString(R.string.status_not_connected));
        connectionState = UNCONNECTED;
        if (connectionThread != null)
        {
            connectionThread.interrupt();
            connectionThread.disconnect();
            connectionThread = null;
        }
        closeCommandStreams();
    }

    private void closeCommandStreams() {
        if (cmdOutputStream != null) {
            try {
                cmdOutputStream.close();
            } catch (IOException e) {
                Log.w(TAG, "Error closing command output stream", e);
            }
            cmdOutputStream = null;
        }
        if (cmdInputStream != null) {
            try {
                cmdInputStream.close();
            } catch (IOException e) {
                Log.w(TAG, "Error closing command input stream", e);
            }
            cmdInputStream = null;
        }
    }

    @Override
    public ConnectionState getConnectionState()
    {
        if (connectionState.equals(CONNECTED) && cmdInputStream == null)
        {
            return UNCONNECTED;
        }
        else{
            return connectionState;
        }

    }

    @Override
    public void startWebBrowser(String url) {
        sendShellCommand(SEND_URL(url));
    }
    @Override
    public void sendShellCommand(ServerCommand cmd)
    {
        sendShellCommand(cmd.getCommand(),cmd.getWithGui());
    }

    public void sendShellCommand(String cmd, boolean withGUI, boolean withSudo) {
        if (withSudo) {
            cmd = "sudo -S -p '' " + cmd;
        }
        if (withGUI) {
            cmd = modifyCmdForDisplay(cmd);
        }
        if (connectionState.equals(CONNECTED) && cmdOutputStream != null) {
            try {
                cmdOutputStream.write(cmd);
                cmdOutputStream.newLine();
                cmdOutputStream.flush();
            } catch (IOException e) {
                Log.e(TAG, "error writing to output stream", e);
            }
        } else {
            Log.w(TAG, "Could not send Command due to missing connection.");
        }
    }
    public void sendShellCommand(String cmd, boolean withGUI) {
        if (withGUI)
        {
            cmd = modifyCmdForDisplay(cmd);
        }
        if (connectionState.equals(CONNECTED) && cmdOutputStream != null)
        {
            try {
                cmdOutputStream.write(cmd);
                cmdOutputStream.newLine();
                cmdOutputStream.flush();
            } catch (IOException e) {
                Log.e(TAG,"error writing to output stream",e);
            }
        }
        else
        {
            Log.w(TAG,"Could not send Command due to missing connection.");
        }
    }

    private String modifyCmdForDisplay(String cmd) {
        if (!cmd.startsWith("DISPLAY="))
        {
            cmd = "DISPLAY="+connectionConfig.getServer().getXScreen()+" "+cmd;
        }
        return cmd;
    }

    public ConnectionConfig getConnectionConfig() {
        return connectionConfig;
    }

    public Context getContext() {
        return context;
    }

    public void setIsConnected(ConnectionState state) {
        connectionState = state;
    }


    private class ConnectionThread extends Thread
    {
        private Session session = null;
        private Channel channel= null;
        private BufferedWriter sshWriter = null;
        private BufferedReader inputReader;
        private PipedOutputStream sshCmdStream;
        public ConnectionThread(Session session, Channel channel, InputStream inputStream, PipedOutputStream sshCmdStream)
        {
            super();

            this.session = session;
            this.channel = channel;
            this.inputReader = new BufferedReader(new InputStreamReader(inputStream));
            this.sshCmdStream = sshCmdStream;
        }

        @Override
        public void run() {
            String receivedCmd = null;
            try {
                while ((receivedCmd = inputReader.readLine()) != null)
                {
                    Log.d(TAG,"read: "+receivedCmd);
                    boolean status = sendShellCommand(receivedCmd);
                    if (!status) {
                        disconnect();
                        connectionState = UNCONNECTED;
                        return;
                    }
                    if ( Thread.currentThread().isInterrupted() )
                    {
                        Log.d(TAG,"connection Thread is interrupted!");
                        disconnect();
                        connectionState = UNCONNECTED;
                        return;
                    }
                }
                Log.d(TAG,"end of thread!");
                connectionState = UNCONNECTED;
            }
            catch (IOException e)
            {
                Log.e(TAG, "io error", e);
                disconnect();
                connectionState = UNCONNECTED;
            }
        }

        /**
         * Sends the given command.Checks if the connection is valid beforehand
         * if not tries to reconnect. If reconnects fails returns false, true in
         * all success cases
         *
         * @param cmd the command to send
         * @return true if send was successful
         */
        public boolean sendShellCommand(String cmd) {
            if (sshCmdStream != null && reconnectAndCheckConnection())
            {
                try {
                    cmd += "\r\n";
                    sshCmdStream.write(cmd.getBytes());
                    sshCmdStream.flush();
                    return true;

                } catch (IOException e) {
                    Log.e(TAG,"error sending cmd" + cmd, e);
                    return false;
                }
            }
            return false;
        }

        private BufferedWriter getWritter() {
            if (sshWriter == null)
            {
                try {
                    sshWriter = new BufferedWriter(new OutputStreamWriter(channel.getOutputStream()));
                }
                catch (IOException e) {
                    Log.e(TAG, "error getting output stream for ssh", e);
                }
            }
            return sshWriter;
        }

        private boolean reconnectAndCheckConnection() {
            if (session != null && channel != null)
            {
                try {
                    if (!session.isConnected()) {
                        //Reconnect Session
                        Log.i(TAG, "Reconnect Session");
                        session.connect();
                    }
                    if (!channel.isConnected()) {
                        // Reconnect Channel
                        Log.i(TAG, "Reconnect Channel");
                        channel.connect();
                    }
                    return true;
                } catch (JSchException e) {
                    Log.e(TAG,"error reconnecting to ssh session",e);
                    return false;
                }
            }
            return false;
        }


        public void disconnect() {
            if (channel != null && channel.isConnected())
            {
                channel.disconnect();
            }
            if (session != null && session.isConnected())
            {
                session.disconnect();
            }
        }
    }



}
