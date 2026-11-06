package org.example.tennisscore.model;

import lombok.Getter;

@Getter
public enum Point {
    ZERO("0"),
    FIFTEEN("15"),
    THIRTY("30"),
    FORTY("40"),
    ADVANTAGE("AD");


    private final  String display;

    Point(String display) {
        this.display = display;
    }
}



