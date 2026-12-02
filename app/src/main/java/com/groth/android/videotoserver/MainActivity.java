package com.groth.android.videotoserver;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.IBinder;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.groth.android.videotoserver.buttonBar.ButtonBar;
import com.groth.android.videotoserver.buttonBar.SendCommandBar;
import com.groth.android.videotoserver.connection.ConnectionConfig;
import com.groth.android.videotoserver.connection.ConnectionHandler;
import com.groth.android.videotoserver.connection.ConnectionState;
import com.groth.android.videotoserver.connection.ServerConnection;
import com.groth.android.videotoserver.connection.ssh.ConnectionCallbacks;
import com.groth.android.videotoserver.settings.MainSettingsActivity;
import com.groth.android.videotoserver.settings.ServerConfigPreferenceManager;
import com.groth.android.videotoserver.views.touchfield.MouseButtonHandler;
import com.groth.android.videotoserver.views.touchfield.TouchfieldView;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MainActivity extends AppCompatActivity implements ServiceConnection, ConnectionCallbacks {

    private ConnectionHandler connectionHandler;
    private ButtonBar buttonBar;
    private SendCommandBar openPageBar;
    private MouseButtonHandler mouseButtonHandler;
    private boolean serviceBound = false;
    List<ConnectionServiceListeners> connectionServiceListenersList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);

        initOpenPageBar();
        initButtonBar();
        // Mouse buttons have their own handler
        mouseButtonHandler = new MouseButtonHandler(this);
        registerMouseButtons(mouseButtonHandler);

        checkPermissions();
        setupStatusPanel(ConnectionState.ServiceLoading,"");
        connectService();
    }

    private void initButtonBar() {
        buttonBar = new ButtonBar(this, getSupportFragmentManager());
        buttonBar.setContainer(findViewById(R.id.buttonBar));
        buttonBar.initButtonBar();
        connectionServiceListenersList.add(buttonBar);
    }

    private void initOpenPageBar() {
        openPageBar = new SendCommandBar(this);
        openPageBar.setInputText(findViewById(R.id.inputUrl));
        openPageBar.setSendButton(findViewById(R.id.cmdButtonContainer));
        connectionServiceListenersList.add(openPageBar);
    }

    @Override
    protected void onDestroy() {
        if (mouseButtonHandler != null) {
            mouseButtonHandler.unbind();
            mouseButtonHandler = null;
        }
        if (serviceBound) {
            unbindService(this);
            serviceBound = false;
        }
        super.onDestroy();
    }

    private void registerMouseButtons(MouseButtonHandler buttonClickHandler) {
        findViewById(R.id.leftMouseButton).setOnClickListener(buttonClickHandler);
        findViewById(R.id.middleMouseButton).setOnClickListener(buttonClickHandler);
        findViewById(R.id.rightMouseButton).setOnClickListener(buttonClickHandler);
    }

    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.INTERNET)
                != PackageManager.PERMISSION_GRANTED) {

            // Permission is not granted
            // Should we show an explanation?
            if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                    Manifest.permission.INTERNET)) {
                // Show an explanation to the user *asynchronously* -- don't block
                // this thread waiting for the user's response! After the user
                // sees the explanation, try again to request the permission.
            } else {
                // No explanation needed; request the permission
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.INTERNET},
                        10);
            }
        }
    }

    @Override
    public void setupStatusPanel(ConnectionState readyToConnect, String statusText) {
        TextView statusTextView = findViewById( R.id.StatusText );
        ProgressBar progress = findViewById( R.id.StatusProgress);

        switch (readyToConnect) {
            case ServiceLoading:
                statusTextView.setVisibility(View.VISIBLE);
                statusTextView.setText(R.string.status_not_connected);
                progress.setVisibility(View.VISIBLE);
                break;
            case ReadyToConnect:
                statusTextView.setVisibility(View.VISIBLE);
                statusTextView.setText( statusText );
                progress.setVisibility(View.INVISIBLE);
                break;
            case Connecting:
                progress.setVisibility(View.VISIBLE);
                statusTextView.setVisibility(View.VISIBLE);
                statusTextView.setText(statusText);
                break;
            case Connected:
                progress.setVisibility(View.INVISIBLE);
                statusTextView.setText(statusText);
                break;
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    /**
     * react to the user tapping/selecting an options menu item
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.settings) {
            Intent i = new Intent(this, MainSettingsActivity.class);
            startActivity(i);
            return true;
        }
        if (item.getItemId() == R.id.menu_connect) {
            setupConnection();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    private void connectService()
    {
        Intent service = new Intent(getApplicationContext(), ConnectionHandler.class);
        serviceBound = getApplicationContext().bindService(
                service, this, Context.BIND_AUTO_CREATE);
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        if (! (iBinder instanceof  ConnectionHandler.ConnectionHandlerBinder))
        {
            //TODO Error !
            return;
        }
        connectionHandler =
                ((ConnectionHandler.ConnectionHandlerBinder) iBinder).getService();
        TouchfieldView touchfield = findViewById(R.id.touchfield);
        if (touchfield != null) {
            touchfield.setServerConnectionService(connectionHandler);
        }
        setupStatusPanel(ConnectionState.ReadyToConnect,getString(R.string.readyToConnect));
    }

    private void setupConnection() {
        if (connectionHandler == null) {
            displayErrorMessage(getString(R.string.service_not_ready));
            return;
        }
        ServerConnection connection = connectionHandler.getConnection();
        if (connection != null)
        {
            connection.disconnect();
            notifyServiceStopped();
        }
        ServerConfigPreferenceManager manager = ServerConfigPreferenceManager.getInstance();
        Optional<ConnectionConfig> config = manager.getCurrentServerConfig(this);
        if ( config.isPresent() ) {
            connectionHandler.initNewConnection(config.get(), this, this);
            connection = connectionHandler.getConnection();
            if (connection.getConnectionState().equals(ServerConnection.ConnectionState.UNCONNECTED))
            {
                connection.connect();
            }
        }
        else {
            displayErrorMessage(getString(R.string.NoConnectionConfigAvailable));
        }
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        connectionHandler = null;
        notifyServiceStopped();
        setupStatusPanel(ConnectionState.ReadyToConnect,
                getString(R.string.status_not_connected));
    }

    private void notifyServiceStopped() {
        for (ConnectionServiceListeners listener : connectionServiceListenersList) {
            listener.onServiceStopped();
        }
    }


    @Override
    public void displayErrorMessage(String errorMsg) {
        Toast.makeText(this,errorMsg,Toast.LENGTH_LONG).show();
    }

    @Override
    public void successfullyConnected() {
        for (ConnectionServiceListeners listener : connectionServiceListenersList) {
            listener.setServerConnectionService(connectionHandler);
        }
    }
}
