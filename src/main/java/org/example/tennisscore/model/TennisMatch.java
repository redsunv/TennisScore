package org.example.tennisscore.model;

import lombok.Getter;

import java.util.*;

@Getter
public class TennisMatch implements Score {

    private final Map<Side, Integer> setsWin = new HashMap<>();
    private final List<SetScore> completedSets = new ArrayList<>();
    private Side winnerSide;
    private SetScore setScore = new SetScore();


    public TennisMatch() {
        setsWin.put(Side.FIRST, 0);
        setsWin.put(Side.SECOND, 0);
    }


    @Override
    public void addPoint(Side side) {
        if (isFinished()) {
            throw new IllegalStateException("Матч завершен, победитель:" + winnerSide);
        }

        setScore.addPoint(side);

        if (!setScore.isFinished()) {
            return;
        }

        Side setWinner = setScore.winner().orElseThrow(() -> new IllegalStateException("Сет не закончен"));
        setsWin.merge(setWinner, 1, Integer::sum);
        completedSets.add(setScore);

        int currentPoints = setsWin.get(setWinner);
        int oppositePoints = setsWin.get(setWinner.opposite());

        if (currentPoints == 2 && oppositePoints <= 1) {
            winnerSide = setWinner;
        } else {
            setScore = new SetScore();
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
