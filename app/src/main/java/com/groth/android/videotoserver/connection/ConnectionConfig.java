package com.groth.android.videotoserver.connection;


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
    private double mouseSensitivity = 0.7D;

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

    public double getMouseSensitivity() {
        return mouseSensitivity;
    }

    public void setMouseSensitivity(double mouseSensitivity) {
        this.mouseSensitivity = mouseSensitivity;
    }

    public Boolean isKeyBased()
    {
        return privateKeyFile != null; //TODO!
    }

    @Override
    public String toString() {
        return server.toString();
    }

    public String getServerHostKey() {
        return server.getHostKey();
    }

    public void setPassphrase(String passphrase) {
        this.passphrase = passphrase;
    }

    public String getPassphrase() {
        return passphrase;
    }


    public enum ConnectionType {
        FAKE, SSH
    }
}
