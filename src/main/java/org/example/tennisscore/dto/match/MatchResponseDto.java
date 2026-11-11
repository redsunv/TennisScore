package org.example.tennisscore.dto.match;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.tennisscore.dto.player.PlayerScoreDto;


@Setter
@Getter
@NoArgsConstructor
public class MatchResponseDto {

    private PlayerScoreDto firstPlayer;
    private PlayerScoreDto secondPlayer;
    private String winner;

}
