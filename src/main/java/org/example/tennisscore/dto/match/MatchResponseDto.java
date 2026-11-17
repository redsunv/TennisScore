package org.example.tennisscore.dto.match;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MatchResponseDto {
    private Long id;
    private String firstPlayerName;
    private String secondPlayerName;
    private String winnerName;
}
