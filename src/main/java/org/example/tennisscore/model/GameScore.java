package org.example.tennisscore.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


public class GameScore implements Score{

    private final Map<Side,Point> points = new HashMap<>();

    public GameScore() {
        points.put(Side.FIRST, Point.ZERO);
        points.put(Side.SECOND, Point.ZERO);
    }
    @Override
    public void addPoint(Side side) {

    }

    @Override
    public boolean isFinished() {
        return false;
    }

    @Override
    public Optional<Side> winner() {
        return Optional.empty();
    }

}
