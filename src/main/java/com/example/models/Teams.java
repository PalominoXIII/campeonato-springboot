package com.example.models;

import jakarta.persistence.*;

@Entity
@Table(
        name = "teams",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_team_name",
                columnNames = "name_teams"
        )
)
public class Teams {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTeams; //ID DO TIME

    @Column(name = "name_teams", nullable = false)
    private String nameTeams; //NOME DO TIME

    // GETTERS E SETTERS
    public String getNameTeams() {
        return nameTeams;
    }

    public void setNameTeams(String nameTeams) {
        this.nameTeams = nameTeams;
    }

    public Long getIdTeams() {
        return idTeams;
    }

    public void setIdTeams(Long idTeams) {
        this.idTeams = idTeams;
    }
}
