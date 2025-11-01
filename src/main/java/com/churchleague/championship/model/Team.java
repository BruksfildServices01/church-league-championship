package com.churchleague.championship.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

/**
 * Entidade que representa um time no campeonato.
 * Contém informações básicas como nome, sigla, capitão e elenco.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;   // Nome do time

    @Column(unique = true, nullable = false, length = 4)
    private String sigla;  // Sigla (ex: LDF, FJU, JOV)

    private String captain; // Nome do capitão
    private String phone;   // Telefone do capitão

    @ElementCollection
    private List<String> players; // Lista simples de nomes de jogadores

    private String status; // "ativo" ou "inativo"
    private String notes;  // Observações extras
}
