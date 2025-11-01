package com.churchleague.championship.service;

import com.churchleague.championship.model.Team;
import com.churchleague.championship.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TeamService {

    private final TeamRepository teamRepository;

    public TeamService(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    public List<Team> findAll() {
        return teamRepository.findAll();
    }

    public Optional<Team> findById(Long id) {
        return teamRepository.findById(id);
    }

    // POST (criação)
    public Team save(Team team) {
        if (teamRepository.existsBySigla(team.getSigla())) {
            throw new RuntimeException("Sigla já cadastrada!");
        }
        return teamRepository.save(team);
    }

    // PUT (atualização)
    public Team update(Team team) {
        if (team.getId() == null) {
            throw new IllegalArgumentException("Id obrigatório para atualização.");
        }
        if (teamRepository.existsBySiglaAndIdNot(team.getSigla(), team.getId())) {
            throw new RuntimeException("Sigla já cadastrada para outro time!");
        }
        return teamRepository.save(team);
    }

    public void delete(Long id) {
        teamRepository.deleteById(id);
    }
}

