package org.example.tennisscore.model;


public enum Side {
    FIRST,
    SECOND;

    // Хорошим подходом в таких методах enum является использование switch-выражение вместо else без условий,
        // чтобы при добавлении нового значения компилятор заставлял явно его обработать,
        // а не позволял молча возвращать значение из общей ветки else.
        // Хотя здесь других значений не предвидится, стоит использовать наиболее удачные практики.
    public Side opposite() {
        if (this == FIRST) {
            return SECOND;
        } else {
            return FIRST;
        }

    }
}
