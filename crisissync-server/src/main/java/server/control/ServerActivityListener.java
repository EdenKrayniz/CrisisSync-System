package server.control;

public abstract class ServerActivityListener {
    public abstract void showClientConnected(String clientId, String ip, String hostName);
    public abstract void showClientDisconnected(String clientId);
    public abstract void appendLog(String line);
}