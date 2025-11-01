package com.churchleague.championship.repository;

import com.churchleague.championship.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, Long> {
    boolean existsBySigla(String sigla);
    boolean existsBySiglaAndIdNot(String sigla, Long id);
}
