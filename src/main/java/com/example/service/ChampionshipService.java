//IMPORTS
package com.example.service;
import com.example.dtos.ChampionshipRecordDto;
import com.example.models.Championship;
import com.example.repositories.ChampionshipRepository;
import org.springframework.stereotype.Service;

import java.time.Year; // GPT - import necessário para obter o ano atual
import java.util.List;
import java.util.Optional;

@Service
public class ChampionshipService {
    private final ChampionshipRepository championshipRepository;

    public ChampionshipService(ChampionshipRepository championshipRepository) {
        this.championshipRepository = championshipRepository;
    }

    // METODO POST
    public Championship salvar(ChampionshipRecordDto dto) {

        String normalizedName = dto.nameChampionship().trim();

        // [VALIDAÇÃO 1 - Unicidade nome + ano] // GPT
        if (championshipRepository.existsByNameChampionshipAndYearChampionship(normalizedName, dto.yearChampionship())) {
            throw new IllegalStateException("Já existe um championship com esse nome e ano."); // GPT
        }

        // [VALIDAÇÃO 2 - Ano >= ano atual] // GPT
        int anoAtual = Year.now().getValue();
        if (dto.yearChampionship() < anoAtual) {
            throw new IllegalStateException("O ano do campeonato deve ser igual ou superior ao ano atual: " + anoAtual); // GPT
        }

        // [VALIDAÇÃO 3 - Não pode finalizar sem estar iniciado] // GPT
        if (Boolean.TRUE.equals(dto.finishedChampionship()) && !Boolean.TRUE.equals(dto.startedChampionship())) {
            throw new IllegalStateException("Um campeonato não pode ser finalizado se não foi iniciado."); // GPT
        }

        // [VALIDAÇÃO 4 - Não pode nascer iniciado e finalizado juntos] // GPT
        if (Boolean.TRUE.equals(dto.startedChampionship()) && Boolean.TRUE.equals(dto.finishedChampionship())) {
            throw new IllegalStateException("Um campeonato não pode estar 'iniciado' e 'finalizado' ao mesmo tempo."); // GPT
        }

        Championship entity = new Championship();
        entity.setNameChampionship(normalizedName);
        entity.setYearChampionship(dto.yearChampionship());
        entity.setStartedChampionship(Boolean.TRUE.equals(dto.startedChampionship()));
        entity.setFinishedChampionship(Boolean.TRUE.equals(dto.finishedChampionship()));
        return championshipRepository.save(entity);
    }

    // METODO LISTAR TODOS
    public List<Championship> findAll() {
        return championshipRepository.findAll();
    }

    // METODO BUSCAR APENAS UM POR ID
    public Championship findById(Long id) {
        return championshipRepository.findById(id).orElseThrow();
    }

    // METODO PUT ATUALIZAR
    public Optional<Championship> atualizar(Long id, ChampionshipRecordDto dto) {
        return championshipRepository.findById(id).map(entity -> {
            String normalizedName = dto.nameChampionship().trim();

            // [VALIDAÇÃO 1 - Unicidade nome + ano ignorando o próprio ID] // GPT
            boolean duplicado = championshipRepository
                    .existsByNameChampionshipAndYearChampionshipAndIdChampionshipNot(
                            normalizedName, dto.yearChampionship(), id);
            if (duplicado) {
                throw new IllegalStateException("Já existe outro championship com esse nome e ano."); // GPT
            }

            // [VALIDAÇÃO 2 - Ano >= ano atual] // GPT
            int anoAtual = Year.now().getValue();
            if (dto.yearChampionship() < anoAtual) {
                throw new IllegalStateException("O ano do campeonato deve ser igual ou superior ao ano atual: " + anoAtual); // GPT
            }

            // [VALIDAÇÃO 3 - Não finalizar sem estar iniciado] // GPT
            if (Boolean.TRUE.equals(dto.finishedChampionship()) && !Boolean.TRUE.equals(dto.startedChampionship())) {
                throw new IllegalStateException("Não é possível finalizar um campeonato que ainda não foi iniciado."); // GPT
            }

            // [VALIDAÇÃO 4 - Não permitir iniciar e finalizar juntos] // GPT
            if (Boolean.TRUE.equals(dto.startedChampionship()) && Boolean.TRUE.equals(dto.finishedChampionship())) {
                throw new IllegalStateException("Um campeonato não pode estar 'iniciado' e 'finalizado' ao mesmo tempo."); // GPT
            }

            entity.setNameChampionship(normalizedName);
            entity.setYearChampionship(dto.yearChampionship());
            entity.setStartedChampionship(
                    dto.startedChampionship() != null ? dto.startedChampionship() : entity.isStartedChampionship());
            entity.setFinishedChampionship(
                    dto.finishedChampionship() != null ? dto.finishedChampionship() : entity.isFinishedChampionship());

            return championshipRepository.save(entity);
        });
    }

    // METODO DELETAR
    public void deletar(Long id) {
        championshipRepository.deleteById(id);
    }
}
