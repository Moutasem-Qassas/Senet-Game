package search;

import game.Board;
import game.Move;
import game.Pawn;
import game.Player;
import game.Stick;

import java.util.List;

public class Expectiminimax {

    public int maxDepth;
    public boolean debug;
    public int nodes;
    public Heuristic heuristic;
    public Player computer;

    private static final double WIN_SCORE = 10000;
    private static final double LOSE_SCORE = -10000;

    public Expectiminimax(int depth, boolean debug) {
        this.maxDepth = depth;
        this.debug = debug;
        this.heuristic = new Heuristic();
    }

    public SearchResult search(Board board, Player player, int roll) {
        nodes = 0;
        computer = player;

        List<Move> moves = board.getValidMoves(player, roll);

        if (moves.isEmpty()) {
            return new SearchResult(null, 0, 0);
        }

        Move best = null;
        double bestVal = Double.NEGATIVE_INFINITY;

        moves.sort((a, b) -> compareMoves(board, a, b));

        for (Move move : moves) {
            Board copy = board.copy();
            applyMove(copy, move);

            Player me = (computer.id == 1) ? copy.player1 : copy.player2;
            if (me.exited == Board.PAWNS) {
                if (debug) System.out.println("Move: " + move + " -> WIN!");
                return new SearchResult(move, WIN_SCORE, nodes);
            }

            double val = chance(copy, maxDepth - 1, false);

            if (debug) {
                System.out.println("Move: " + move + " -> " + String.format("%.2f", val));
            }

            if (val > bestVal) {
                bestVal = val;
                best = move;
            }
        }

        return new SearchResult(best, bestVal, nodes);
    }

    private int compareMoves(Board board, Move a, Move b) {
        int scoreA = 0, scoreB = 0;

        if (a.isExit) scoreA += 100;
        if (b.isExit) scoreB += 100;

        if (a.isSwap) scoreA += 50;
        if (b.isSwap) scoreB += 50;

        scoreA += a.from;
        scoreB += b.from;

        return scoreB - scoreA;
    }

    private double chance(Board board, int depth, boolean isMax) {
        nodes++;

        if (depth <= 0) {
            Player comp = (computer.id == 1) ? board.player1 : board.player2;
            return heuristic.evaluate(board, comp);
        }

        if (board.player1.exited == Board.PAWNS) {
            return (computer.id == 1) ? WIN_SCORE : LOSE_SCORE;
        }

        if (board.player2.exited == Board.PAWNS) {
            return (computer.id == 2) ? WIN_SCORE : LOSE_SCORE;
        }

        double expected = 0;
        int[] rolls = {1, 2, 3, 4, 5};

        for (int roll : rolls) {
            double prob = Stick.PROB[roll - 1];
            double val;

            if (isMax) val = max(board, depth, roll);
            else val = min(board, depth, roll);

            expected += prob * val;
        }

        return expected;
    }

    private double max(Board board, int depth, int roll) {
        nodes++;

        Player player;
        if (computer.id == 1) player = board.player1;
        else player = board.player2;

        List<Move> moves = board.getValidMoves(player, roll);

        if (moves.isEmpty()) {
            return chance(board, depth - 1, false);
        }

        double maxVal = Double.NEGATIVE_INFINITY;

        for (Move move : moves) {
            Board copy = board.copy();
            applyMove(copy, move);

            Player me = (computer.id == 1) ? copy.player1 : copy.player2;
            if (me.exited == Board.PAWNS) {
                return WIN_SCORE;
            }

            double val = chance(copy, depth - 1, false);
            if (val > maxVal) maxVal = val;

            if (maxVal >= WIN_SCORE) break;
        }

        return maxVal;
    }

    private double min(Board board, int depth, int roll) {
        nodes++;

        Player opponent;
        if (computer.id == 1) opponent = board.player2;
        else opponent = board.player1;

        List<Move> moves = board.getValidMoves(opponent, roll);

        if (moves.isEmpty()) {
            return chance(board, depth - 1, true);
        }

        double minVal = Double.POSITIVE_INFINITY;

        for (Move move : moves) {
            Board copy = board.copy();
            applyMove(copy, move);

            Player opp = (computer.id == 1) ? copy.player2 : copy.player1;
            if (opp.exited == Board.PAWNS) {
                return LOSE_SCORE;
            }

            double val = chance(copy, depth - 1, true);
            if (val < minVal) minVal = val;

            if (minVal <= LOSE_SCORE) break;
        }

        return minVal;
    }

    private void applyMove(Board board, Move move) {
        Player player;
        if (move.pawn.owner.id == 1) player = board.player1;
        else player = board.player2;

        for (Pawn pawn : player.pawns) {
            if (pawn.position == move.from) {
                Move m = new Move(pawn, move.from, move.to);
                m.isExit = move.isExit;
                m.isSwap = move.isSwap;
                board.doMove(m);
                break;
            }
        }
    }
}