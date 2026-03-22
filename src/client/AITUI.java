package client;

import GameLogic.CaptureGoGame;
import GameLogic.Intersection;
import Lock.SharedLock;
import Protocol.Protocol;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.InputMismatchException;
import java.util.Objects;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.locks.ReentrantLock;

public class AITUI {
    private static final String EASY_AI_PREFIX = "EasyAI_";
    private static final String SMART_AI_PREFIX = "SmartAI_";
    private static final String CHOOSE_LEVEL = """
            
            Please select the level you wish the client to play at
            Easy/Difficult
            """;

    public static volatile boolean moveConfirmed = true;
    public static final Object moveLock = new Object();
    public static final Object gameLock = new Object();

    private static final ReentrantLock AI_HANDSHAKE_LOCK = SharedLock.lock;
    private Client client;
    private InetAddress serverAddress;
    private int serverPort;
    private Intersection intersection;

    public void runAiTUI() {
        while (true) {
            AI_HANDSHAKE_LOCK.lock();
            try {
                getServerName();
                getPortNumber();
                this.client = new Client(serverAddress, serverPort, null, this);
                SharedLock.lockCondition.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("The current thread is interrupted");
            } catch (IOException e) {
                System.out.println("There is no server running at this port!!!");
                continue;
            } finally {
                AI_HANDSHAKE_LOCK.unlock();
            }
            break;
        }
        createUsername();
        System.out.println(ChatClientTUI.COMMAND);
        addQueue();
        makeMoves();
    }

    public void makeMoves() {
        while (true) {
            try {
                synchronized (moveLock) {
                    if (this.client.getClientGame() != null && this.client.newGameFlag) {
                        while (!moveConfirmed) {
                            moveLock.wait();
                        }
                        CaptureGoGame game = this.client.getClientGame();
                        if (Objects.equals(game.getTurn().getName(), this.client.player.getName()) && !game.isGameover()) {
                            intersection = this.client.player.determineMove(game);
                            this.client.clientConnection.makeMove(String.valueOf(intersection.getLocation()));
                            moveConfirmed = false;
                        }
                    }
                }
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("The current thread is interrupted");
            }
        }
    }

    public void addQueue() {
        this.client.clientConnection.addQueue();
        System.out.println(Protocol.QUEUE + "\n");
    }

    public void getServerName() {
        while (true) {
            try {
                System.out.print("Please enter the server address (Leave empty for LocalHost): ");
                Scanner sc = new Scanner(System.in);
                String serverAddressInput = sc.nextLine().trim();

                if (serverAddressInput.isEmpty()) {
                    this.serverAddress = InetAddress.getLocalHost();
                } else {
                    this.serverAddress = InetAddress.getByName(serverAddressInput);
                }
                break;
            } catch (UnknownHostException e) {
                System.out.println("Unknown or invalid host.");
            }
        }
    }

    public void getPortNumber() {
        while (true) {
            try {
                System.out.println("Please enter the port number:");
                Scanner sc = new Scanner(System.in);
                String portInput = sc.nextLine().trim();
                if (portInput.isEmpty()) {
                    System.out.println("Please enter a valid port number!");
                    continue;
                }
                char[] array = portInput.toCharArray();
                for (Character c : array) {
                    if (!Character.isDigit(c)) {
                        throw new NumberFormatException();
                    }
                }
                if (Integer.parseInt(portInput) < 0 || Integer.parseInt(portInput) > 65535) {
                    throw new InputMismatchException();
                }
                serverPort = Integer.parseInt(portInput);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid port number!!\n");
            } catch (InputMismatchException e) {
                System.out.println("Invalid port!\nPlease enter a valid port number between 0 and 65535!");
            }
        }
    }

    public void createUsername() {
        while (true) {
            SharedLock.lock.lock();
            try {
                if (SharedLock.flag) {
                    break;
                }
                Random random = new Random();
                System.out.println(CHOOSE_LEVEL);
                Scanner sc = new Scanner(System.in);
                String level = sc.nextLine().trim();
                if (level.equalsIgnoreCase("easy")) {
                    this.client.sendUsername(EASY_AI_PREFIX + (random.nextInt(9999) + 1));
                } else if (level.equalsIgnoreCase("difficult")) {
                    this.client.sendUsername(SMART_AI_PREFIX + (random.nextInt(9999) + 1));
                } else {
                    System.out.println("Please enter a valid level of difficulty!!!");
                    continue;
                }
                while (!SharedLock.flag) {
                    SharedLock.lockCondition.await();
                    if (!SharedLock.flag) {
                        break;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("The thread is interrupted!!!");
            } finally {
                SharedLock.lock.unlock();
            }
        }
        if (!SharedLock.flag) {
            createUsername();
        }
    }

    public static void main(String[] args) {
        AITUI aitui = new AITUI();
        aitui.runAiTUI();
    }
}
