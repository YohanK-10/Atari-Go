package client;

import AI.EasyAI;
import AI.SmartAI;
import GameLogic.CaptureGoGame;
import GameLogic.Intersection;
import GameLogic.Stone;
import Players.AIPlayer;
import Players.HumanPlayer;
import Players.Player;
import Protocol.Protocol;
import java.io.IOException;
import java.net.InetAddress;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Client {
    private static final String EASY_AI_PREFIX = "EasyAI_";
    private static final String SMART_AI_PREFIX = "SmartAI_";

    private final Set<GoListener> listeners = new HashSet<>();
    InetAddress address;
    int port;
    Player player;
    ClientConnection clientConnection;
    GoListener clientListener;
    Boolean newGameFlag = false;
    String theUsername;
    CaptureGoGame clientGame;
    Boolean finalGameOverFlag = false;
    ChatClientTUI tui;
    AITUI aitui;

    public Client(InetAddress address, int port, ChatClientTUI tui, AITUI aitui) throws IOException {
        this.address = address;
        this.port = port;
        this.clientConnection = new ClientConnection(address, port, this);
        this.clientConnection.start();
        this.clientListener = new GoListener();
        listeners.add(clientListener);
        this.tui = tui;
        this.aitui = aitui;
        this.clientConnection.sendHello("CaptureGo client");
    }

    public void close() {
        clientConnection.handleDisconnect();
    }

    public synchronized boolean checkInt(String num) {
        char[] number = num.toCharArray();
        for (char c : number) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    public synchronized String returnOnlyString(String userName) {
        StringBuilder sb = new StringBuilder();
        char[] chars = userName.toCharArray();
        for (Character c : chars) {
            if (Character.isDigit(c)) {
                break;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    public synchronized void receiveHello(String message) {
        for (ClientListener listener : listeners) {
            if (listener == this.clientListener) {
                this.clientListener.helloMessage(message);
            }
        }
    }

    public void sendUsername(String username) {
        this.theUsername = username;
        this.clientConnection.sendUsername(username);
    }

    public synchronized void receiveUserName(String message) {
        for (GoListener listener : listeners) {
            if (listener == this.clientListener) {
                this.clientListener.userName(message);
            }
        }
    }

    public synchronized void receiveAlreadyLoggedIn(String message) {
        for (GoListener listener : listeners) {
            if (listener == this.clientListener) {
                this.clientListener.alreadyLoggedIn(message);
            }
        }
    }

    public CaptureGoGame getClientGame() {
        return clientGame;
    }

    public synchronized void receiveList(String list) {
        for (GoListener listener : listeners) {
            if (listener == this.clientListener) {
                this.clientListener.listCommand(list);
            }
        }
    }

    public synchronized void receiveNewGame(String p1, String p2) {
        for (GoListener listener : listeners) {
            if (listener == this.clientListener) {
                this.clientListener.newGameMessage(p1, p2);
                if (theUsername.equals(p1) && returnOnlyString(theUsername).equals(EASY_AI_PREFIX)) {
                    this.player = new AIPlayer(p1, Stone.BLACK, new EasyAI());
                } else if (theUsername.equals(p1) && returnOnlyString(theUsername).equals(SMART_AI_PREFIX)) {
                    this.player = new AIPlayer(p1, Stone.BLACK, new SmartAI());
                } else if (theUsername.equals(p1)) {
                    this.player = new HumanPlayer(p1, Stone.BLACK);
                } else if (theUsername.equals(p2) && returnOnlyString(theUsername).equals(EASY_AI_PREFIX)) {
                    this.player = new AIPlayer(p2, Stone.WHITE, new EasyAI());
                } else if (theUsername.equals(p2) && returnOnlyString(theUsername).equals(SMART_AI_PREFIX)) {
                    this.player = new AIPlayer(p2, Stone.WHITE, new SmartAI());
                } else {
                    this.player = new HumanPlayer(p2, Stone.WHITE);
                }

                this.clientGame = new CaptureGoGame();
                if (returnOnlyString(p1).equals(EASY_AI_PREFIX)) {
                    clientGame.setPlayer1(new AIPlayer(p1, Stone.BLACK, new EasyAI()));
                } else if (returnOnlyString(p1).equals(SMART_AI_PREFIX)) {
                    clientGame.setPlayer1(new AIPlayer(p1, Stone.BLACK, new SmartAI()));
                } else {
                    clientGame.setPlayer1(new HumanPlayer(p1, Stone.BLACK));
                }

                if (returnOnlyString(p2).equals(EASY_AI_PREFIX)) {
                    clientGame.setPlayer2(new AIPlayer(p2, Stone.WHITE, new EasyAI()));
                } else if (returnOnlyString(p2).equals(SMART_AI_PREFIX)) {
                    clientGame.setPlayer2(new AIPlayer(p2, Stone.WHITE, new SmartAI()));
                } else {
                    clientGame.setPlayer2(new HumanPlayer(p2, Stone.WHITE));
                }
                System.out.println(clientGame.getBoard().toString());
                System.out.println(clientGame.getTurn().getName() + " moves first");
                if (Objects.equals(clientGame.getTurn().getName(), theUsername)) {
                    System.out.println("Enter your move: ");
                }
                newGameFlag = true;
                break;
            }
        }
    }

    public synchronized void createGame(String message) {
        String[] playerNames = message.split(Protocol.SEPARATOR);
        this.clientGame = new CaptureGoGame();
        clientGame.setPlayer1(new HumanPlayer(playerNames[1], Stone.BLACK));
        clientGame.setPlayer2(new HumanPlayer(playerNames[2], Stone.WHITE));
    }

    public synchronized void makeMoveonClientBoard(String move) {
        if (Objects.equals(clientGame.getPlayer1().getName(), this.theUsername)) {
            this.clientGame.doMove(new Intersection(Stone.BLACK, Integer.parseInt(move)));
        } else if (Objects.equals(this.clientGame.getPlayer2().getName(), this.theUsername)) {
            this.clientGame.doMove(new Intersection(Stone.WHITE, Integer.parseInt(move)));
        }
    }

    public void receiveMessage(String s) {
        System.out.println(s);
    }

    public synchronized void receiveMove(int index) {
        for (GoListener listener : listeners) {
            if (listener == this.clientListener) {
                clientGame.doMove(new Intersection(clientGame.getTurn().getMark(), index));
                System.out.println(clientGame.getBoard().toString());
                System.out.println(clientGame.getTurn() + "'s move");
                if (Objects.equals(clientGame.getTurn().getName(), theUsername)) {
                    System.out.println("Enter your move: ");
                }
                synchronized (AITUI.moveLock) {
                    AITUI.moveConfirmed = true;
                    AITUI.moveLock.notifyAll();
                }
            }
        }
    }

    public void receiveGameOver(String reason, String winner) {
        System.out.println(Protocol.GAMEOVER + Protocol.SEPARATOR + reason + Protocol.SEPARATOR + winner);
        if (winner.equals(theUsername)) {
            System.out.println("Congratulations!!!");
        } else {
            System.out.println("You lost :(");
        }
        clientGame = null;
        if (this.aitui != null) {
            synchronized (AITUI.gameLock) {
                aitui.addQueue();
            }
        }
    }
}
