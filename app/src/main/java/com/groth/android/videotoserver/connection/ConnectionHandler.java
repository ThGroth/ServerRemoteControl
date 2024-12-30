package com.groth.android.videotoserver.connection;


import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

import com.groth.android.videotoserver.connection.ssh.ConnectionCallbacks;
import com.groth.android.videotoserver.connection.ssh.ServerConnectionFakeImpl;
import com.groth.android.videotoserver.connection.ssh.ServerConnectionSSHWaylandImpl;
import com.groth.android.videotoserver.connection.ssh.ServerXorgConnectionSSHXImpl;

public class ConnectionHandler extends Service
{
    private final IBinder binder = new ConnectionHandlerBinder();

    private ServerConnection connection;

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public void initNewConnection(ConnectionConfig connectionConfig, ConnectionCallbacks callbackManager,
                                  Context context)
    {
        switch (connectionConfig.getType()) {
            case WAYLAND:
                connection = new ServerConnectionSSHWaylandImpl(connectionConfig, context, callbackManager);
                return;
            case XORG:
                connection = new ServerXorgConnectionSSHXImpl(connectionConfig, context, callbackManager);
                return;
            case FAKE:
                connection = new ServerConnectionFakeImpl(context, callbackManager);
                return;
        }

    }

    public class ConnectionHandlerBinder extends Binder {
        public ConnectionHandler getService() {
            return ConnectionHandler.this;
        }
    }

    public ServerConnection getConnection() {
        return connection;
    }



}
