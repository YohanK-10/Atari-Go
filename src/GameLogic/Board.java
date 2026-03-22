package GameLogic;

import java.util.*;

public class Board {
    //@ public invariant DIM > 0 && DIM%2 == 1;

    public  final int DIM = 7;
    public  final int totalFields = 49;

    private  Intersection[][] fields;
    // -- Constructors -----------------------------------------------

    /**
     * Creates an empty board.
     */
    public Board() {
        fields = new Intersection[DIM][DIM];
        int index = 0;
        for (int i = 0; i < DIM; i++) {
            for (int j = 0; j < DIM; j++) {
                fields[i][j] = new Intersection(Stone.EMPTY, index);
                index++;
            }
        }
    }

    public Intersection[][] getFields() {
        return fields;
    }

    public String toString() {
        StringBuilder boardString1 = new StringBuilder();
        StringBuilder boardString2 = new StringBuilder();

        int index = 0;
        for (int i = 0; i < DIM; i++) {
            for (int j = 0; j < DIM; j++) {
                if (fields[i][j].getMark() == Stone.EMPTY) {
                    boardString1.append("  ");
                } else {
                    boardString1.append(fields[i][j].symbol(fields[i][j].getMark()));
                }
                if (j < DIM - 1) {
                    boardString1.append("---");
                }
                index++;
            }
            boardString1.append("\n");
            if (i < DIM - 1) {
                for (int j = 0; j < DIM; j++) {
                    boardString1.append("|    ");
                }
                boardString1.append("\n");
            }
        }

        int actualIndex = 0;
        for (int i = 0; i < DIM; i++) {
            for (int j = 0; j < DIM; j++) {
                if (actualIndex < 10) {
                    boardString2.append("0").append(actualIndex);
                } else {
                    boardString2.append(actualIndex);
                }
                if (j < DIM - 1) {
                    boardString2.append("---");
                }
                actualIndex++;
            }
            boardString2.append("\n");
            if (i < DIM - 1) {
                for (int j = 0; j < DIM; j++) {
                    boardString2.append("|    ");
                }
                boardString2.append("\n");
            }
        }

        String[] rows1 = boardString1.toString().split("\n");
        String[] rows2 = boardString2.toString().split("\n");

        StringBuilder combined = new StringBuilder();
        for (int i = 0; i < Math.max(rows1.length, rows2.length); i++) {
            String row1 = i < rows1.length ? rows1[i] : "";
            String row2 = i < rows2.length ? rows2[i] : "";
            combined.append(String.format("%-50s %s%n", row1, row2));
        }

        return combined.toString();
    }

    public boolean existsIntersection(int index) {
        return index >= 0 && index < 49;
    }

    public Stone getField(int index) {
        if (existsIntersection(index)) {
            return fields[indexToCordinates(index)[0]][indexToCordinates(index)[1]].getMark();
        }
        return null;
    }

    public Integer[] indexToCordinates(int index) {
        if (existsIntersection(index)) {
            int row = index / DIM;
            int col = index % DIM;
            return new Integer[]{row, col};
        }
        return new Integer[0];
    }

    public int getCol(int index) {
        return indexToCordinates(index)[1];
    }

    public int getRow(int index) {
        return indexToCordinates(index)[0];
    }

    public void setField(int index, Stone stone) {
        if (existsIntersection(index)) {
            fields[getRow(index)][getCol(index)].setMark(stone);
        }
    }

    public ArrayList<Integer[]> getNeighbors(int index) {
        ArrayList<Integer[]> neighbors = new ArrayList<>();
        Integer[] cords = indexToCordinates(index);
        int x = cords[0];
        int y = cords[1];
        if (x > 0) {
            Integer[] tuple = new Integer[]{x - 1, y};
            neighbors.add(tuple);
        }
        if (x < DIM - 1) {
            Integer[] tuple = new Integer[]{x + 1, y};
            neighbors.add(tuple);
        }
        if (y > 0) {
            Integer[] tuple = new Integer[]{x, y - 1};
            neighbors.add(tuple);
        }
        if (y < DIM - 1) {
            Integer[] tuple = new Integer[]{x, y + 1};
            neighbors.add(tuple);
        }
        return neighbors;


    }

    public int coordinatesToIndex(int row, int col) {
        return row * DIM + col;
    }

    public Stone getWinner() {
        Map<Integer, Stone> safeStones = new HashMap<>();
        markSafeStones(safeStones);

        Map<Integer, Stone> unsafeStones = unsafeStones(safeStones);
        int blackCaptured = 0;
        int whiteCaptured = 0;

        for (Map.Entry<Integer, Stone> entry : unsafeStones.entrySet()) {
            if (isCaptured(entry.getKey(), unsafeStones)) {
                if (entry.getValue() == Stone.BLACK) {
                    blackCaptured++;
                } else {
                    whiteCaptured++;
                }
            }
        }

        if (blackCaptured > 0) {
            return Stone.WHITE;
        }
        if (whiteCaptured > 0) {
            return Stone.BLACK;
        }
        return null;
    }

    public int getTotalFields() {
        return totalFields;
    }

    public void markSafeStones(Map<Integer, Stone> safeStones) {
        for (int index = 0; index < 49; index++) {
            if (this.getField(index) != Stone.EMPTY && !safeStones.containsKey(index)) {
                ArrayList<Integer[]> neighbors = getNeighbors(index);
                for (Integer[] neighbor : neighbors) {
                    int neighborIndex = coordinatesToIndex(neighbor[0], neighbor[1]);
                    if (this.getField(neighborIndex) == Stone.EMPTY) {
                        makeSafeStoneChain(index, safeStones);
                        break;
                    }
                }
            }
        }
    }

    private void makeSafeStoneChain(int index, Map<Integer, Stone> safeStones) {
        Stack<Integer> stack = new Stack<>();
        stack.push(index);
        while (!stack.isEmpty()) {
            int currentIndex = stack.pop();
            if (safeStones.containsKey(currentIndex)) {
                continue;
            }

            safeStones.put(currentIndex, this.getField(currentIndex));

            ArrayList<Integer[]> neighbors = getNeighbors(currentIndex);
            for (Integer[] neighbor : neighbors) {
                int neighborIndex = coordinatesToIndex(neighbor[0], neighbor[1]);
                if (this.getField(neighborIndex) == this.getField(currentIndex)) {
                    stack.push(neighborIndex);
                }
            }
        }
    }

    public Map<Integer, Stone> unsafeStones(Map<Integer, Stone> safeStones) {
        Map<Integer, Stone> unsafeStones = new HashMap<>();
        for (int index = 0; index < 49; index++) {
            if (this.getField(index) != Stone.EMPTY && !safeStones.containsKey(index)) {
                unsafeStones.put(index, this.getField(index));
            }
        }
        return unsafeStones;
    }

    public boolean isCaptured(int index, Map<Integer, Stone> unsafeStones) {
        Stone color = this.getField(index);
        Stack<Integer> stack = new Stack<>();
        Set<Integer> visited = new HashSet<>();
        stack.push(index);

        while (!stack.isEmpty()) {
            int currentIndex = stack.pop();
            if (visited.contains(currentIndex)) {
                continue;
            }
            visited.add(currentIndex);

            ArrayList<Integer[]> neighbors = getNeighbors(currentIndex);
            for (Integer[] neighbor : neighbors) {
                int neighborIndex = coordinatesToIndex(neighbor[0], neighbor[1]);
                if (this.getField(neighborIndex) == Stone.EMPTY) {
                    return false;
                }
                if (this.getField(neighborIndex) == color && unsafeStones.containsKey(
                        neighborIndex)) {
                    stack.push(neighborIndex);
                }
            }
        }
        return true;
    }
    public Board deepCopy(Board board){
        Board deep = new Board();
        for (int i = 0; i < DIM; i++) {
            for (int j = 0; j < DIM; j++) {
                Stone stone = board.getFields()[i][j].getMark();
                deep.getFields()[i][j] = new Intersection(stone, board.getFields()[i][j].getLocation());
            }
        }
        return deep;
    }

}
