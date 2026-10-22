package org.example.tennisscore.model;



import java.util.Optional;

public interface Score {
    void addPoint(Side side);
    boolean isFinished();
   Optional<Side> winner();

}
