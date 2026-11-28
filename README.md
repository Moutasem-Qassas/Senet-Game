# Senet — Expectiminimax AI

A console implementation of **Senet**, the ancient Egyptian race board game, with a computer
opponent that searches the game tree using **Expectiminimax**. Senet is played with throwing
sticks, so every turn has a random roll — plain minimax doesn't fit; the search has to
average over the possible rolls.

Written in plain Java (no dependencies). University AI course project.

## How the AI works

- **Three kinds of nodes:** MAX (computer's move), MIN (opponent's move) and CHANCE (the roll).
- **Chance nodes** weight each outcome by its real probability. Four two-sided sticks give
  rolls 1–5 with probabilities 4/16, 6/16, 4/16, 1/16, 1/16 (`Stick.PROB`).
- **Depth-limited search** (1–10, chosen at start). At the depth limit, a **heuristic**
  scores the board: pawn progress, pawns already exited, and the special squares near the
  end of the board (safe squares are rewarded, risky ones penalised, starting with the leading pawn).
- **Debug mode** prints the value of every candidate move and how many states were explored.

```
MAX ── move ──► CHANCE ── roll (p) ──► MIN ── move ──► CHANCE ── … ──► heuristic
```

## Project structure

```
src/game/    Board, pawns, squares, move rules, sticks, game loop (GameController, Main)
src/search/  Expectiminimax, Heuristic, SearchResult
src/type/    PlayerType, SquareType
```

## Run

```bash
javac -d out $(find src -name "*.java")
java -cp out game.Main
```

Pick a mode (human vs computer, computer vs human, computer vs computer), a search depth,
and whether to show debug output. Or open the folder in IntelliJ IDEA and run `game.Main`.
