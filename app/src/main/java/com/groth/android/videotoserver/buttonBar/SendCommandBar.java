package com.groth.android.videotoserver.buttonBar;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;

import androidx.appcompat.app.AlertDialog;
import androidx.preference.PreferenceManager;

import com.groth.android.videotoserver.ConnectionServiceListeners;
import com.groth.android.videotoserver.R;
import com.groth.android.videotoserver.connection.ConnectionHandler;
import com.groth.android.videotoserver.connection.ssh.ServerCommand;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class SendCommandBar implements View.OnClickListener, ConnectionServiceListeners,
        View.OnLongClickListener {



    public static final String PREFS_URL_HISTORY = "UrlHistory";
    private Context context;
    private Set<String> history;
    private ArrayAdapter<String> historyAdapter;
    private AutoCompleteTextView inputText;
    private ImageButton sendButton;
    private CommandButtonState state;
    private ConnectionHandler connectionHandler;

    public SendCommandBar(Context context) {
        this.context = context;
        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(context);
        Set<String> storedHistory = settings.getStringSet(PREFS_URL_HISTORY, new HashSet<>());
        history = storedHistory == null ? new HashSet<>() : new HashSet<>(storedHistory);
    }

    public void setEnabled(boolean activate) {
        sendButton.setEnabled(activate);
        sendButton.setAlpha(activate ? ServerCommandButton.ALPHA_ENABLED : ServerCommandButton.ALPHA_DISABLED);
        inputText.setEnabled(activate);
    }

    public void setSendButton(ViewGroup container) {
        sendButton = new ImageButton(context);
        TypedValue outValue = new TypedValue();
        context.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outValue, true);
        sendButton.setBackgroundResource(outValue.resourceId);
        setState(CommandButtonState.COMMAND);
        container.addView(sendButton);

        if (connectionHandler == null) {
            setEnabled(false);
        }
        sendButton.setOnClickListener(this);
        sendButton.setOnLongClickListener(this);
        // initial State is: Send Text
        setState(CommandButtonState.SEND_TEXT);
    }


    public void setInputText(AutoCompleteTextView inputText) {
        this.inputText = inputText;
        historyAdapter = new ArrayAdapter<>(
                context, android.R.layout.simple_list_item_1,
                new ArrayList<>(history));
        inputText.setAdapter(historyAdapter);
    }

    private void addUrlToHistory(String url) {
        String value = url == null ? "" : url.trim();
        if (value.isEmpty() || !history.add(value)) {
            return;
        }
        if (historyAdapter != null) {
            historyAdapter.add(value);
        }
        savePrefs();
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
        editor.putStringSet(PREFS_URL_HISTORY, new HashSet<>(history));
        editor.apply();
    }

    @Override
    public boolean onLongClick(View view) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        int checkedItem = state == null ? 0 : state.getId();
        builder.setSingleChoiceItems(CommandButtonState.getCommandNames(),
                checkedItem,
                (dialogInterface, i) -> {
                    setState(CommandButtonState.getById(i));
                    dialogInterface.dismiss();
                });
        builder.create().show();
        return true;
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
                        connectionHandler.getConnection().startWebBrowser(getInput());
                        break;
                    case SEND_TEXT:
                        connectionHandler.getConnection().sendText(getInput());
                        break;
                    default:

                }
            }
        }
    }

    public void setState(CommandButtonState state) {
        this.state = state;
        if (sendButton != null) {
            sendButton.setImageDrawable(state.getDrawable(context));
        }
    }


    enum CommandButtonState {
        GUI_COMMAND(0, "Gui-Command", R.drawable.ic_gui_cmd_send),
        COMMAND(1, "Command", R.drawable.ic_cmd_send),
        FIREFOX_URL(2, "Url", R.drawable.ic_url_send),
        SEND_TEXT(3, "Text", R.drawable.ic_cmd_text);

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
            // values() preserves declaration order, which is also the order of the ids.
            return Arrays.stream(values()).map(CommandButtonState::getName).toArray(String[]::new);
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
