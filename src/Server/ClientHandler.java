package Server;

import GameLogic.Board;
import Lock.SharedLock;
import Players.Player;
import Protocol.Protocol;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class ClientHandler {
    private final ChatServer chatserver;
    private final ServerConnection serverconnection;
    private String user;

    public ClientHandler(ServerConnection serverconnection, ChatServer chatServer) {
        this.serverconnection = serverconnection;
        this.chatserver = chatServer;
        this.chatserver.newClient();
        serverconnection.setClientHandler(this);
    }

    public void receiveHello() {
        this.chatserver.handleHelloMessage(this);
    }

    public void receiveUsername(String username) {
        this.user = username;
        this.chatserver.handleUsername(this, username);
    }

    public void sendHello() {
        serverconnection.sendMessage(Protocol.HELLO + Protocol.SEPARATOR + "Welcome to the CaptureGo game server!");
    }

    public void sendUsername() {
        serverconnection.sendMessage(Protocol.LOGIN);
    }
    public void sendError(String message){
        serverconnection.sendMessage(Protocol.ERROR + Protocol.SEPARATOR + message);
    }

    public void onlineUsersInServer(Set<String> usersOnServer) {
        int count = 0;
        StringBuilder stringBuilder = new StringBuilder();
        for (String users : usersOnServer) {
            count++;
            if (count == usersOnServer.size()) {
                stringBuilder.append(users);
            } else {
                stringBuilder.append(users).append(Protocol.SEPARATOR);
            }
        }
        String list = stringBuilder.toString();
        serverconnection.sendMessage(Protocol.LIST + Protocol.SEPARATOR + list);
    }

    public void alreadyLoggedIn() {
        serverconnection.sendMessage(Protocol.ALREADYLOGGEDIN);
    }

    public void receiveListCommand() {
        this.chatserver.handleListCommand(this);
    }

    public void addToQueue() {
        this.chatserver.addUserToQueue(this);
    }
    public void checkIfInGame() {
        this.chatserver.CheckIfInGame(this);
    }

    public void receiveMove(int move)  {
        this.chatserver.makeMove(this, move);
    }

    public void removeOfflineUsers() {
        this.chatserver.removeUser(this);
    }

    public String getUser() {
        return this.user;
    }

    public void newGameCreated(String playerOne, String playerTwo) {
        serverconnection.sendMessage(Protocol.NEWGAME + Protocol.SEPARATOR + playerOne + Protocol.SEPARATOR + playerTwo);
    }

    public void handleDisconnect() {
        this.serverconnection.handleDisconnect();
    }

    public void sendMove(int move) {
        serverconnection.sendMessage(Protocol.MOVE+Protocol.SEPARATOR+move);
    }

    public void sendGameOver(String winner , String reason) {
        serverconnection.sendMessage(Protocol.GAMEOVER+Protocol.SEPARATOR+ reason + Protocol.SEPARATOR + winner);
    }

}

