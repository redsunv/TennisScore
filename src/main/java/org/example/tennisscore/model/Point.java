package org.example.tennisscore.model;

import lombok.Getter;

@Getter
public enum Point {
    ZERO(0),
    FIFTEEN(15),
    THIRTY(30),
    FORTY(40);
   private  final int value;

    Point(int value) {
        this.value = value;
    }

}
