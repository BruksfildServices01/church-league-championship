package com.churchleague.championship.controller;

import com.churchleague.championship.model.Match;
import com.churchleague.championship.model.MatchStatus;
import com.churchleague.championship.service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService service;

    // 1) GERAR JOGOS
    @PostMapping("/generate/{tournamentId}")
    public List<Match> generate(@PathVariable Long tournamentId,
                                @RequestParam(defaultValue = "false") boolean hasReturn) {
        try {
            return service.generateRoundRobin(tournamentId, hasReturn);
        } catch (IllegalStateException e) {
            // aqui cai quando não tem 2 times inscritos
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // 2) (opcional) regenerar – semântico
    @PostMapping("/tournament/{tournamentId}/regenerate")
    public List<Match> regenerate(@PathVariable Long tournamentId,
                                  @RequestParam(defaultValue = "false") boolean hasReturn) {
        try {
            return service.generateRoundRobin(tournamentId, hasReturn);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // 3) listar todos os jogos do campeonato
    @GetMapping("/tournament/{tournamentId}")
    public List<Match> listByTournament(@PathVariable Long tournamentId,
                                        @RequestParam(required = false) Integer round) {
        if (round != null) {
            return service.listByTournamentAndRound(tournamentId, round);
        }
        return service.listByTournament(tournamentId);
    }

    // 4) atualizar resultado normal
    @PutMapping("/{matchId}/result")
    public Match updateResult(@PathVariable Long matchId,
                              @RequestParam Integer homeGoals,
                              @RequestParam Integer awayGoals,
                              @RequestParam(defaultValue = "FINALIZADO") MatchStatus status) {
        return service.updateResult(matchId, homeGoals, awayGoals, status);
    }

    // 5) marcar WO
    @PutMapping("/{matchId}/wo")
    public Match applyWO(@PathVariable Long matchId,
                         @RequestParam(defaultValue = "HOME") String winnerSide) {
        return service.applyWO(matchId, winnerSide);
    }

    // 6) só futuros
    @GetMapping("/tournament/{tournamentId}/next")
    public List<Match> listNext(@PathVariable Long tournamentId) {
        return service.listByTournamentAndStatus(tournamentId, MatchStatus.AGENDADO);
    }

    // 7) só finalizados
    @GetMapping("/tournament/{tournamentId}/finished")
    public List<Match> listFinished(@PathVariable Long tournamentId) {
        return service.listByTournamentAndStatus(tournamentId, MatchStatus.FINALIZADO);
    }
}
