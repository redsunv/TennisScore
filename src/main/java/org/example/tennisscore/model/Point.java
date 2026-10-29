package org.example.tennisscore.model;

import lombok.Getter;


@Getter
public enum Point {
    ZERO(0),
    FIFTEEN(15),
    THIRTY(30),
    FORTY(40),
    ADVANTAGE("ADV");

    private int value;
    private String adv;

    Point(int value) {
        this.value = value;
    }


    Point(String adv) {
        this.adv = adv;
    }}

