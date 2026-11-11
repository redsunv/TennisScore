package org.example.tennisscore.dto.player;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlayerScoreDto {
    private String name;
    private String points;
    private Integer games;
    private Integer sets;
    private Integer tieBreakPoints;
}
