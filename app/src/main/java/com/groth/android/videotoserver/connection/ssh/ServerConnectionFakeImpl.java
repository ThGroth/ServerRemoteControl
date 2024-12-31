package com.groth.android.videotoserver.connection.ssh;

import android.content.Context;

import com.groth.android.videotoserver.R;
import com.groth.android.videotoserver.connection.MouseClicks;
import com.groth.android.videotoserver.connection.ServerConnection;

public class ServerConnectionFakeImpl implements ServerConnection {

    private final ConnectionCallbacks callbackManager;
    private final Context context;

    private boolean connected = false;

    public ServerConnectionFakeImpl(final Context context, ConnectionCallbacks callbackManager) {
        this.context = context;
        this.callbackManager = callbackManager;
    }

    @Override
    public void connect() {
        connected = true;
        // register the channel and the session and start the worker thread.
        callbackManager.setupStatusPanel(com.groth.android.videotoserver.connection.ConnectionState.Connected,
                "Connected to Dummy Server");
        callbackManager.successfullyConnected();
    }

    @Override
    public void disconnect() {
        connected = false;
        callbackManager.setupStatusPanel(com.groth.android.videotoserver.connection.ConnectionState.ReadyToConnect,
                context.getString(R.string.status_not_connected));
    }

    @Override
    public ConnectionState getConnectionState() {
        return connected ? ConnectionState.CONNECTED : ConnectionState.UNCONNECTED;
    }

    @Override
    public void sendShellCommand(ServerCommand cmd) {
        //do nothing
    }

    @Override
    public void startWebBrowser(String url) {
        //do nothing
    }

    @Override
    public void sendText(String txt) {

    }

    @Override
    public void mouseMove(double dx, double dy) {

    }

    @Override
    public void mouseScroll(int dx, int dy) {

    }

    @Override
    public void mouseClick(MouseClicks button) {

    }
}
