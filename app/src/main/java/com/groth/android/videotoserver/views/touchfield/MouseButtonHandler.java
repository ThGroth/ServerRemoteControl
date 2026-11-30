package com.groth.android.videotoserver.views.touchfield;


import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.view.View;

import com.groth.android.videotoserver.R;
import com.groth.android.videotoserver.connection.ConnectionHandler;
import com.groth.android.videotoserver.connection.MouseClicks;
import com.groth.android.videotoserver.connection.ssh.SSHServerXorgCommands;
import com.groth.android.videotoserver.connection.ssh.ServerCommand;

public class MouseButtonHandler
        extends ContextWrapper
        implements View.OnClickListener, ServiceConnection, SSHServerXorgCommands {

    private ConnectionHandler serverConnectionService;
    private boolean serviceBound = false;

    public MouseButtonHandler(Context base) {
        super(base);
        connectService();
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.leftMouseButton) {
            handleMouseClick(MouseClicks.LEFT_CLICK);
        } else if (view.getId() == R.id.middleMouseButton) {
            handleMouseClick(MouseClicks.MIDDLE_CLICK);
        } else if (view.getId() == R.id.rightMouseButton) {
            handleMouseClick(MouseClicks.RIGHT_CLICK);
        }
    }

    private void handleMouseClick(MouseClicks type) {
        if (validateServerConnection() )
        {
            serverConnectionService.getConnection().mouseClick(type);
        }
    }

    private void handleServerCommand(ServerCommand cmd) {
        if (validateServerConnection() )
        {
            serverConnectionService.getConnection().sendShellCommand(cmd);
        }
    }

    private boolean validateServerConnection()
    {
        return serverConnectionService != null
                && serverConnectionService.getConnection() != null;
    }


    private void connectService()
    {
        Intent service = new Intent(this, ConnectionHandler.class);
        serviceBound = bindService(service, this,
                Context.BIND_AUTO_CREATE | Context.BIND_IMPORTANT);
    }

    public void unbind() {
        if (serviceBound) {
            unbindService(this);
            serviceBound = false;
        }
        serverConnectionService = null;
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        if (! (iBinder instanceof  ConnectionHandler.ConnectionHandlerBinder))
        {
            //TODO Error !
            return;
        }
        serverConnectionService = ((ConnectionHandler.ConnectionHandlerBinder) iBinder).getService();
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        serverConnectionService = null;
    }



}
