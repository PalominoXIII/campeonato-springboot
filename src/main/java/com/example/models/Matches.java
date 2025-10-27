package com.example.models;

import jakarta.persistence.*;
import java.time.LocalDate; // [ALTERAÇÃO - GPT] Usar tipo de data para viabilizar +3 dias, dias consecutivos, etc.

@Entity
@Table(
        name = "matches",
        // [ALTERAÇÃO - GPT] Índices úteis para consultas de validação (datas, pares de times, campeonato).
        indexes = {
                @Index(name = "idx_matches_champ_date", columnList = "name_championship, match_date"),
                @Index(name = "idx_matches_home_date", columnList = "name_homeTeam, match_date"),
                @Index(name = "idx_matches_visit_date", columnList = "name_visitingTeam, match_date")
        }
)
public class Matches {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_matches", nullable = false)
    private long idMatches;

    @Column(name = "name_homeTeam", nullable = false)
    private String homeTeam;

    @Column(name = "name_visitingTeam", nullable = false)
    private String visitingTeam;

    @Column(name = "name_championship", nullable = true)
    private String championship;

    @Column(name = "match_date", nullable = false)
    private LocalDate matchDate;

    @Column(name = "home_team_goals", nullable = false)
    private int homeTeamGoals;

    @Column(name = "visiting_team_goals", nullable = false)
    private int visitingTeamGoals;

    @Column(name = "started_match", nullable = false)
    private boolean startedMatch;

    @Column(name = "finished_match", nullable = false)
    private boolean finishedMatch;

    // ========================= GETTERS E SETTERS =========================
    public long getIdMatches() {
        return idMatches;
    }

    public void setIdMatches(long idMatches) {
        this.idMatches = idMatches;
    }

    public String getHomeTeam() {
        return homeTeam;
    }

    public void setHomeTeam(String homeTeam) {
        this.homeTeam = homeTeam;
    }

    public String getVisitingTeam() {
        return visitingTeam;
    }

    public void setVisitingTeam(String visitingTeam) {
        this.visitingTeam = visitingTeam;
    }

    public String getChampionship() {
        return championship;
    }

    public void setChampionship(String championship) {
        this.championship = championship;
    }

    public LocalDate getMatchDate() {
        return matchDate;
    }

    public void setMatchDate(LocalDate matchDate) {
        this.matchDate = matchDate;
    }

    public int getHomeTeamGoals() {
        return homeTeamGoals;
    }

    public void setHomeTeamGoals(int homeTeamGoals) {
        this.homeTeamGoals = homeTeamGoals;
    }

    public int getVisitingTeamGoals() {
        return visitingTeamGoals;
    }

    public void setVisitingTeamGoals(int visitingTeamGoals) {
        this.visitingTeamGoals = visitingTeamGoals;
    }

    public boolean isStartedMatch() {
        return startedMatch;
    }

    public void setStartedMatch(boolean startedMatch) {
        this.startedMatch = startedMatch;
    }

    public boolean isFinishedMatch() {
        return finishedMatch;
    }

    public void setFinishedMatch(boolean finishedMatch) {
        this.finishedMatch = finishedMatch;
    }
}
