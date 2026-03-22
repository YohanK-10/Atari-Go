package client;

import GameLogic.CaptureGoGame;
import GameLogic.Stone;
import Lock.SharedLock;
import Players.HumanPlayer;
import Players.Player;
import Protocol.Protocol;
import java.io.IOException;
import java.util.Scanner;
import java.util.concurrent.locks.ReentrantLock;

public class GoListener extends ClientListener {
    protected Player player;
    private static final ReentrantLock listenerLock = SharedLock.lock;
    @Override
    public void newGameMessage(String p1 , String p2) {
        listenerLock.lock();
        try {
            System.out.println("New game between " + p1 + " and "+ p2+" has just started");
            if(!SharedLock.boardFlag) {
                SharedLock.boardFlag = true;
            }
        } finally {
            listenerLock.unlock();
        }
    }

    @Override
    public void listCommand(String listMessage) {
        System.out.println(listMessage);
    }

    @Override
    public void helloMessage(String helloMessage) {
        listenerLock.lock();
        try {
            System.out.println(helloMessage);
            SharedLock.lockCondition.signal();
        } finally {
            listenerLock.unlock();
        }
    }

    @Override
    public void userName(String message) {
        listenerLock.lock();
        try {
            if (message.contains(Protocol.SEPARATOR)) System.out.println(message ); // client to server message
            else {
                System.out.println(message + "\n");
                if (!SharedLock.flag) {
                    SharedLock.flag = true;
                    SharedLock.lockCondition.signal();
                }
            }
        } finally {
            listenerLock.unlock();
        }
    }

    @Override
    public void alreadyLoggedIn(String message) {
        listenerLock.lock();
        try {
            System.out.println(message + "\n");
            SharedLock.lockCondition.signal();
        } finally {
            listenerLock.unlock();
        }
    }

}
