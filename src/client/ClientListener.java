package client;

import Protocol.Protocol;
import java.io.IOException;

public abstract class ClientListener {
    public abstract void newGameMessage(String p1 , String p2);
    public abstract void listCommand(String listMessage);
    public abstract void helloMessage(String helloMessage);
    public abstract void userName(String message);
    public abstract void alreadyLoggedIn(String message);
}
