package com.groth.android.videotoserver.connection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;

import org.junit.Test;

public class ConnectionConfigTest {

    @Test
    public void defaultConfig_usesFakeTypeAndDefaultSensitivity() {
        ConnectionConfig config = new ConnectionConfig();

        assertEquals(ConnectionConfig.ConnectionType.FAKE, config.getType());
        assertEquals(100, config.getMouseSensitivity());
        assertFalse(config.isKeyBased());
    }

    private static ConnectionConfig config() {
        Server server = new Server("Living room");
        server.setIp("192.168.1.20");
        server.setPort(2222);
        server.setXScreen(":1");
        server.setHostKey("host-key");

        ConnectionConfig config = new ConnectionConfig();
        config.setServer(server);
        config.setUser("thorsten");
        config.setPassword("secret");
        config.setPrivateKeyFile("/keys/id_rsa");
        config.setPassphrase("key-passphrase");
        config.setType(ConnectionConfig.ConnectionType.WAYLAND);
        config.setMouseSensitivity(150);
        return config;
    }

    @Test
    public void hostDelegatesToServer() {
        ConnectionConfig config = new ConnectionConfig();
        Server server = new Server("Living room");
        server.setIp("192.168.1.20");
        server.setPort(2222);
        config.setServer(server);

        assertEquals("192.168.1.20", config.getHostIP());
        assertEquals(2222, config.getHostPort());
        assertEquals("Living room (192.168.1.20)", config.toString());
        assertSame(server, config.getServer());
    }

    @Test
    public void isKeyBased_isFalseWithoutPrivateKeyFile() {
        ConnectionConfig config = new ConnectionConfig();

        assertFalse(config.isKeyBased());
    }

    @Test
    public void toString_isEmptyWithoutServer() {
        assertEquals("", new ConnectionConfig().toString());
    }

    @Test
    public void equalsAndHashCode_includeAllFields() {
        ConnectionConfig first = config();
        ConnectionConfig second = config();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void equals_detectsChangesToEachField() {
        ConnectionConfig original = config();

        ConnectionConfig changedServer = config();
        changedServer.getServer().setName("Bedroom");
        assertNotEquals(original, changedServer);

        ConnectionConfig changedUser = config();
        changedUser.setUser("other-user");
        assertNotEquals(original, changedUser);

        ConnectionConfig changedPassword = config();
        changedPassword.setPassword("other-password");
        assertNotEquals(original, changedPassword);

        ConnectionConfig changedKey = config();
        changedKey.setPrivateKeyFile("/keys/other_key");
        assertNotEquals(original, changedKey);

        ConnectionConfig changedType = config();
        changedType.setType(ConnectionConfig.ConnectionType.XORG);
        assertNotEquals(original, changedType);

        ConnectionConfig changedPassphrase = config();
        changedPassphrase.setPassphrase("other-passphrase");
        assertNotEquals(original, changedPassphrase);

        ConnectionConfig changedSensitivity = config();
        changedSensitivity.setMouseSensitivity(50);
        assertNotEquals(original, changedSensitivity);
    }

    @Test
    public void gsonRoundTrip_preservesAllFields() {
        ConnectionConfig original = config();
        Gson gson = new Gson();

        String json = gson.toJson(original);
        ConnectionConfig restored = gson.fromJson(json, ConnectionConfig.class);

        assertEquals(original, restored);
        assertEquals(original.getServer(), restored.getServer());
        assertEquals(original.getType(), restored.getType());
        assertEquals(original.getMouseSensitivity(), restored.getMouseSensitivity());
        assertEquals(original.getServerHostKey(), restored.getServerHostKey());
        assertEquals(original.getPassphrase(), restored.getPassphrase());
    }

    @Test
    public void dummyConfig_isFakeServerNamedDummy() {
        assertEquals(ConnectionConfig.ConnectionType.FAKE, ConnectionConfig.DUMMY_CONFIG.getType());
        assertEquals("Dummy", ConnectionConfig.DUMMY_CONFIG.getServer().getName());
    }

    @Test
    public void isKeyBased_isTrueOnlyForANonBlankPrivateKeyFile() {
        ConnectionConfig config = new ConnectionConfig();

        config.setPrivateKeyFile("/keys/id_rsa");
        assertTrue(config.isKeyBased());

        config.setPrivateKeyFile("");
        assertFalse(config.isKeyBased());

        config.setPrivateKeyFile("   ");
        assertFalse(config.isKeyBased());
    }
}
