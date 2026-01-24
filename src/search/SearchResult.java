package search;

import game.Move;

public class SearchResult {

    public Move bestMove;
    public double score;
    public int states;

    public SearchResult(Move move, double score, int states) {
        this.bestMove = move;
        this.score = score;
        this.states = states;
    }
}