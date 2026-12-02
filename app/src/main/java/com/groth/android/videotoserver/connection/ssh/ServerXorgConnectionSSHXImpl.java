package com.groth.android.videotoserver.connection.ssh;

import android.content.Context;

import com.groth.android.videotoserver.connection.ConnectionConfig;
import com.groth.android.videotoserver.connection.MouseClicks;


public class ServerXorgConnectionSSHXImpl extends ServerConnectionSSHImpl implements SSHServerXorgCommands {

    public ServerXorgConnectionSSHXImpl(final ConnectionConfig connectionConfig, final Context context,
                                        ConnectionCallbacks callbackManager) {
        super(connectionConfig, context, callbackManager);
    }

    @Override
    public void sendText(String txt) {
        sendShellCommand(SEND_TEXT(txt));
    }

    @Override
    public void mouseMove(double dx, double dy) {
        double factor = getConnectionConfig().getMouseSensitivity() / 100.0D;

        enqueueMouseMove(factor * dx, factor * dy);
    }

    @Override
    protected ServerCommand createMouseMoveCommand(double dx, double dy) {
        return MOUSE_MOVE_RELATIVE(dx, dy);
    }

    @Override
    public void mouseScroll(int dx, int dy) {

    }

    @Override
    public void mouseClick(MouseClicks button) {
        if (button.equals(MouseClicks.RIGHT_CLICK)) {
            sendShellCommand(MOUSE_CLICK_RIGHT);
        } else if (button.equals(MouseClicks.MIDDLE_CLICK)) {
            sendShellCommand(MOUSE_CLICK_MIDDLE);
        } else if (button.equals(MouseClicks.DRAG_CLICK_HOLD)) {
            sendShellCommand(MOUSE_LEFT_DOWN);
        } else if (button.equals(MouseClicks.DRAG_CLICK_RELEASE)) {
            sendUrgentShellCommand(MOUSE_LEFT_UP);
        } else {
            sendShellCommand(MOUSE_CLICK_LEFT);
        }
    }

    @Override
    public ServerCommand SEND_URL(String url) {
        return super.SEND_URL(url);
    }
}

