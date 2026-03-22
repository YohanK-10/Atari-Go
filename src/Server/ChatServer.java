package Server;

import GameLogic.CaptureGoGame;
import GameLogic.Game;
import GameLogic.Intersection;
import GameLogic.Stone;
import Lock.SharedLock;
import Players.HumanPlayer;
import Players.Player;
import Protocol.Protocol;
import client.Client;
import client.ClientListener;
import java.awt.*;
import java.io.IOException;
import java.net.Socket;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;

public class ChatServer extends SocketServer {
    private final Set<ClientHandler> allClientHandlers = Collections.synchronizedSet(
            new HashSet<>());
    private final List<String> userNames = Collections.synchronizedList(new ArrayList<>());
    private final Queue<String> playerQueue = new ConcurrentLinkedQueue<>();
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final Map<ClientHandler, String> playerClientHandlerMap = new HashMap<>();
    private final Map<Set<ClientHandler>, CaptureGoGame> gameClientHandlerMap = new ConcurrentHashMap<>(); //To get the game instance associated with players!!

    /**
     * Constructs a new ChatServer.
     * @param port the port to listen on
     * @throws IOException if the server socket cannot be created, for example, because the port is already bound.
     */
    public ChatServer(int port) throws IOException {
        super(port);
    }

    /**
     *
     */
    public synchronized void addClientHandler(ClientHandler clientHandler) {
        allClientHandlers.add(clientHandler);
    }

    /**
     *
     */
    public synchronized void removeClient(ClientHandler clientHandler) {
        allClientHandlers.remove(clientHandler);
    }

    public void newClient() {
        System.out.println("New player connected.");
    }

    /**
     * Returns the port on which this server is listening for connections.
     *
     * @return the port on which this server is listening for connections
     */
    @Override
    public int getPort() {
        return super.getPort();
    }

    /**
     * Accepts connections and starts a new thread for each connection.
     * This method will block until the server socket is closed, for example by invoking closeServerSocket.
     *
     * @throws IOException if an I/O error occurs when waiting for a connection
     */
    @Override
    public void acceptConnections() throws IOException {
        super.acceptConnections();
    }

    /**
     * Closes the server socket. This will cause the server to stop accepting new connections.
     * If called from a different thread than the one running acceptConnections, then that thread will return from
     * acceptConnections.
     */
    @Override
    public void close() {
        super.close();
    }

    /**
     * Creates a new connection handler for the given socket.
     *
     * @param socket the socket for the connection
     * @return the connection handler
     */
    @Override
    protected void handleConnection(Socket socket) throws IOException {
        ServerConnection serverconnection = new ServerConnection(socket);
        ClientHandler clienthandler = new ClientHandler(serverconnection, this);
        addClientHandler(clienthandler);
        serverconnection.start();
    }

    public synchronized void handleHelloMessage(ClientHandler clientHandler) {
        for (ClientHandler theRealclientHandler : allClientHandlers) {
            if (theRealclientHandler == clientHandler) {
                theRealclientHandler.sendHello();
            }
        }
    }

    public synchronized void handleUsername(ClientHandler clientHandler, String username) {
        if (!userNames.contains(username)) {
            userNames.add(username);
            for (ClientHandler theRealclientHandler : allClientHandlers) {
                if (theRealclientHandler == clientHandler) {
                    theRealclientHandler.sendUsername();
                }
            }
        } else {
            for (ClientHandler theRealclientHandler : allClientHandlers) {
                if (theRealclientHandler == clientHandler) {
                    theRealclientHandler.alreadyLoggedIn();
                }
            }
        }
    }

    public synchronized void addUserToQueue(ClientHandler clientHandler) {
        boolean ingameFlag = false;
        for (ClientHandler theRealclientHandler : allClientHandlers) {
            if (theRealclientHandler == clientHandler) {
                for (Set<ClientHandler> keySet : gameClientHandlerMap.keySet()) {
                    if (keySet.contains(theRealclientHandler)) {
                        System.out.println(
                                "this player is already in a game. Queue command rejected");
                        ingameFlag = true;
                        break;
                    }
                }
                if (!ingameFlag){
                    playerQueue.add(theRealclientHandler.getUser());
                    playerClientHandlerMap.put(theRealclientHandler, theRealclientHandler.getUser());
                    break;
                }
            }
        }
        if (playerQueue.size() > 1) {
            checkQueue();
        }
    }

    public synchronized void checkQueue() {
        while (playerQueue.size() % 2 == 0 && !playerQueue.isEmpty()) {
            makeGame();
        }
        while (playerQueue.size() % 2 == 1 && playerQueue.size() != 1) {
            makeGame();
        }
    }

    public synchronized void makeGame() {
        String playerOne = playerQueue.poll();
        String playerTwo = playerQueue.poll();
        CaptureGoGame game = new CaptureGoGame();
        game.setPlayer1(new HumanPlayer(playerOne, Stone.BLACK));
        game.setPlayer2(new HumanPlayer(playerTwo, Stone.WHITE));
        executor.submit(() -> gameplay(game));
    }

    public synchronized void gameplay(CaptureGoGame game) {
        ClientHandler playerOneClientHandler = null;
        ClientHandler playerTwoClientHandler = null;
        for (Map.Entry<ClientHandler, String> map : playerClientHandlerMap.entrySet()) {
            if (Objects.equals(game.getPlayer1().getName(), map.getValue())) {
                playerOneClientHandler = map.getKey();
            } else if (Objects.equals(game.getPlayer2().getName(), map.getValue())) {
                playerTwoClientHandler = map.getKey();
            }
        }
        // Once both players' ClientHandlers are found, add to the map
        if (playerOneClientHandler != null && playerTwoClientHandler != null) {
            Set<ClientHandler> players = new HashSet<>();
            players.add(playerOneClientHandler);
            players.add(playerTwoClientHandler);

            // Store the game against the unique key (either players' names or game ID)
            gameClientHandlerMap.put(players, game);
            // Notify both players
            playerOneClientHandler.newGameCreated(game.getPlayer1().getName(),
                                                  game.getPlayer2().getName());
            playerTwoClientHandler.newGameCreated(game.getPlayer1().getName(),
                                                  game.getPlayer2().getName());
            System.out.println("\nsent the new game protocol to both of the clients" + playerOneClientHandler.getUser() + " " + playerTwoClientHandler.getUser() + "\n");
        }
    }

    public synchronized void makeMove(ClientHandler clientHandler, int move){
        CaptureGoGame game = null;
        ClientHandler realClientHandler;
        for (ClientHandler theRealclientHandler : allClientHandlers) {
            if (theRealclientHandler == clientHandler) {
                realClientHandler = theRealclientHandler;
                for (Set<ClientHandler> keySet : gameClientHandlerMap.keySet()) {
                    if (keySet.contains(realClientHandler)) {
                        // Get the value corresponding to the matching keySet
                        game = gameClientHandlerMap.get(keySet);
                        break; // Exit the loop since we've found the match
                    }
                }
            }
        }
        Set<ClientHandler> associatedHandlers = null;
        for (Map.Entry<Set<ClientHandler>, CaptureGoGame> entry : gameClientHandlerMap.entrySet()) {
            if (entry.getValue().equals(game)) {
                associatedHandlers = entry.getKey();
                break; // Exit loop as we found the match
            }
        }
            boolean finishedGameFlag = false;
            if (game != null) {
                if (!game.isValidMove(new Intersection(game.getTurn().getMark(), move))) {
                    clientHandler.sendError("Invalid move from server");
                } else {
                    if (Objects.equals(clientHandler.getUser(), game.getTurn().getName())) {
                        game.doMove(new Intersection(game.getTurn().getMark(), move));
                        for (ClientHandler associatedHandler : associatedHandlers) {
                            associatedHandler.sendMove(move);
                            if (game.isGameover()) {
                                finishedGameFlag = true;
                                associatedHandler.sendGameOver(game.getWinner().getName(),
                                                                Protocol.VICTORY);
                            }
                        }
                    } else {
                        clientHandler.sendError("Wait for your turn");
                    }
                }
                if (finishedGameFlag) {
                    removeGameAndClientHandlers(associatedHandlers);
                }
            }
    }
    public synchronized void removeGameAndClientHandlers(Set<ClientHandler> key) {
        if (gameClientHandlerMap.containsKey(key)) {
            gameClientHandlerMap.remove(key);
            System.out.println("Game and associated ClientHandlers removed for key: " + key);
        } else {
            System.out.println("No game found for the provided key.");
        }
    }

    public synchronized void removeUser(ClientHandler clientHandler) {
        Iterator<ClientHandler> iterator = allClientHandlers.iterator();
        Iterator<ClientHandler> iterator2 = playerClientHandlerMap.keySet().iterator();
        while (iterator.hasNext()) {
            ClientHandler theRealclientHandler = iterator.next();
            if (theRealclientHandler == clientHandler) {
                userNames.remove(theRealclientHandler.getUser());
                iterator.remove(); // Safely removes the clientHandler
            }
        }
        while (iterator2.hasNext()) {
            ClientHandler clientHandler2 = iterator2.next();
            if(clientHandler2 == clientHandler) {
                iterator2.remove();
            }
        }
    }

    public synchronized void handleListCommand(ClientHandler clientHandler) {
        Set<String> onlineUsers = new HashSet<>(userNames);
        for (ClientHandler theRealclientHandler : allClientHandlers) {
            if (theRealclientHandler == clientHandler) {
                theRealclientHandler.onlineUsersInServer(onlineUsers);
            }
        }
    }

    public static void main(String[] args) throws IOException, InputMismatchException {
        String portNum = "0";
        ChatServer server;
        while (true) {
            try {
                System.out.println("Please enter port number: ");
                Scanner input = new Scanner(System.in);
                portNum = input.nextLine().trim();
                if (Integer.parseInt(portNum) < 0 || Integer.parseInt(portNum) > 65535) {
                    throw new InputMismatchException();
                } else if (!validInput(portNum)) {
                    throw new NumberFormatException();
                }
                server = new ChatServer(Integer.parseInt(portNum));
                break;
            } catch (NumberFormatException e) {
                System.out.println(
                        portNum + " is an invalid port number, " + " Please enter a port number between 0 and 65535: ");
            } catch (InputMismatchException e) {
                System.out.println("Error! Please enter a number between 0 and 65535: ");
            } catch (IOException e) {
                System.out.println("This port is already in use! Please select another port!!");
            }
        }
        System.out.println("Listening on port " + server.getPort());
        server.acceptConnections();
    }

    public static boolean validInput(String portNumber) {
        if (!portNumber.isEmpty()) {
            char[] array = new char[portNumber.length()];
            String updatedPortNum = portNumber.trim();
            for (int i = 0; i < array.length; i++) {
                array[i] = updatedPortNum.charAt(i);
            }
            for (char c : array) {
                if (!Character.isDigit(c)) {
                    return false;
                }
            }
        } else {
            return false;
        }
        return true;
    }

    public synchronized void CheckIfInGame(ClientHandler clientHandler) {
        CaptureGoGame game = null;
        ClientHandler realClientHandler;
        for (ClientHandler theRealclientHandler : allClientHandlers) {
            if (theRealclientHandler == clientHandler) {
                realClientHandler = theRealclientHandler;
                for (Set<ClientHandler> keySet : gameClientHandlerMap.keySet()) {
                    if (keySet.contains(realClientHandler)) {
                        // Get the value corresponding to the matching keySet
                        game = gameClientHandlerMap.get(keySet);
                    }
                }
            }
        }
        Set<ClientHandler> associatedHandlers = null;
        for (Map.Entry<Set<ClientHandler>, CaptureGoGame> entry : gameClientHandlerMap.entrySet()) {
            if (entry.getValue().equals(game)) {
                associatedHandlers = entry.getKey();
                break; // Exit loop as we found the match
            }
        }
        removeUser(clientHandler);
        if (associatedHandlers != null){
            ClientHandler[] clientHandlers = associatedHandlers.toArray(new ClientHandler[0]);
            if (!allClientHandlers.contains(clientHandlers[0])) {
                clientHandlers[1].sendGameOver(clientHandlers[1].getUser(), Protocol.DISCONNECT);
                clientHandlers[0].sendGameOver(clientHandlers[0].getUser(), Protocol.DISCONNECT);
                removeGameAndClientHandlers(associatedHandlers);
                System.out.println(clientHandlers[1].getUser() + "Won");
            } else if (!allClientHandlers.contains(clientHandlers[1])) {
                clientHandlers[0].sendGameOver(clientHandlers[0].getUser(), Protocol.DISCONNECT);
                clientHandlers[1].sendGameOver(clientHandlers[1].getUser(), Protocol.DISCONNECT);
                removeGameAndClientHandlers(associatedHandlers);
                System.out.println(clientHandlers[0].getUser() + "Won");
            }
        }
    }
}