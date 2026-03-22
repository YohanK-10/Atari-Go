package client;

import Protocol.Protocol;
import Server.SocketConnection;
import java.io.IOException;
import java.net.InetAddress;

public class ClientConnection extends SocketConnection {
    private Boolean serverOff = false;
    String theUsername;
    String protocol;
    Client client;
    Boolean flag;

    public ClientConnection(InetAddress address, int port, Client client) throws IOException {
        super(address, port);
        this.client = client;
        this.flag = false;
    }

    public void close() {
        super.close();
    }

    public void start() {
        super.start();
    }

    public void sendUsername(String username) {
        this.theUsername = username;
        this.client.clientListener.userName(Protocol.LOGIN + Protocol.SEPARATOR + username);
        sendMessage(Protocol.LOGIN + Protocol.SEPARATOR + username);
    }

    public void sendHello(String helloMessage) {
        this.client.clientListener.helloMessage(Protocol.HELLO + Protocol.SEPARATOR + helloMessage);
        sendMessage(Protocol.HELLO + Protocol.SEPARATOR + helloMessage);
    }

    public void sendList() {
        sendMessage(Protocol.LIST);
    }

    public void addQueue() {
        sendMessage(Protocol.QUEUE);
    }

    public void makeMove(String move) {
        sendMessage(Protocol.MOVE + Protocol.SEPARATOR + move);
    }

    protected synchronized void handleMessage(String message) {
        String[] splitMessage = message.split(Protocol.SEPARATOR);
        protocol = splitMessage[0];
        switch (protocol) {
            case Protocol.HELLO -> this.client.receiveHello(message);
            case Protocol.LOGIN -> this.client.receiveUserName(protocol);
            case Protocol.ALREADYLOGGEDIN -> this.client.receiveAlreadyLoggedIn(protocol);
            case Protocol.LIST -> this.client.receiveList(message);
            case Protocol.NEWGAME -> this.client.receiveNewGame(splitMessage[1], splitMessage[2]);
            case Protocol.ERROR -> this.client.receiveMessage(splitMessage[1]);
            case Protocol.MOVE -> this.client.receiveMove(Integer.parseInt(splitMessage[1]));
            case Protocol.GAMEOVER -> this.client.receiveGameOver(splitMessage[1], splitMessage[2]);
            default -> System.out.println("Invalid format");
        }
    }

    protected void handleDisconnect() {
        super.close();
        System.out.println("Connection closed.");
        serverOff = true;
    }

    public boolean getServerOff() {
        return serverOff;
    }
}
