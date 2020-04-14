package com.groth.android.videotoserver.buttonBar;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.FragmentManager;

import com.groth.android.videotoserver.R;

import java.util.HashMap;

import static com.groth.android.videotoserver.connection.ssh.SSHServerCommands.COMBI_MONITOR_START;
import static com.groth.android.videotoserver.connection.ssh.SSHServerCommands.COMBI_MONITOR_STOP;
import static com.groth.android.videotoserver.connection.ssh.SSHServerCommands.WZ_SOUND_OFF;
import static com.groth.android.videotoserver.connection.ssh.SSHServerCommands.WZ_SOUND_ON;

public class ButtonBar extends ServerButtonCollection implements View.OnLongClickListener {

    private Context context;
    private FragmentManager fragmentManager;
    private ViewGroup container;

    public ButtonBar(Context context, FragmentManager fragmentManager) {
        this.context = context;
        this.fragmentManager = fragmentManager;
    }

    public void setContainer(ViewGroup containerView) {
        container = containerView;
    }

    public void initButtonBar() {
        initNewButton(new ServerCommandButton(context, R.drawable.monitor_down_24dp, COMBI_MONITOR_START))
                .setOnLongClickListener(this);
        initNewButton(new ServerCommandButton(context, R.drawable.monitor_up_24dp, COMBI_MONITOR_STOP))
                .setOnLongClickListener(this);
        initNewButton(new ServerCommandButton(context, R.drawable.ic_launch_black_24dp, WZ_SOUND_ON))
                .setOnLongClickListener(this);
        initNewButton(new ServerCommandButton(context, R.drawable.ic_launch_black_24dp, WZ_SOUND_OFF))
                .setOnLongClickListener(this);
        getButtons().forEach(container::addView);
    }

    @Override
    public boolean onLongClick(View view) {
        HashMap<Integer, ServerCommandButton> buttonMap = getButtonHashMap();
        if (buttonMap.containsKey(view.getId())) {
            showButtonChangeDialog(buttonMap.get(view.getId()));
        }
        return false;
    }

    private void showButtonChangeDialog(ServerCommandButton serverCommandButton) {
        ButtonChangeDialog dialog = new ButtonChangeDialog(context, fragmentManager, serverCommandButton);

        dialog.show(fragmentManager, "some tag");
    }

    public Context getContext() {
        return context;
    }

    public FragmentManager getFragmentManager() {
        return fragmentManager;
    }
}
