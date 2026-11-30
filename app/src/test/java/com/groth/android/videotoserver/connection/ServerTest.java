package com.groth.android.videotoserver.connection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class ServerTest {

    private static Server server(String name, String ip, int port, String xScreen, String hostKey) {
        Server server = new Server(name);
        server.setIp(ip);
        server.setPort(port);
        server.setXScreen(xScreen);
        server.setHostKey(hostKey);
        return server;
    }

    @Test
    public void namedConstructor_setsName() {
        Server server = new Server("Living room");

        assertEquals("Living room", server.getName());
    }

    @Test
    public void toString_includesNameAndIp() {
        Server server = new Server("Living room");
        server.setIp("192.168.1.20");

        assertEquals("Living room (192.168.1.20)", server.toString());
    }

    @Test
    public void equalsAndHashCode_includeAllFields() {
        Server first = server("Living room", "192.168.1.20", 22, ":0", "host-key");
        Server second = server("Living room", "192.168.1.20", 22, ":0", "host-key");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void equals_detectsChangesToEachField() {
        Server original = server("Living room", "192.168.1.20", 22, ":0", "host-key");

        assertNotEquals(original, server("Bedroom", "192.168.1.20", 22, ":0", "host-key"));
        assertNotEquals(original, server("Living room", "192.168.1.21", 22, ":0", "host-key"));
        assertNotEquals(original, server("Living room", "192.168.1.20", 2222, ":0", "host-key"));
        assertNotEquals(original, server("Living room", "192.168.1.20", 22, ":1", "host-key"));
        assertNotEquals(original, server("Living room", "192.168.1.20", 22, ":0", "other-key"));
    }

    @Test
    public void defaultConstructor_usesEmptyNameAndDefaultXScreen() {
        Server server = new Server();

        assertEquals("", server.getName());
        assertEquals(":0", server.getXScreen());
        assertEquals(22, server.getPort());
    }
}
