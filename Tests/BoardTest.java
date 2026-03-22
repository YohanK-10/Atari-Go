import GameLogic.Board;
import GameLogic.Stone;
import java.util.HashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void testInitialBoardState() {
        for (int i = 0; i < board.totalFields; i++) {
            assertEquals(Stone.EMPTY, board.getField(i), "Field should be empty initially.");
        }
    }

    @Test
    void testSetAndGetField() {
        board.setField(10, Stone.BLACK);
        assertEquals(Stone.BLACK, board.getField(10), "Field 10 should be set to BLACK.");
        board.setField(20, Stone.WHITE);
        assertEquals(Stone.WHITE, board.getField(20), "Field 20 should be set to WHITE.");
    }

    @Test
    void testIndexToCoordinates() {
        Integer[] coordinates = board.indexToCordinates(10);
        assertArrayEquals(new Integer[]{1, 3}, coordinates, "Index 10 should map to (1, 3).");

        coordinates = board.indexToCordinates(0);
        assertArrayEquals(new Integer[]{0, 0}, coordinates, "Index 0 should map to (0, 0).");
    }

    @Test
    void testCoordinatesToIndex() {
        int index = board.coordinatesToIndex(1, 3);
        assertEquals(10, index, "Coordinates (1, 3) should map to index 10.");

        index = board.coordinatesToIndex(0, 0);
        assertEquals(0, index, "Coordinates (0, 0) should map to index 0.");
    }

    @Test
    void testGetNeighbors() {
        ArrayList<Integer[]> neighbors = board.getNeighbors(0);
        assertEquals(2, neighbors.size(), "Index 0 should have 2 neighbors.");
        assertArrayEquals(new Integer[]{1,0}, neighbors.get(0), "First neighbor should be (0, 1).");
        assertArrayEquals(new Integer[]{0,1}, neighbors.get(1), "Second neighbor should be (1, 0).");

        neighbors = board.getNeighbors(10);
        assertEquals(4, neighbors.size(), "Index 10 should have 4 neighbors.");
    }

    @Test
    void testExistsIntersection() {
        assertTrue(board.existsIntersection(0), "Index 0 should exist.");
        assertTrue(board.existsIntersection(48), "Index 48 should exist.");
        assertFalse(board.existsIntersection(49), "Index 49 should not exist.");
        assertFalse(board.existsIntersection(-1), "Index -1 should not exist.");
    }

    @Test
    void testMarkSafeStones() {
        // Set up stones on the board
        board.setField(0, Stone.BLACK);
        board.setField(7, Stone.BLACK);
        board.setField(8, Stone.BLACK);
        board.setField(14, Stone.WHITE);
        board.setField(15,Stone.BLACK);
        board.setField(21, Stone.BLACK);

        // Mark safe stones
        Map<Integer, Stone> safeStones = new HashMap<>();
        board.markSafeStones(safeStones);

        // Check that only the expected stones are marked safe
        assertTrue(safeStones.containsKey(0), "Index 0 should be safe.");
        assertFalse(safeStones.containsKey(14), "Index 14 should not be safe (surrounded).");
    }

    @Test
    void testFindUnsafeStones() {
        // Set up stones on the board
        board.setField(0, Stone.BLACK);
        board.setField(7, Stone.BLACK);
        board.setField(8, Stone.BLACK);
        board.setField(14, Stone.WHITE);
        board.setField(15,Stone.BLACK);
        board.setField(21, Stone.BLACK);

        // Find unsafe stones
        Map<Integer, Stone> safeStones = new HashMap<>();
        board.markSafeStones(safeStones);
        Map<Integer, Stone> unsafeStones = board.unsafeStones(safeStones);

        // Check that only the expected stones are unsafe
        assertFalse(unsafeStones.containsKey(7), "Index 7 should be unsafe.");
        assertFalse(unsafeStones.containsKey(8), "Index 8 should be unsafe.");
        assertFalse(unsafeStones.containsKey(0), "Index 0 should not be unsafe.");
        assertTrue(unsafeStones.containsKey(14), "Index 14 should be unsafe.");
    }

    @Test
    void testIsCaptured() {
        // Set up stones on the board
        board.setField(0, Stone.BLACK);
        board.setField(7, Stone.BLACK);
        board.setField(8, Stone.BLACK);
        board.setField(14, Stone.WHITE);
        board.setField(15,Stone.BLACK);
        board.setField(21, Stone.BLACK);

        // Mark safe stones and find unsafe stones
        Map<Integer, Stone> safeStones = new java.util.HashMap<>();
        board.markSafeStones(safeStones);
        Map<Integer, Stone> unsafeStones = board.unsafeStones(safeStones);

        // Check captured status
        assertTrue(board.isCaptured(14, unsafeStones), "Index 7 should be captured.");
        assertFalse(board.isCaptured(8, unsafeStones), "Index 8 should not be captured.");
        assertFalse(board.isCaptured(0, unsafeStones), "Index 0 should not be captured.");
    }

    @Test
    void testGetWinner() {
        // Set up a scenario where WHITE wins
        board.setField(0, Stone.BLACK);
        board.setField(7, Stone.BLACK);
        board.setField(8, Stone.BLACK);
        board.setField(14, Stone.WHITE);
        board.setField(15,Stone.BLACK);
        board.setField(21, Stone.BLACK);

        Stone winner = board.getWinner();
        assertEquals(Stone.BLACK, winner, "BLACK should win when WHITE stones are captured");

        // Set up a scenario where BLACK wins
        board = new Board();
        board.setField(0, Stone.WHITE);
        board.setField(7, Stone.BLACK);
        board.setField(8, Stone.WHITE);
        board.setField(14, Stone.WHITE);

        winner = board.getWinner();
        assertEquals(Stone.WHITE , winner, "WHITE should win when BLACK stones are captured");
    }
    @Test
    void testGetFields(){
        assertEquals(49 ,board.getTotalFields());
    }
    @Test
    void testBoardToStringAndInterscetions(){
        board.setField(1,Stone.WHITE);
        board.setField(44, Stone.BLACK);
        assertEquals(Stone.WHITE,board.getFields()[0][1].getMark());
    }
}


