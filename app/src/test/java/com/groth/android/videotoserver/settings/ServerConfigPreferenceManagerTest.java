package com.groth.android.videotoserver.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.SharedPreferences;

import com.groth.android.videotoserver.connection.ConnectionConfig;
import com.groth.android.videotoserver.connection.Server;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ServerConfigPreferenceManagerTest {

    private ServerConfigPreferenceManager manager;
    private FakeSharedPreferences preferences;

    @Before
    public void setUp() {
        manager = ServerConfigPreferenceManager.getInstance();
        preferences = new FakeSharedPreferences();
    }

    @Test
    public void emptyPreferences_returnEmptyServerListAndCurrentServer() {
        assertTrue(manager.getServerConfigFromDB(preferences).isEmpty());
        assertFalse(manager.getCurrentServerConfig(preferences).isPresent());
    }

    private static ConnectionConfig config(String name, String ip, int port) {
        Server server = new Server(name);
        server.setIp(ip);
        server.setPort(port);
        server.setXScreen(":0");
        server.setHostKey("host-key");

        ConnectionConfig config = new ConnectionConfig();
        config.setServer(server);
        config.setUser("thorsten");
        config.setPassword("secret");
        config.setPrivateKeyFile("/keys/id_rsa");
        config.setPassphrase("key-passphrase");
        config.setType(ConnectionConfig.ConnectionType.WAYLAND);
        config.setMouseSensitivity(100);
        return config;
    }

    @Test
    public void nullJsonValues_areTreatedAsEmpty() {
        preferences.edit()
                .putString("SERVER_LIST", "null")
                .putString("CURRENT_SERVER", "null")
                .apply();

        assertTrue(manager.getServerConfigFromDB(preferences).isEmpty());
        assertFalse(manager.getCurrentServerConfig(preferences).isPresent());
    }

    @Test
    public void serverListRoundTrip_preservesOrderAndValues() {
        ConnectionConfig first = config("Living room", "192.168.1.20", 22);
        ConnectionConfig second = config("Bedroom", "192.168.1.21", 2222);

        manager.store(Arrays.asList(first, second), preferences);
        List<ConnectionConfig> restored = manager.getServerConfigFromDB(preferences);

        assertEquals(Arrays.asList(first, second), restored);
    }

    @Test
    public void storeWritesServerListAsJson() {
        ConnectionConfig config = config("Living room", "192.168.1.20", 22);

        manager.store(Collections.singletonList(config), preferences);

        String storedJson = preferences.getString("SERVER_LIST", "");
        assertTrue(storedJson.contains("Living room"));
        assertTrue(storedJson.contains("192.168.1.20"));
        assertTrue(storedJson.contains("WAYLAND"));
    }

    @Test
    public void currentServerRoundTrip_preservesValues() {
        ConnectionConfig config = config("Living room", "192.168.1.20", 22);

        manager.setCurrentServerConfig(config, preferences);
        Optional<ConnectionConfig> restored = manager.getCurrentServerConfig(preferences);

        assertTrue(restored.isPresent());
        assertEquals(config, restored.get());
    }

    @Test
    public void currentServerOverwritesPreviousSelection() {
        ConnectionConfig first = config("Living room", "192.168.1.20", 22);
        ConnectionConfig second = config("Bedroom", "192.168.1.21", 2222);

        manager.setCurrentServerConfig(first, preferences);
        manager.setCurrentServerConfig(second, preferences);

        Optional<ConnectionConfig> restored = manager.getCurrentServerConfig(preferences);
        assertTrue(restored.isPresent());
        assertEquals(second, restored.get());
    }

    @Test
    public void storeReplacesExistingServerList() {
        ConnectionConfig first = config("Living room", "192.168.1.20", 22);
        ConnectionConfig second = config("Bedroom", "192.168.1.21", 2222);
        ConnectionConfig third = config("Office", "192.168.1.22", 2200);

        manager.store(Arrays.asList(first, second), preferences);
        manager.store(Collections.singletonList(third), preferences);

        List<ConnectionConfig> restored = manager.getServerConfigFromDB(preferences);
        assertEquals(java.util.Collections.singletonList(third), restored);
    }

    @Test
    public void malformedJsonValues_areTreatedAsEmpty() {
        preferences.edit()
                .putString("SERVER_LIST", "not valid json")
                .putString("CURRENT_SERVER", "{broken")
                .apply();

        assertTrue(manager.getServerConfigFromDB(preferences).isEmpty());
        assertFalse(manager.getCurrentServerConfig(preferences).isPresent());
    }

    private static final class FakeSharedPreferences implements SharedPreferences {

        private final Map<String, Object> values = new HashMap<>();

        @Override
        public Map<String, ?> getAll() {
            return new HashMap<>(values);
        }

        @Override
        public String getString(String key, String defValue) {
            Object value = values.get(key);
            return value instanceof String ? (String) value : defValue;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> defValues) {
            Object value = values.get(key);
            return value instanceof Set ? new HashSet<>((Set<String>) value) : defValues;
        }

        @Override
        public int getInt(String key, int defValue) {
            Object value = values.get(key);
            return value instanceof Integer ? (Integer) value : defValue;
        }

        @Override
        public long getLong(String key, long defValue) {
            Object value = values.get(key);
            return value instanceof Long ? (Long) value : defValue;
        }

        @Override
        public float getFloat(String key, float defValue) {
            Object value = values.get(key);
            return value instanceof Float ? (Float) value : defValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object value = values.get(key);
            return value instanceof Boolean ? (Boolean) value : defValue;
        }

        @Override
        public boolean contains(String key) {
            return values.containsKey(key);
        }

        @Override
        public SharedPreferences.Editor edit() {
            return new FakeEditor(values);
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(
                OnSharedPreferenceChangeListener listener) {
            // not needed for these tests
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(
                OnSharedPreferenceChangeListener listener) {
            // not needed for these tests
        }
    }

    private static final class FakeEditor implements SharedPreferences.Editor {

        private final Map<String, Object> values;
        private final Map<String, Object> pendingChanges = new HashMap<>();
        private final Set<String> removals = new HashSet<>();
        private boolean clearRequested;

        private FakeEditor(Map<String, Object> values) {
            this.values = values;
        }

        @Override
        public SharedPreferences.Editor putString(String key, String value) {
            pendingChanges.put(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor putStringSet(String key, Set<String> values) {
            pendingChanges.put(key, values == null ? null : new HashSet<>(values));
            return this;
        }

        @Override
        public SharedPreferences.Editor putInt(String key, int value) {
            pendingChanges.put(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor putLong(String key, long value) {
            pendingChanges.put(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor putFloat(String key, float value) {
            pendingChanges.put(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor putBoolean(String key, boolean value) {
            pendingChanges.put(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor remove(String key) {
            removals.add(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor clear() {
            clearRequested = true;
            return this;
        }

        @Override
        public boolean commit() {
            apply();
            return true;
        }

        @Override
        public void apply() {
            if (clearRequested) {
                values.clear();
            }
            for (String key : removals) {
                values.remove(key);
            }
            for (Map.Entry<String, Object> change : pendingChanges.entrySet()) {
                if (change.getValue() == null) {
                    values.remove(change.getKey());
                } else {
                    values.put(change.getKey(), change.getValue());
                }
            }
        }
    }
}
