package com.churchleague.championship.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer roundNumber; // rodada: 1, 2, 3...

    @ManyToOne(optional = false)
    private Tournament tournament;

    @ManyToOne(optional = false)
    private Team homeTeam;

    @ManyToOne(optional = false)
    private Team awayTeam;

    private Integer homeGoals;
    private Integer awayGoals;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private MatchStatus status = MatchStatus.AGENDADO;

    @Column(length = 500)
    private String notes;
}
