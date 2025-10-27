package com.example.models;

import jakarta.persistence.*;

@Entity
@Table(
        name = "championship",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_championship_name_year",  // GPT
                columnNames = {"name_championship", "year_championship"} // GPT
        )
)
public class Championship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idChampionship;


    @Column(name = "name_championship", nullable = false)
    private String nameChampionship;


    @Column(name = "year_championship", nullable = false)
    private int yearChampionship;


    @Column(name = "started_championship", nullable = false)
    private boolean startedChampionship;

    @Column(name = "finished_championship", nullable = false)
    private boolean finishedChampionship;

    // ========================= GETTERS E SETTERS =========================
    public Long getIdChampionship() {
        return idChampionship;
    }

    public void setIdChampionship(Long idChampionship) {
        this.idChampionship = idChampionship;
    }

    public String getNameChampionship() {
        return nameChampionship;
    }

    public void setNameChampionship(String nameChampionship) {
        this.nameChampionship = nameChampionship;
    }

    public int getYearChampionship() {
        return yearChampionship;
    }

    public void setYearChampionship(int yearChampionship) {
        this.yearChampionship = yearChampionship;
    }

    public boolean isStartedChampionship() {
        return startedChampionship;
    }

    public void setStartedChampionship(boolean startedChampionship) {
        this.startedChampionship = startedChampionship;
    }

    public boolean isFinishedChampionship() {
        return finishedChampionship;
    }

    public void setFinishedChampionship(boolean finishedChampionship) {
        this.finishedChampionship = finishedChampionship;
    }
}
