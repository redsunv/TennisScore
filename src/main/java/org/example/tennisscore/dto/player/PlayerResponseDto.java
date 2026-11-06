package org.example.tennisscore.dto.player;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class PlayerResponseDto {

    private Long id;
    private String name;

}