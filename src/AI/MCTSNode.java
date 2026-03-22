package AI;

import GameLogic.CaptureGoGame;
import java.util.ArrayList;
import java.util.List;

public class MCTSNode {
    private CaptureGoGame game;
    private MCTSNode parent;
    private List<MCTSNode> children;
    private int visits;
    private double wins;

    public MCTSNode(CaptureGoGame game, MCTSNode parent) {
        this.game = game;
        this.parent = parent;
        this.children = new ArrayList<>();
        this.visits = 0;
        this.wins = 0;
    }

    public CaptureGoGame getGame() {
        return game;
    }

    public MCTSNode getParent() {
        return parent;
    }

    public List<MCTSNode> getChildren() {
        return children;
    }

    public int getVisits() {
        return visits;
    }

    public double getWins() {
        return wins;
    }

    public void incrementVisits() {
        visits++;
    }

    public void addWins(double value) {
        wins += value;
    }

    public boolean isFullyExpanded() {
        return children.size() == game.getValidMoves().size();
    }

    public MCTSNode getBestChild() {
        MCTSNode bestChild = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (MCTSNode child : children) {
            double score = (child.wins / child.visits) + Math.sqrt(2 * Math.log(visits) / child.visits);
            if (score > bestScore) {
                bestScore = score;
                bestChild = child;
            }
        }
        return bestChild;
    }
}