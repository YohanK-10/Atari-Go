package client;

import GameLogic.CaptureGoGame;
import Lock.SharedLock;
import Protocol.Protocol;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.InputMismatchException;
import java.util.Objects;
import java.util.Scanner;
import java.util.concurrent.locks.ReentrantLock;

import static Server.ChatServer.validInput;

public class ChatClientTUI {
    protected static final String COMMAND = """
            Welcome to Capture Go. Below is the list of available commands:
            QUEUE: Join the matchmaking queue.
            MOVE~N: Play move N, where N is any number from 0 to 48 on a 7x7 board.
            LIST: Show the players currently connected to the server.
            COMMAND: Print this command list again.
            HELP: Show the game rules.
            EXIT: Disconnect from the game client.
            """;
    private static final String HELP = """
            The game is played on a 7x7 board.
            Black plays first, with players taking turns placing stones.
            Capture the first stone or connected group to win the game.
            A capture happens when all liberties around a stone or group are occupied by the opponent.
            The match ends immediately after the first capture.
            """;

    private static final ReentrantLock HANDSHAKE_LOCK = SharedLock.lock;
    private static final ReentrantLock USERNAME_LOCK = SharedLock.lock;
    private static final ReentrantLock COMMAND_LOCK = SharedLock.lock;
    private Client client;
    private boolean exitFlag = true;

    public void runTUI() {
        InetAddress serverName = null;
        String portNumber = null;
        while (true) {
            HANDSHAKE_LOCK.lock();
            try {
                System.out.println("Please choose your server (Press enter for localhost): ");
                Scanner serverInput = new Scanner(System.in);
                String server = serverInput.nextLine().trim();
                if (server.isEmpty()) {
                    serverName = InetAddress.getLocalHost();
                } else if (server.matches("-?(0|[1-9]\\d*)")) {
                    System.out.println("This is an invalid server name!!");
                    continue;
                } else {
                    try {
                        serverName = InetAddress.getByName(server);
                    } catch (UnknownHostException e) {
                        System.out.println("Invalid server name!!");
                        continue;
                    }
                }
                try {
                    System.out.println("Please enter a port number: ");
                    Scanner theport = new Scanner(System.in);
                    portNumber = theport.nextLine().trim();
                    if (Integer.parseInt(portNumber) < 0 || Integer.parseInt(portNumber) > 65535) {
                        throw new InputMismatchException();
                    } else if (!validInput(portNumber)) {
                        throw new NumberFormatException();
                    }
                    this.client = new Client(serverName, Integer.parseInt(portNumber), this, null);
                    SharedLock.lockCondition.await();
                } catch (NumberFormatException e) {
                    System.out.println(portNumber + " is an invalid port number. Please enter a port number between 0 and 65535: ");
                    continue;
                } catch (InputMismatchException e) {
                    System.out.println("Error! Please enter a number between 0 and 65535: ");
                    continue;
                } catch (IOException e) {
                    System.out.println("There is no server running at this port!!\nPlease choose another port\n");
                    continue;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("The thread was interrupted!!!");
                }
            } catch (UnknownHostException e) {
                System.out.println("Invalid server name!!");
            } finally {
                HANDSHAKE_LOCK.unlock();
            }
            break;
        }
        userName();
        if (SharedLock.flag) {
            System.out.println(COMMAND);
        }

        Thread boardPrinter = new Thread(() -> {
            while (true) {
                COMMAND_LOCK.lock();
                try {
                    if (SharedLock.boardFlag) {
                        SharedLock.boardFlag = false;
                    }
                } finally {
                    COMMAND_LOCK.unlock();
                }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        boardPrinter.start();

        while (true) {
            Scanner userInput = new Scanner(System.in);
            String command = userInput.nextLine().toLowerCase().trim();
            if (!exitFlag) {
                break;
            }
            if (command.contains(Protocol.SEPARATOR) && command.contains(Protocol.MOVE.toLowerCase()) && !command.contains(" ")) {
                String[] splitMessage = command.split(Protocol.SEPARATOR);
                if (splitMessage[0].equals("move")) {
                    if (splitMessage.length != 2) {
                        System.out.println("Invalid command! Please only use commands given in the menu!!");
                        continue;
                    }
                    if (this.client.checkInt(splitMessage[1])) {
                        int index = Integer.parseInt(splitMessage[1]);
                        if (client.getClientGame() != null) {
                            CaptureGoGame game = client.getClientGame();
                            if (game.getValidMoves().contains(index) && Objects.equals(game.getTurn().getName(), client.player.getName())) {
                                this.client.clientConnection.makeMove(splitMessage[1]);
                            } else if (index < 0 || index > 48) {
                                System.out.println("This is an illegal move!! Please enter a valid move number between 0 and 48!");
                            } else {
                                System.out.println("This move has already been played or it is not your turn to play!! Please try again!");
                            }
                        } else {
                            System.out.println("Invalid command! Please join a queue or try again!");
                        }
                    } else {
                        System.out.println("Invalid move. You need to enter a number between 0 and 48!!");
                    }
                } else {
                    System.out.println("Invalid command! Please only use commands given in the menu!!");
                }
            } else {
                switch (command) {
                    case "list" -> {
                        this.client.clientConnection.sendList();
                        System.out.println(Protocol.LIST);
                    }
                    case "queue" -> {
                        if (client.clientGame != null) {
                            System.out.println("You are already in a game. You cannot join the queue until the game is over.");
                        } else {
                            this.client.clientConnection.addQueue();
                            System.out.println(Protocol.QUEUE);
                        }
                    }
                    case "command" -> System.out.println(COMMAND);
                    case "help" -> System.out.println(HELP);
                    case "exit" -> {
                        exitFlag = false;
                        this.client.close();
                    }
                    default -> System.out.println("Invalid command! Please only use commands given in the menu!!");
                }
            }
        }
    }

    public void userName() {
        while (true) {
            USERNAME_LOCK.lock();
            try {
                if (SharedLock.flag) {
                    break;
                }
                System.out.println("\nPlease enter your Username: ");
                Scanner userInput = new Scanner(System.in);
                String username = userInput.nextLine();
                if (username.isEmpty() || username.contains("~")) {
                    System.out.println("Invalid Username!! Username cannot be empty or contain the character (~)!!\n");
                    continue;
                }
                this.client.sendUsername(username);
                while (!SharedLock.flag) {
                    SharedLock.lockCondition.await();
                    if (!SharedLock.flag) {
                        break;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("The thread is interrupted!!!");
                break;
            } finally {
                USERNAME_LOCK.unlock();
            }
        }
        if (!SharedLock.flag) {
            userName();
        }
    }

    public static void main(String[] args) {
        ChatClientTUI clientTUI = new ChatClientTUI();
        clientTUI.runTUI();
    }
}
