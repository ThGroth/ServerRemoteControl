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

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.ArrayDeque;


public abstract class ServerConnectionSSHImpl implements ServerConnection, SSHServerLinuxCommands {

    private static final String TAG = ServerConnectionSSHImpl.class.getName();
    private final Context context;
    private final ConnectionCallbacks callbackManager;
    private volatile ConnectionThread connectionThread;

    private final ArrayDeque<QueuedCommand> commandQueue = new ArrayDeque<>();
    private final Object commandQueueLock = new Object();
    private volatile ConnectionState connectionState = UNCONNECTED;

    private ConnectionConfig connectionConfig = null;

    public ServerConnectionSSHImpl(final ConnectionConfig connectionConfig, final Context context,
                                   ConnectionCallbacks callbackManager)
    {
        this.connectionConfig = connectionConfig;
        this.callbackManager = callbackManager;
        this.context = context;
    }

    public void connect()
    {
        ConnectionAsyncTask connectionTask = new ConnectionAsyncTask(this,
                context, callbackManager, connectionConfig);
        connectionTask.execute();
        // The connection flag will be set by the Post Method of the AsyncTask.
    }

    public void startConnectionThread(Session session, Channel channel)
    {
        connectionThread = new ConnectionThread(session, channel);
        connectionThread.start();

    }

    @Override
    public void disconnect()
    {
        callbackManager.setupStatusPanel(com.groth.android.videotoserver.connection.ConnectionState.ReadyToConnect,
                context.getString(R.string.status_not_connected));
        connectionState = UNCONNECTED;
        synchronized (commandQueueLock) {
            commandQueue.clear();
            commandQueueLock.notifyAll();
        }
        if (connectionThread != null)
        {
            connectionThread.interrupt();
            connectionThread.disconnect();
            connectionThread = null;
        }
    }

    @Override
    public ConnectionState getConnectionState()
    {
        return connectionState;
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
        if (connectionState.equals(CONNECTED)) {
            enqueueCommand(new QueuedCommand(cmd));
        } else {
            Log.w(TAG, "Could not send Command due to missing connection.");
        }
    }

    public void sendShellCommand(String cmd, boolean withGUI) {
        sendShellCommand(cmd, withGUI, false);
    }

    /**
     * Queues a relative mouse move. Consecutive moves are merged into one pending command,
     * so a fast drag cannot build up a backlog that delays the drag release.
     */
    protected void enqueueMouseMove(double dx, double dy) {
        if (!connectionState.equals(CONNECTED)) {
            Log.w(TAG, "Could not send mouse move due to missing connection.");
            return;
        }
        synchronized (commandQueueLock) {
            QueuedCommand last = commandQueue.peekLast();
            if (last != null && last.mouseMove) {
                last.dx += dx;
                last.dy += dy;
            } else {
                commandQueue.addLast(new QueuedCommand(dx, dy));
            }
            commandQueueLock.notifyAll();
        }
    }

    private void enqueueCommand(QueuedCommand command) {
        synchronized (commandQueueLock) {
            commandQueue.addLast(command);
            commandQueueLock.notifyAll();
        }
    }

    /**
     * Sends a command ahead of pending mouse movement. Used for drag release, so the
     * remote button is never held down while a queue of stale moves drains.
     */
    protected void sendUrgentShellCommand(ServerCommand command) {
        String text = command.getCommand();
        if (command.getWithGui()) {
            text = modifyCmdForDisplay(text);
        }
        if (!connectionState.equals(CONNECTED)) {
            Log.w(TAG, "Could not send urgent Command due to missing connection.");
            return;
        }
        synchronized (commandQueueLock) {
            // Pending moves are no longer relevant once the drag is over.
            commandQueue.removeIf(queued -> queued.mouseMove);
            commandQueue.addFirst(new QueuedCommand(text));
            commandQueueLock.notifyAll();
        }
    }

    private String formatQueuedCommand(QueuedCommand queued) {
        if (!queued.mouseMove) {
            return queued.command;
        }
        ServerCommand command = createMouseMoveCommand(queued.dx, queued.dy);
        String text = command.getCommand();
        return command.getWithGui() ? modifyCmdForDisplay(text) : text;
    }

    /**
     * Builds the backend-specific relative mouse-move command.
     */
    protected abstract ServerCommand createMouseMoveCommand(double dx, double dy);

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


    private static class QueuedCommand {
        private final boolean mouseMove;
        private final String command;
        private double dx;
        private double dy;

        private QueuedCommand(String command) {
            this.mouseMove = false;
            this.command = command;
        }

        private QueuedCommand(double dx, double dy) {
            this.mouseMove = true;
            this.command = null;
            this.dx = dx;
            this.dy = dy;
        }
    }

    private class ConnectionThread extends Thread
    {
        private final Session session;
        private final Channel channel;
        private BufferedWriter sshWriter;

        public ConnectionThread(Session session, Channel channel)
        {
            super();

            this.session = session;
            this.channel = channel;
        }

        @Override
        public void run() {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    QueuedCommand queued;
                    synchronized (commandQueueLock) {
                        while (commandQueue.isEmpty()
                                && !Thread.currentThread().isInterrupted()) {
                            commandQueueLock.wait();
                        }
                        if (Thread.currentThread().isInterrupted()) {
                            break;
                        }
                        queued = commandQueue.removeFirst();
                    }

                    String cmd = formatQueuedCommand(queued);
                    Log.d(TAG, "sending: " + cmd);
                    if (!sendShellCommand(cmd)) {
                        disconnect();
                        connectionState = UNCONNECTED;
                        return;
                    }
                }
                Log.d(TAG, "connection thread stopped");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException e) {
                Log.e(TAG, "connection thread error", e);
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
            if (channel != null && reconnectAndCheckConnection())
            {
                try {
                    if (sshWriter == null) {
                        sshWriter = new BufferedWriter(new OutputStreamWriter(channel.getOutputStream()));
                    }
                    sshWriter.write(cmd);
                    sshWriter.newLine();
                    sshWriter.flush();
                    return true;

                } catch (IOException e) {
                    Log.e(TAG,"error sending cmd" + cmd, e);
                    sshWriter = null;
                    return false;
                }
            }
            return false;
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
