package org.example.tennisscore.model;


import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
public class SetScore {

    private final Map<Side, Integer> games = new HashMap<>();
    private Side winnerSide;
    private boolean tieBreak = false;
    private final TieBreakScore tieBreakScore = new TieBreakScore();

    public SetScore() {
        games.put(Side.FIRST, 0);
        games.put(Side.SECOND, 0);
    }


    public void addGame(Side side) {
        if (isFinished()) {
            throw new IllegalStateException("Сет закончен, победитель:" + winnerSide);
        }
        if (tieBreak) {
            addTieBreakPoints(side);
            return;
        }

        games.merge(side, 1, Integer::sum);

        int currentSide = games.get(side);
        int oppositeSide = games.get(side.opposite());

        if (currentSide == 6 && oppositeSide == 6) {
            tieBreak = true;

        } else if (currentSide >= 6 && currentSide - oppositeSide >= 2) {
            winnerSide = side;
        }

    }

    private void addTieBreakPoints(Side side) {
        tieBreakScore.addPoint(side);

        if (tieBreakScore.isFinished()) {
            Side winner = tieBreakScore.getWinnerSide();
            games.merge(winner, 1, Integer::sum);
            winnerSide = winner;
            tieBreak = false;

        }


    }

    public boolean isFinished() {
        return winner().isPresent();
    }


    public Optional<Side> winner() {
        return Optional.ofNullable(winnerSide);
    }
}
