package org.example.tennisscore.model;

import lombok.Getter;

@Getter
public enum Point {
    ZERO("0"),
    FIFTEEN("15"),
    THIRTY("30"),
    FORTY("40"),
    ADVANTAGE("AD");


    // Доменная модель не должна знать то, как она отображается во View — это нарушает Принцип единой ответственности (SRP).
        // В идеале эта логика должна быть в маппере.
    private final  String display;

    Point(String display) {
        this.display = display;
    }
}



