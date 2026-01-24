package search;

import game.Board;
import game.Pawn;
import game.Player;

public class Heuristic {

    public double evaluate(Board board, Player computer) {
        Player opponent = getOpponent(board, computer);
        return calculateScore(computer, opponent);
    }

    private Player getOpponent(Board board, Player computer) {
        if (computer.id == 1) return board.player2;
        else return board.player1;
    }

    private Pawn getMostAdvanced(Player player) {
        Pawn best = null;
        int maxPos = -2;
        for (Pawn p : player.pawns) {
            if (p.position > maxPos) {
                maxPos = p.position;
                best = p;
            }
        }
        return best;
    }

    private double calculateScore(Player player, Player opponent) {
        double score = 0;
        Pawn leader = getMostAdvanced(player);

        boolean leaderSafe = (leader != null && (leader.position == 25 || leader.position == 29));

        for (Pawn p : player.pawns) {
            int pos = p.position;
            boolean isLeader = (p == leader);

            if (pos == -1) {
                score += 3000;
                continue;
            }

            if (isLeader) {
                if (pos == 29) {
                    score += 1800;
                }
                else if (pos == 25) {
                    score += 1500;
                }
                else if (pos == 28) {
                    score -= 1000;
                }
                else if (pos == 27) {
                    score -= 1000;
                }
                else if (pos == 26) {
                    score -= 1000;
                }
                else {
                    score += pos * 20;
                }
            }
            else {
                if (leaderSafe) {
                    if (pos == 29) {
                        score += 500;
                    }
                    else if (pos == 25) {
                        score += 400;
                    }
                    else if (pos >= 26 && pos <= 28) {
                        score -= 200;
                    }
                    else {
                        score += pos * 5;
                    }
                }
                else {
                    score += pos;
                }
            }
        }

        if (leaderSafe) {
            for (Pawn p : opponent.pawns) {
                if (p.position == -1) {
                    score -= 300;
                } else {
                    score += (30 - p.position) * 5;
                }
            }
        }

        return score;
    }
}