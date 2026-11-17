package org.example.tennisscore.model;


import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


public class GameScore implements Score {

    private final Map<Side, Point> points = new HashMap<>();
    private Side winnerSide;

    public GameScore() {
        points.put(Side.FIRST, Point.ZERO);
        points.put(Side.SECOND, Point.ZERO);
    }
    public Point getPoint(Side side) {
        return points.get(side);

    }
    public Map<Side, Point> getPoints() {
        return Collections.unmodifiableMap(points);
    }

    @Override
    public void addPoint(Side side) {
        if (isFinished()) {
            throw new IllegalStateException("Игра закончена, победитель:" + winnerSide);
        }

        Point currentPoint = points.get(side);

        switch (currentPoint) {
            case ZERO -> points.put(side, Point.FIFTEEN);

            case FIFTEEN -> points.put(side, Point.THIRTY);

            case THIRTY -> points.put(side, Point.FORTY);

            case FORTY -> {
                if (!points.get(side.opposite()).equals(Point.FORTY)
                        && (!points.get(side.opposite()).equals(Point.ADVANTAGE))) {
                    winnerSide = side;


                } else if (points.get(side.opposite()).equals(Point.ADVANTAGE)) {
                    points.put(side, Point.FORTY);
                    points.put(side.opposite(), Point.FORTY);
                } else if (points.get(side.opposite()).equals(Point.FORTY)) {
                    points.put(side, Point.ADVANTAGE);
                }

            }
            case ADVANTAGE -> {
                if (points.get(side.opposite()).equals(Point.FORTY)) {
                    winnerSide = side;

                } else {
                    throw new IllegalStateException(
                            "Некорректное состояние: ADVANTAGE против " + side.opposite());
                }

            }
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
