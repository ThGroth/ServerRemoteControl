package com.groth.android.videotoserver.buttonBar;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;

import androidx.appcompat.app.AlertDialog;
import androidx.preference.PreferenceManager;

import com.groth.android.videotoserver.ConnectionServiceListeners;
import com.groth.android.videotoserver.R;
import com.groth.android.videotoserver.connection.ConnectionHandler;
import com.groth.android.videotoserver.connection.ssh.SSHServerCommands;
import com.groth.android.videotoserver.connection.ssh.ServerCommand;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class SendCommandBar implements View.OnClickListener, ConnectionServiceListeners,
        View.OnLongClickListener, SSHServerCommands {



    public static final String PREFS_URL_HISTORY = "UrlHistory";
    private Context context;
    private Set<String> history;
    private AutoCompleteTextView inputText;
    private ImageButton sendButton;
    private CommandButtonState state;
    private ConnectionHandler connectionHandler;

    public SendCommandBar(Context context) {
        this.context = context;
        state = CommandButtonState.FIREFOX_URL;
        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(context);
        history = settings.getStringSet(PREFS_URL_HISTORY, new HashSet<>());
    }

    public void setEnabled(boolean activate) {
        sendButton.setEnabled(activate);
        sendButton.setAlpha(activate ? ServerCommandButton.ALPHA_ENABLED : ServerCommandButton.ALPHA_DISABLED);
        inputText.setEnabled(activate);
    }

    public void setSendButton(ImageButton givensendButton) {


        this.sendButton = givensendButton;

        if (connectionHandler == null) {
            setEnabled(false);
        }
        givensendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int i = 2;
                i++;
            }
        });
        //this.sendButton.setOnClickListener(this);
        // Some other widget seems to listen for focus change. So we need to catch the touch event.
        // Does not work either. Then we would need to calculate the long click by ourselves.
      /*  sendButton.setOnTouchListener(
                (View view, MotionEvent motionEvent) ->{
                    onClick(view);
                    return false;
                });*/
        this.sendButton.setOnLongClickListener(this);
    }


    public void setInputText(AutoCompleteTextView inputText) {
        this.inputText = inputText;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context, android.R.layout.simple_list_item_1,
                history.toArray(new String[history.size()]));
    }

    private void addUrlToHistory(String url) {
        if (!history.contains(url)) {
            history.add(url);
        }
    }

    @Override
    public void onClick(View view) {
        // only if Button is registered
        if (sendButton != null && sendButton.getId() == view.getId()) {
            addUrlToHistory(getInput());
            // only if connected
            if (connectionHandler != null && connectionHandler.getConnection() != null) {
                switch (state) {
                    case COMMAND:
                        connectionHandler.getConnection().sendShellCommand(
                                new ServerCommand(getInput(), false));
                        break;
                    case GUI_COMMAND:
                        connectionHandler.getConnection().sendShellCommand(
                                new ServerCommand(getInput(), true));
                        break;
                    case FIREFOX_URL:
                        connectionHandler.getConnection().sendShellCommand(SEND_URL(getInput()));
                }
            }
        }
    }

    private String getInput() {
        if (inputText != null) {
            return inputText.getText().toString();
        }
        return "";
    }

    @Override
    public void setServerConnectionService(ConnectionHandler connectionHandler) {
        this.connectionHandler = connectionHandler;
        setEnabled(true);
    }

    @Override
    public void onServiceStopped() {
        savePrefs();
        setEnabled(false);

    }

    private void savePrefs() {
        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = settings.edit();
        editor.putStringSet(PREFS_URL_HISTORY, history);

        editor.commit();
    }

    @Override
    public boolean onLongClick(View view) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setSingleChoiceItems(CommandButtonState.getCommandNames(),
                0,
                (dialogInterface, i) -> setState(CommandButtonState.getById(i)));
        builder.create().show();
        return true;
    }

    public void setState(CommandButtonState state) {
        this.state = state;
        sendButton.setImageDrawable(state.getDrawable(context));
    }


    private enum CommandButtonState {
        GUI_COMMAND(0, "Gui-Command", R.drawable.ic_gui_cmd_send),
        COMMAND(1, "Command", R.drawable.ic_cmd_send),
        FIREFOX_URL(2, "Url", R.drawable.ic_url_send);

        private static final Map<Integer, CommandButtonState> byId = new HashMap<Integer, CommandButtonState>();

        static {
            for (CommandButtonState e : CommandButtonState.values()) {
                if (byId.put(e.getId(), e) != null) {
                    throw new IllegalArgumentException("duplicate id: " + e.getId());
                }
            }
        }

        private String name;
        private int id;
        private int drawableResource;

        CommandButtonState(int id, String name, int drawableResource) {
            this.name = name;
            this.id = id;
            this.drawableResource = drawableResource;
        }

        public static CommandButtonState getById(int id) {
            return byId.get(id);
        }

        public static String[] getCommandNames() {
            return byId.values().stream().map(CommandButtonState::getName).toArray(String[]::new);
        }

        public String getName() {
            return name;
        }

        public Drawable getDrawable(Context context) {
            return context.getDrawable(this.drawableResource);
        }

        public int getId() {
            return id;
        }
    }
}
