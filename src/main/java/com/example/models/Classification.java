package com.example.models;

import jakarta.persistence.*;

@Entity
@Table(
        name = "classification",
        uniqueConstraints = @UniqueConstraint(name = "uk_championship_team", columnNames = {"championship", "team"}) // GPT
)
public class Classification {
    //ATRIBUTOS
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_classification", nullable = false)
    private Long idClassification;

    @Column(name = "team", nullable = false)
    private String team;

    @Column(name = "championship", nullable = false)
    private String championship;

    @Column(name = "score", nullable = false)
    private int score;

    @Column(name = "win", nullable = false)
    private int wins;

    @Column(name = "lose", nullable = false)
    private int losses;

    @Column(name = "draw", nullable = false)
    private int draws;

    @Column(name = "goals_scored", nullable = false)
    private int goalsScored;

    @Column(name = "goals_conceded", nullable = false)
    private int goalsConceded;

    @Column(name = "goals_difference", nullable = false)
    private int goalsDifference;

    public Classification() {
    }

    // ============================ GETTERS/SETTERS ============================

    public Long getIdClassification() {
        return idClassification;
    }

    public void setIdClassification(Long idClassification) {
        this.idClassification = idClassification;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public String getChampionship() {
        return championship;
    }

    public void setChampionship(String championship) {
        this.championship = championship;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    // GPT: NOVOS getters/setters para contadores (substituem os booleans)
    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    public int getDraws() {
        return draws;
    }

    public void setDraws(int draws) {
        this.draws = draws;
    }

    public int getGoalsScored() {
        return goalsScored;
    }

    public void setGoalsScored(int goalsScored) {
        this.goalsScored = goalsScored;
    }

    public int getGoalsConceded() {
        return goalsConceded;
    }

    public void setGoalsConceded(int goalsConceded) {
        this.goalsConceded = goalsConceded;
    }

    public int getGoalsDifference() {
        return goalsDifference;
    }

    public void setGoalsDifference(int goalsDifference) {
        this.goalsDifference = goalsDifference;
    }

    // ============================ INVARIANTES DERIVADAS ============================

    // GPT: recalcula campos DERIVADOS antes de salvar/atualizar (fonte da verdade = wins/draws e gols)
    @PrePersist
    @PreUpdate
    private void recalcDerivedFields() {
        // GPT: score padrão de futebol: 3 por vitória, 1 por empate
        this.score = (wins * 3) + (draws);
        // GPT: saldo = gols pró - gols contra (pode ser negativo)
        this.goalsDifference = this.goalsScored - this.goalsConceded;
    }

    // ============================ MÉTODOS DE APOIO (opcionais) ============================

    // GPT: helpers que o Service pode usar para atualizar após cada partida
    public void addWin(int goalsFor, int goalsAgainst) { // GPT
        this.wins += 1;
        this.goalsScored += goalsFor;
        this.goalsConceded += goalsAgainst;
        recalcDerivedFields(); // GPT
    }

    public void addDraw(int goalsFor, int goalsAgainst) { // GPT
        this.draws += 1;
        this.goalsScored += goalsFor;
        this.goalsConceded += goalsAgainst;
        recalcDerivedFields(); // GPT
    }

    public void addLoss(int goalsFor, int goalsAgainst) { // GPT
        this.losses += 1;
        this.goalsScored += goalsFor;
        this.goalsConceded += goalsAgainst;
        recalcDerivedFields(); // GPT
    }
}
