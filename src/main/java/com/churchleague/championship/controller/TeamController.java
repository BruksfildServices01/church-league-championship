package com.churchleague.championship.controller;

import com.churchleague.championship.model.Team;
import com.churchleague.championship.service.TeamService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@CrossOrigin(origins = "*") // permite integração com o front
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping
    public List<Team> getAll() {
        return teamService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Team> getById(@PathVariable Long id) {
        return teamService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Team> create(@RequestBody Team team) {
        return ResponseEntity.ok(teamService.save(team));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Team> update(@PathVariable Long id, @RequestBody Team dto) {
        return teamService.findById(id)
                .map(existing -> {
                    // copie apenas os campos editáveis
                    existing.setName(dto.getName());
                    existing.setSigla(dto.getSigla());
                    existing.setCaptain(dto.getCaptain());
                    existing.setPhone(dto.getPhone());
                    existing.setPlayers(dto.getPlayers());
                    existing.setStatus(dto.getStatus());
                    existing.setNotes(dto.getNotes());

                    return ResponseEntity.ok(teamService.update(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        teamService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
