//IMPORTS
package com.example.service;

import com.example.dtos.TeamsRecordDto;
import com.example.models.Teams;
import com.example.repositories.TeamsRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

//ROTA: http://localhost:8080/teams

//LÓGICA
@Service
public class TeamsService {

    private final TeamsRepository teamsRepository;

    public TeamsService(TeamsRepository teamsRepository) {
        this.teamsRepository = teamsRepository;
    }

    // ============================= [POST - CRIAR] =============================
    public Teams salvar(TeamsRecordDto dto) {

        // [ALTERAÇÃO - GPT] Normalização simples do nome (remove espaços nas pontas)
        String normalizedName = dto.nameTeams().trim(); // GPT

        // [ALTERAÇÃO - GPT] Regra: "Não é permitido mais de um time com mesmo nome"
        if (teamsRepository.existsByNameTeams(normalizedName)) { // GPT
            throw new IllegalStateException("Já existe um time com o nome \"" + normalizedName + "\"."); // GPT
        }

        Teams entity = new Teams();
        entity.setNameTeams(normalizedName); // GPT
        return teamsRepository.save(entity);
    }

    // ============================= [GET - LISTAR TODOS] =============================
    public List<Teams> findAll() {
        return teamsRepository.findAll();
    }

    // ============================= [GET - BUSCAR POR ID] =============================
    public Teams findById(Long id) {
        // [ALTERAÇÃO - GPT] Mantém o padrão usado no Championship (orElseThrow)
        return teamsRepository.findById(id).orElseThrow(); // GPT
    }

    // ============================= [PUT - ATUALIZAR] =============================
    public Optional<Teams> atualizar(Long id, TeamsRecordDto dto) {
        return teamsRepository.findById(id).map(entity -> {

            // [ALTERAÇÃO - GPT] Normalização do novo nome
            String normalizedName = dto.nameTeams().trim(); // GPT

            // [ALTERAÇÃO - GPT] Checagem de duplicidade no UPDATE:
            // Se já existe um time com esse nome e NÃO é o próprio registro, bloqueia.
            boolean nomeEmUso = teamsRepository.existsByNameTeams(normalizedName); // GPT
            boolean mudouNome = !normalizedName.equals(entity.getNameTeams()); // GPT
            if (nomeEmUso && mudouNome) { // GPT
                throw new IllegalStateException("Já existe um time com o nome \"" + normalizedName + "\"."); // GPT
            }

            entity.setNameTeams(normalizedName); // GPT
            return teamsRepository.save(entity); // GPT
        });
    }

    // ============================= [DELETE - EXCLUIR] =============================
    public void deletar(Long id) {
        // [ALTERAÇÃO - GPT] Mantém simetria com Championship; regras de bloqueio por vínculos virão depois
        teamsRepository.deleteById(id); // GPT
    }
}
