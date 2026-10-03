package org.example.tennisscore.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@ToString

@Entity
@Table(name = "players")
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

@Column(name = "name", nullable = false, unique = true, length = 250)
    private String name;

    public Player(String name) {
        this.name = name;
    }


}

