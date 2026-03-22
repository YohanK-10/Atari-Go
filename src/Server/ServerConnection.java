package Server;

import Lock.SharedLock;
import Protocol.Protocol;
import java.io.IOException;
import java.net.Socket;
import java.util.Set;

public class ServerConnection extends SocketConnection {
    ClientHandler clienthandler;
    String protocolName;
    String protocolNameOne;

    public ServerConnection(Socket socket) throws IOException {
        super(socket);
    }

    public void setClientHandler(ClientHandler clienthandler) {
        this.clienthandler = clienthandler;
    }

    protected void handleDisconnect() {
        this.clienthandler.checkIfInGame();
        this.clienthandler.removeOfflineUsers();
        System.out.println("User disconnected");
    }

    @Override
    public void start() {
        super.start();
    }

    @Override
    protected synchronized void handleMessage(String message){
        String[] actualMessage = message.split(Protocol.SEPARATOR);
        if (actualMessage.length > 2 && actualMessage[0].equals(Protocol.HELLO)) {
            this.clienthandler.receiveHello();
        } else if (actualMessage.length == 2) {
            protocolName = actualMessage[0];
            switch (protocolName) {
                case Protocol.HELLO -> this.clienthandler.receiveHello();
                case Protocol.LOGIN -> this.clienthandler.receiveUsername(actualMessage[1]);
                case Protocol.MOVE -> this.clienthandler.receiveMove(Integer.parseInt(actualMessage[1]));
                default -> System.out.println("Invalid format");
            }
        } else if (actualMessage.length == 1) {
            protocolNameOne = actualMessage[0];
            switch (protocolNameOne) {
                case Protocol.LIST -> this.clienthandler.receiveListCommand();
                case Protocol.QUEUE -> this.clienthandler.addToQueue();
                default -> System.out.println("Invalid format");
            }
        }
    }
}
