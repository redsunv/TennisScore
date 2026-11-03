package org.example.tennisscore.model;


import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
public class SetScore implements Score {

    private final Map<Side, Integer> games = new HashMap<>();
    private Side winnerSide;
    private boolean tieBreak = false;
    private final TieBreakScore tieBreakScore = new TieBreakScore();
    private GameScore currentGame = new GameScore();

    public SetScore() {
        games.put(Side.FIRST, 0);
        games.put(Side.SECOND, 0);
    }

    @Override
    public void addPoint(Side side) {

        if (isFinished()) {
            throw new IllegalStateException("Сет закончен, победитель: " + winnerSide);
        }

        if (tieBreak) {
            addTieBreakPoints(side);
            return;
        }

        currentGame.addPoint(side);
        if (!currentGame.isFinished()) {
            return;
        }

        Side gameWinner = currentGame.getWinnerSide();
        games.merge(gameWinner, 1, Integer::sum);

        int currentPoints = games.get(gameWinner);
        int oppositePoints = games.get(gameWinner.opposite());

        if (currentPoints == 6 && oppositePoints == 6) {
            tieBreak = true;
        } else if (currentPoints >= 6 && currentPoints - oppositePoints >= 2) {
            winnerSide = gameWinner;
        }

        currentGame = new GameScore();
    }

    private void addTieBreakPoints(Side side) {
        tieBreakScore.addPoint(side);

        if (tieBreakScore.isFinished()) {
            Side winner = tieBreakScore.winner().orElseThrow(() -> new IllegalStateException("Тай-брейк не закончен"));
            games.merge(winner, 1, Integer::sum);
            winnerSide = winner;
            tieBreak = false;
            currentGame = new GameScore();

        }


    }

    @Override
    public boolean isFinished() {
        return winner().isPresent();
    }

    @Override
    public Optional<Side> winner() {
        return Optional.ofNullable(winnerSide);
    }
}
