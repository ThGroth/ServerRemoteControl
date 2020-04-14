package com.groth.android.videotoserver.settings;


import androidx.fragment.app.Fragment;

import com.groth.android.videotoserver.connection.ConnectionConfig;

import java.util.List;


public abstract class AbstractConnectionConfigChangeFragment extends Fragment {

    OnConnectionConfigChangeListener onConnectionChangeListener;

    public OnConnectionConfigChangeListener getOnConnectionChangeListener() {
        return onConnectionChangeListener;
    }

    public void setOnConnectionChangeListener(OnConnectionConfigChangeListener onConnectionChangeListener) {
        this.onConnectionChangeListener = onConnectionChangeListener;
    }

    public ConnectionConfig getCurrentConnectionConfig() {
        return getOnConnectionChangeListener().getCurrentConnectionConfig();
    }

    public List<ConnectionConfig> getConnectionConfigList() {
        return getOnConnectionChangeListener().getConnectionConfigList();
    }

    public interface OnConnectionConfigChangeListener {
        void onCurrentConnectionConfigChange(ConnectionConfig connectionConfig, boolean storeOnDB);
        ConnectionConfig newCurrentConnectionConfig();
        void onConnectionConfigAdded(ConnectionConfig connectionConfig);
        ConnectionConfig getCurrentConnectionConfig();
        List<ConnectionConfig> getConnectionConfigList();
    }


}
