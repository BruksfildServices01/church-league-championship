package com.churchleague.championship.service;

import com.churchleague.championship.model.*;
import com.churchleague.championship.repository.MatchRepository;
import com.churchleague.championship.repository.TeamRepository;
import com.churchleague.championship.repository.TournamentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepo;
    private final TournamentRepository tournamentRepo;
    private final TeamRepository teamRepo;

    // ===== LISTAGENS =====

    public List<Match> listByTournament(Long tournamentId) {
        Tournament t = tournamentRepo.findById(tournamentId).orElseThrow();
        return matchRepo.findByTournamentOrderByRoundNumberAsc(t);
    }

    public List<Match> listByTournamentAndStatus(Long tournamentId, MatchStatus status) {
        Tournament t = tournamentRepo.findById(tournamentId).orElseThrow();
        return matchRepo.findByTournamentAndStatusOrderByRoundNumberAsc(t, status);
    }

    public List<Match> listByTournamentAndRound(Long tournamentId, int round) {
        Tournament t = tournamentRepo.findById(tournamentId).orElseThrow();
        return matchRepo.findByTournamentAndRoundNumberOrderByRoundNumberAsc(t, round);
    }

    // ===== GERAR TABELA =====

    public List<Match> generateRoundRobin(Long tournamentId, boolean hasReturn) {
        Tournament t = tournamentRepo.findById(tournamentId).orElseThrow();

        // 1) pegar só times INSCRITOS
        List<Team> teams = new ArrayList<>();
        if (t.getTeams() != null && !t.getTeams().isEmpty()) {
            teams.addAll(t.getTeams());
        }

        // 2) validar
        if (teams.size() < 2) {
            throw new IllegalStateException("Cadastre ao menos 2 times (ou inscreva-os no campeonato) para gerar a tabela.");
        }

        // 3) algoritmo do círculo
        List<Team> rotating = new ArrayList<>(teams);

        // se for ímpar, põe folga
        if (rotating.size() % 2 != 0) {
            rotating.add(null);
        }

        int n = rotating.size();
        int rounds = n - 1;
        List<Match> allMatches = new ArrayList<>();

        for (int r = 0; r < rounds; r++) {
            for (int i = 0; i < n / 2; i++) {
                Team a = rotating.get(i);
                Team b = rotating.get(n - 1 - i);

                if (a != null && b != null) {
                    boolean evenRound = (r % 2 == 0);
                    Team home = evenRound ? a : b;
                    Team away = evenRound ? b : a;

                    Match m = Match.builder()
                            .tournament(t)
                            .roundNumber(r + 1)
                            .homeTeam(home)
                            .awayTeam(away)
                            .status(MatchStatus.AGENDADO)
                            .build();

                    allMatches.add(m);
                }
            }

            // rotação
            List<Team> next = new ArrayList<>();
            next.add(rotating.get(0));
            next.add(rotating.get(n - 1));
            next.addAll(rotating.subList(1, n - 1));
            rotating = next;
        }

        // 4) returno
        if (hasReturn) {
            int baseRound = rounds;
            List<Match> returnLeg = new ArrayList<>();
            for (Match m : allMatches) {
                Match rev = Match.builder()
                        .tournament(t)
                        .roundNumber(m.getRoundNumber() + baseRound)
                        .homeTeam(m.getAwayTeam())
                        .awayTeam(m.getHomeTeam())
                        .status(MatchStatus.AGENDADO)
                        .build();
                returnLeg.add(rev);
            }
            allMatches.addAll(returnLeg);
        }

        // 5) apagar jogos antigos desse campeonato
        List<Match> old = matchRepo.findByTournamentOrderByRoundNumberAsc(t);
        old.forEach(m -> matchRepo.deleteById(m.getId()));

        // 6) salvar
        return matchRepo.saveAll(allMatches);
    }

    // ===== LANÇAR RESULTADO =====

    public Match updateResult(Long matchId,
                              Integer homeGoals,
                              Integer awayGoals,
                              MatchStatus status) {
        Match m = matchRepo.findById(matchId).orElseThrow();

        // impedir re-lançar jogo já finalizado
        if (m.getStatus() == MatchStatus.FINALIZADO) {
            throw new IllegalStateException("Este jogo já foi finalizado.");
        }

        m.setHomeGoals(homeGoals);
        m.setAwayGoals(awayGoals);
        if (status != null) {
            m.setStatus(status);
        } else {
            m.setStatus(MatchStatus.FINALIZADO);
        }

        return matchRepo.save(m);
    }

    // ===== WO =====

    public Match applyWO(Long matchId, String winnerSide) {
        Match m = matchRepo.findById(matchId).orElseThrow();
        Tournament t = m.getTournament();

        if ("HOME".equalsIgnoreCase(winnerSide)) {
            m.setHomeGoals(t.getWoHomeGoals());
            m.setAwayGoals(t.getWoAwayGoals());
        } else {
            m.setHomeGoals(t.getWoAwayGoals());
            m.setAwayGoals(t.getWoHomeGoals());
        }

        m.setStatus(MatchStatus.FINALIZADO);
        return matchRepo.save(m);
    }
}
