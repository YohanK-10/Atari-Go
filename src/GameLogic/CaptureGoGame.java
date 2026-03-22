package GameLogic;

import Players.Player;
import java.util.ArrayList;
import java.util.List;

public class CaptureGoGame implements Game {
    private Player player1;
    private Player player2;
    private final Board board;

    public CaptureGoGame(){
        this.board = new Board();
    }

    public void setPlayer1(Player player1) {
        this.player1 = player1;
    }
    public void setPlayer2(Player player2) {
        this.player2 = player2;
    }

    public Player getPlayer1() {
        return player1;
    }
    public Player getPlayer2() {
        return player2;
    }
    public Board getBoard(){
        return board;
    }

    @Override
    public boolean isGameover() {
        return board.getWinner() != null;
    }

    @Override
    public Player getTurn() {
        List<Integer> list = getValidMoves();
        if (list.size() % 2 != 0) return player1;
        else return player2;
    }

    @Override
    public Player getWinner() {
        if (board.getWinner() == Stone.BLACK) {
            return player1;}
        else if (board.getWinner() == Stone.WHITE){
            return player2;}
        return null;
    }

    @Override
    public List<Integer> getValidMoves() {
        ArrayList<Integer> valid = new ArrayList<>();
        for (int i = 0; i < board.getTotalFields() ; i++) {
            if (board.getFields()[board.getRow(i)][board.getCol(i)].getMark() == Stone.EMPTY){
                valid.add(i);
            }
        }
        return valid;
    }

    @Override
    public boolean isValidMove(Intersection intersction) {
        return getValidMoves().contains(intersction.getLocation());
    }

    @Override
    public synchronized void doMove(Intersection intersction) {
        int index = intersction.getLocation();
        if (isValidMove(intersction)){
            board.setField(index, intersction.getMark());
        } else {
            System.out.println("This move is illegal.");
        }
    }
    public Board getCopy(Board board){
        return board.deepCopy(board);
    }
}
