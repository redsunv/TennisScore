package org.example.tennisscore.model;


import lombok.Getter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


public class SetScore implements Score {

    private final Map<Side, Integer> games = new HashMap<>();
    @Getter
    private boolean tieBreak = false;
    private final TieBreakScore tieBreakScore = new TieBreakScore();
    private GameScore currentGame = new GameScore();

    public SetScore() {
        games.put(Side.FIRST, 0);
        games.put(Side.SECOND, 0);
    }

    public Point getPoint(Side side) {
        if (tieBreak){
            return null;
        }
        return currentGame.getPoint(side);

    }
    public Integer getTieBreakPoint(Side side){
            if (!tieBreak){
                return null;
            }
            if (tieBreakScore.getTieBreakPoints().isEmpty()) {
                return null;
            }
            return tieBreakScore.getTieBreakPoint(side);
        }



    public Map<Side, Integer> getGames() {
        return Collections.unmodifiableMap(games);
    }

    @Override
    public void addPoint(Side side) {

        if (isFinished()) {
            throw new IllegalStateException("Сет закончен, победитель: " + winner().orElseThrow());
        }

        if (tieBreak) {
            addTieBreakPoints(side);
            return;
        }

        currentGame.addPoint(side);
        if (!currentGame.isFinished()) {
            return;
        }

        Side gameWinner = currentGame.winner().orElseThrow();
        games.merge(gameWinner, 1, Integer::sum);

        int currentGame = games.get(gameWinner);
        int oppositeGame = games.get(gameWinner.opposite());

        if (currentGame == 6 && oppositeGame == 6) {
            tieBreak = true;
            return;
        }
        if (!isFinished()) {
            this.currentGame = new GameScore();

        }
    }

    private void addTieBreakPoints(Side side) {
        tieBreakScore.addPoint(side);

        if (tieBreakScore.isFinished()) {
            Side winner = tieBreakScore.winner().orElseThrow(() -> new IllegalStateException("Тай-брейк не закончен"));
            games.merge(winner, 1, Integer::sum);

            tieBreak = false;


        }


    }

    @Override
    public boolean isFinished() {
        return winner().isPresent();
    }

    @Override
    public Optional<Side> winner() {
        Optional<Side> tieBreakWinner = tieBreakScore.winner();
        if (tieBreakWinner.isPresent()) {
            return tieBreakWinner;
        }
        for (Side side : Side.values()) {
            int currentGame = games.get(side);
            int oppositeGame = games.get(side.opposite());

            if (currentGame >= 6 && currentGame - oppositeGame >= 2) {
                return Optional.of(side);
            }


        }
        return Optional.empty();
    }
}
