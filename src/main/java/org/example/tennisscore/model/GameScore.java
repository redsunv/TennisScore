package org.example.tennisscore.model;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
public class GameScore implements Score {

    private final Map<Side, Point> points = new HashMap<>();
    private Side isWiner;

    public GameScore() {
        points.put(Side.FIRST, Point.ZERO);
        points.put(Side.SECOND, Point.ZERO);
    }

    @Override
    public void addPoint(Side side) {
        Point currentSide = points.get(side);
        switch (currentSide) {
            case ZERO -> points.put(side, Point.FIFTEEN);

            case FIFTEEN -> points.put(side, Point.THIRTY);

            case THIRTY -> points.put(side, Point.FORTY);

            case FORTY -> points.put(side, Point.FORTY);


        }


    }

    @Override
    public boolean isFinished() {
        return winner().isPresent();
    }

    @Override
    public Optional<Side> winner() {
        return Optional.ofNullable(isWiner);
    }

}
