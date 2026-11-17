package org.example.tennisscore.model;


import lombok.Getter;

import java.util.*;


public class TennisMatch implements Score {

    private final Map<Side, Integer> setsWon = new HashMap<>();
    private final List<SetScore> completedSets = new ArrayList<>();


    @Getter
    private SetScore setScore = new SetScore();

    public Integer getSetsWon(Side side) {
        return setsWon.get(side);

    }
    public Map<Side, Integer> getSetsWon() {
        return Collections.unmodifiableMap(setsWon);
    }

    public List<SetScore> getCompletedSets() {
        return Collections.unmodifiableList(completedSets);
    }


    public TennisMatch() {
        setsWon.put(Side.FIRST, 0);
        setsWon.put(Side.SECOND, 0);
    }


    @Override
    public void addPoint(Side side) {
        if (isFinished()) {
            throw new IllegalStateException("Матч завершен, победитель:" + winner().orElseThrow());
        }

        setScore.addPoint(side);

        if (!setScore.isFinished()) {
            return;
        }

        Side setWinner = setScore.winner().orElseThrow();
        setsWon.merge(setWinner, 1, Integer::sum);
        completedSets.add(setScore);

        if (!isFinished()) {
            setScore = new SetScore();
        }
    }

    @Override
    public boolean isFinished() {
        return winner().isPresent();
    }

    @Override
    public Optional<Side> winner() {
        for (Side side : Side.values()) {
            if (setsWon.get(side) >= 2) {
                return Optional.of(side);
            }

        }
        return Optional.empty();
    }
}
