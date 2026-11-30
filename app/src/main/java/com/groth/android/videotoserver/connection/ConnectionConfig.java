package com.groth.android.videotoserver.connection;


import java.util.Objects;

public class ConnectionConfig {

    public static ConnectionConfig DUMMY_CONFIG = new ConnectionConfig();

    static {
        DUMMY_CONFIG.setType(ConnectionType.FAKE);
        DUMMY_CONFIG.setServer(new Server("Dummy"));
    }

    private Server server;
    private String user;
    private String password;
    private String privateKeyFile;
    private ConnectionType type = ConnectionType.FAKE;
    /*
    Passphrase to access private Key
     */
    private String passphrase;

    /*
        Factor for sensitivity of mouse movement. Default is 1 that meaning every pixel movement
        on the controlling device will move the mouse on one Pixel on the controlled device.
         */
    private int mouseSensitivity = 100;

    public Server getServer() {
        return server;
    }

    public void setServer(Server server) {
        this.server = server;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPrivateKeyFile() {
        return privateKeyFile;
    }

    public void setPrivateKeyFile(String privateKeyFile) {
        this.privateKeyFile = privateKeyFile;
    }

    public String getHostIP() {
        return server.getIp();
    }

    public int getHostPort() {
        return server.getPort();
    }

    public ConnectionType getType() {
        return type;
    }

    public void setType(ConnectionType type) {
        this.type = type;
    }

    public int getMouseSensitivity() {
        return mouseSensitivity;
    }

    public void setMouseSensitivity(int mouseSensitivity) {
        this.mouseSensitivity = mouseSensitivity;
    }

    public Boolean isKeyBased()
    {
        return privateKeyFile != null && !privateKeyFile.trim().isEmpty();
    }

    @Override
    public String toString() {
        return server == null ? "" : server.toString();
    }

    public String getServerHostKey() {
        return server == null ? null : server.getHostKey();
    }


    public void setPassphrase(String passphrase) {
        this.passphrase = passphrase;
    }

    public String getPassphrase() {
        return passphrase;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ConnectionConfig)) return false;
        ConnectionConfig that = (ConnectionConfig) o;
        return mouseSensitivity == that.mouseSensitivity &&
                Objects.equals(server, that.server) &&
                Objects.equals(user, that.user) &&
                Objects.equals(password, that.password) &&
                Objects.equals(privateKeyFile, that.privateKeyFile) &&
                type == that.type &&
                Objects.equals(passphrase, that.passphrase);
    }

    @Override
    public int hashCode() {
        return Objects.hash(server, user, password, privateKeyFile, type, passphrase, mouseSensitivity);
    }

    public enum ConnectionType implements Comparable<ConnectionType> {
        FAKE, XORG, WAYLAND
    }
}
