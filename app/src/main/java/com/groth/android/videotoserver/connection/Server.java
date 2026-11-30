package com.groth.android.videotoserver.connection;

import java.util.Objects;

public class Server {

    private String name;

    private String ip;

    private String hostKey;

    private String xScreen = ":0"; // Unix Screen for content


    private int port = 22;

    public Server(String name) {
        this.name = name;
    }

    public Server() {
        this("");
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getXScreen() {
        return xScreen;
    }

    public void setXScreen(String xScreen) {
        this.xScreen = xScreen;
    }

    public String getHostKey() {
        return hostKey;
    }

    public void setHostKey(String hostKey) {
        this.hostKey = hostKey;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Server)) return false;
        Server server = (Server) o;
        return port == server.port &&
                Objects.equals(name, server.name) &&
                Objects.equals(ip, server.ip) &&
                Objects.equals(hostKey, server.hostKey) &&
                Objects.equals(xScreen, server.xScreen);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, ip, hostKey, xScreen, port);
    }

    @Override
    public String toString() {
        return name + " (" + ip + ")";
    }


}
