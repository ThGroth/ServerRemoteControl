package com.groth.android.videotoserver.buttonBar;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.appcompat.widget.AppCompatImageButton;

import com.groth.android.videotoserver.connection.ssh.ServerCommand;
import com.maltaisn.icondialog.IconHelper;

public class ServerCommandButton extends AppCompatImageButton {

    private ServerCommand command;
    private int iconId;



    public static final float ALPHA_ENABLED = 1F;
    public static final float ALPHA_DISABLED = 0.15F;


    public ServerCommandButton(Context context) {
        super(context);
        command = ServerCommand.EMPTY;
    }

    public ServerCommandButton(Context context, ServerCommand command) {
        super(context);
        this.command = command;
    }

    public ServerCommandButton(Context context, int imageRes, ServerCommand cmd) {
        this(context, cmd);
        this.setImageResource(imageRes);
    }

    public ServerCommandButton(Context context, Drawable drawable, ServerCommand cmd) {
        this(context, cmd);
        this.setImageDrawable(drawable);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setAlpha(enabled ? ALPHA_ENABLED : ALPHA_DISABLED);
    }


    public ServerCommand getCommand() {
        return command;
    }

    public void setCommand(ServerCommand command) {
        this.command = command;
    }

    public void loadDrawableFromIcon() {
        IconHelper helper = IconHelper.getInstance(getContext());
        this.setImageDrawable(helper.getIcon(getIconId()).getDrawable(getContext()));
    }

    public int getIconId() {
        return iconId;
    }

    public void setIconId(int iconId) {
        this.iconId = iconId;
    }

}
