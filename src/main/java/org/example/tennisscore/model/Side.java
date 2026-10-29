package org.example.tennisscore.model;


public enum Side {
    FIRST,
    SECOND;

    public Side opposite() {
        if (this == FIRST) {
            return SECOND;
        } else {
            return FIRST;
        }

    }
}
