package com.example.service;

import com.example.dtos.MatchesRecordDto;
import com.example.models.Matches;
import com.example.repositories.MatchesRepository; // [ALTERAÇÃO - GPT]
import com.example.repositories.TeamsRepository;   // [ALTERAÇÃO - GPT]
import org.springframework.stereotype.Service;

import java.time.LocalDate; // [ALTERAÇÃO - GPT]
import java.util.List;
import java.util.Optional;

@Service
public class MatchesService {

    private final MatchesRepository matchesRepository; // [ALTERAÇÃO - GPT]
    private final TeamsRepository teamsRepository;     // [ALTERAÇÃO - GPT]

    // [ALTERAÇÃO - GPT] Construtor correto com injeção dos repositórios necessários
    public MatchesService(MatchesRepository matchesRepository,
                          TeamsRepository teamsRepository) {
        this.matchesRepository = matchesRepository;
        this.teamsRepository = teamsRepository;
    }

    // ============================= [POST - CRIAR] =============================
    public Matches salvar(MatchesRecordDto dto) {

        // ---------- Normalizações de entrada ----------
        // [ALTERAÇÃO - GPT] Trim e case-insensitive centralizado
        final String home = normalize(dto.homeTeam());           // [ALTERAÇÃO - GPT]
        final String visit = normalize(dto.visitingTeam());      // [ALTERAÇÃO - GPT]
        final String champ = normalizeToNull(dto.championship()); // [ALTERAÇÃO - GPT]
        final LocalDate date = dto.matchDate();                  // [ALTERAÇÃO - GPT]

        // ---------- Validações estruturais de domínio (Service) ----------
        // [ALTERAÇÃO - GPT] Times devem existir (evita partidas com nomes inexistentes/typos)
        if (!teamsRepository.existsByNameTeams(home)) {
            throw new IllegalStateException("Time mandante não encontrado: " + home);
        }
        if (!teamsRepository.existsByNameTeams(visit)) {
            throw new IllegalStateException("Time visitante não encontrado: " + visit);
        }

        // [ALTERAÇÃO - GPT] Time não pode jogar contra si mesmo
        if (home.equalsIgnoreCase(visit)) {
            throw new IllegalStateException("Um time não pode jogar contra ele mesmo.");
        }

        // [ALTERAÇÃO - GPT] Data mínima: +3 dias a partir de hoje
        LocalDate minDate = LocalDate.now().plusDays(3);
        if (date.isBefore(minDate)) {
            throw new IllegalStateException("A partida deve ser marcada para, no mínimo, " + minDate + " ou depois.");
        }

        // [ALTERAÇÃO - GPT] Impedir jogos no mesmo dia e em dias consecutivos para cada time
        // Janela: [date - 1, date + 1]
        LocalDate startWindow = date.minusDays(1);
        LocalDate endWindow = date.plusDays(1);
        boolean homeBusy = !matchesRepository.findTeamMatchesInRange(home, startWindow, endWindow).isEmpty();
        boolean visitBusy = !matchesRepository.findTeamMatchesInRange(visit, startWindow, endWindow).isEmpty();
        if (homeBusy || visitBusy) {
            throw new IllegalStateException("Um dos times possui jogo no mesmo dia ou em dia consecutivo à data informada.");
        }

        // [ALTERAÇÃO - GPT] Evitar duplicidade exata (mesmo par, mesma data e mesmo contexto de campeonato/amistoso)
        if (matchesRepository.existsExactMatch(champ, home, visit, date)) {
            throw new IllegalStateException("Já existe partida cadastrada entre " + home + " vs " + visit + " na data " + date +
                    (champ == null ? " (amistoso)." : " no campeonato: " + champ + "."));
        }

        // ---------- Regras específicas de campeonato ----------
        if (champ != null) {
            // [ALTERAÇÃO - GPT] IMPORTANTE: aqui deveria validar se o campeonato está INICIADO e não FINALIZADO.
            //                    Como o Model de Championship não foi conectado, deixamos a integração para depois:
            // TODO [ALTERAÇÃO - GPT]: Integrar com ChampionshipService/Repository para checar status (started/finished).

            // [ALTERAÇÃO - GPT] Regra de ida/volta no campeonato:
            // Máximo 2 jogos entre o par A-B no MESMO campeonato;
            // Se já houve 1, o segundo deve inverter mandos.
            List<Matches> h2h = matchesRepository.findHeadToHead(home, visit, champ);
            if (h2h.size() >= 2) {
                throw new IllegalStateException("No campeonato \"" + champ + "\" já existem os dois jogos (ida e volta) entre " + home + " e " + visit + ".");
            }
            if (h2h.size() == 1) {
                Matches first = h2h.get(0);
                boolean sameHomeAgain = first.getHomeTeam().equalsIgnoreCase(home);
                if (sameHomeAgain) {
                    throw new IllegalStateException("No segundo jogo entre " + home + " e " + visit +
                            " no campeonato \"" + champ + "\", o mando deve ser invertido (ida/volta).");
                }
            }
        }

        // ---------- Construção da entidade ----------
        Matches entity = new Matches();
        entity.setHomeTeam(home);
        entity.setVisitingTeam(visit);
        entity.setChampionship(champ);
        entity.setMatchDate(date);

        // [ALTERAÇÃO - GPT] Gols: para jogos futuros, forçar 0; para permitir cadastro retroativo, respeitar DTO >= 0
        int homeGoals = Math.max(0, dto.homeTeamGoals()); // [ALTERAÇÃO - GPT]
        int visitGoals = Math.max(0, dto.visitingTeamGoals()); // [ALTERAÇÃO - GPT]
        if (date.isAfter(LocalDate.now())) {
            homeGoals = 0;
            visitGoals = 0;
        }
        entity.setHomeTeamGoals(homeGoals);
        entity.setVisitingTeamGoals(visitGoals);

        // [ALTERAÇÃO - GPT] Estados controlados pelo domínio: novo jogo nasce não iniciado e não finalizado
        entity.setStartedMatch(false);
        entity.setFinishedMatch(false);

        return matchesRepository.save(entity);
    }

    // ============================= [GET - LISTAR TODOS] =============================
    public List<Matches> findAll() {
        return matchesRepository.findAll();
    }

    // ============================= [GET - BUSCAR POR ID] =============================
    public Matches findById(Long id) {
        return matchesRepository.findById(id).orElseThrow();
    }

    // ============================= [PUT - ATUALIZAR] =============================
    public Optional<Matches> atualizar(Long id, MatchesRecordDto dto) {
        return matchesRepository.findById(id).map(existing -> {

            final String newHome = normalize(dto.homeTeam());                // [ALTERAÇÃO - GPT]
            final String newVisit = normalize(dto.visitingTeam());          // [ALTERAÇÃO - GPT]
            final String newChamp = normalizeToNull(dto.championship());    // [ALTERAÇÃO - GPT]
            final LocalDate newDate = dto.matchDate();                      // [ALTERAÇÃO - GPT]

            // [ALTERAÇÃO - GPT] Reaplicar validações principais (mesmas do POST),
            //                   mas ignorando o próprio registro quando necessário.

            if (!teamsRepository.existsByNameTeams(newHome)) {
                throw new IllegalStateException("Time mandante não encontrado: " + newHome);
            }
            if (!teamsRepository.existsByNameTeams(newVisit)) {
                throw new IllegalStateException("Time visitante não encontrado: " + newVisit);
            }
            if (newHome.equalsIgnoreCase(newVisit)) {
                throw new IllegalStateException("Um time não pode jogar contra ele mesmo.");
            }

            LocalDate minDate = LocalDate.now().plusDays(3);
            if (newDate.isBefore(minDate)) {
                throw new IllegalStateException("A partida deve ser marcada para, no mínimo, " + minDate + " ou depois.");
            }

            // [ALTERAÇÃO - GPT] Proibir jogos no mesmo dia/consecutivo (desconsiderando o próprio jogo)
            LocalDate startWindow = newDate.minusDays(1);
            LocalDate endWindow = newDate.plusDays(1);
            boolean homeBusy = matchesRepository.findTeamMatchesInRange(newHome, startWindow, endWindow)
                    .stream().anyMatch(m -> m.getIdMatches() != existing.getIdMatches());
            boolean visitBusy = matchesRepository.findTeamMatchesInRange(newVisit, startWindow, endWindow)
                    .stream().anyMatch(m -> m.getIdMatches() != existing.getIdMatches());
            if (homeBusy || visitBusy) {
                throw new IllegalStateException("Um dos times possui jogo no mesmo dia ou em dia consecutivo à data informada.");
            }

            // [ALTERAÇÃO - GPT] Evitar duplicidade exata (ignorando o próprio registro)
            boolean duplicate = matchesRepository.existsExactMatch(newChamp, newHome, newVisit, newDate)
                    && !(equalsNullable(existing.getChampionship(), newChamp)
                    && existing.getHomeTeam().equalsIgnoreCase(newHome)
                    && existing.getVisitingTeam().equalsIgnoreCase(newVisit)
                    && existing.getMatchDate().equals(newDate));
            if (duplicate) {
                throw new IllegalStateException("Já existe partida cadastrada entre " + newHome + " vs " + newVisit + " na data " + newDate +
                        (newChamp == null ? " (amistoso)." : " no campeonato: " + newChamp + "."));
            }

            // [ALTERAÇÃO - GPT] Regras de ida/volta (somente quando houver campeonato)
            if (newChamp != null) {
                List<Matches> h2h = matchesRepository.findHeadToHead(newHome, newVisit, newChamp);
                // Ignorar o próprio registro no cálculo
                h2h.removeIf(m -> m.getIdMatches() == existing.getIdMatches());
                if (h2h.size() >= 2) {
                    throw new IllegalStateException("No campeonato \"" + newChamp + "\" já existem os dois jogos (ida e volta) entre " + newHome + " e " + newVisit + ".");
                }
                if (h2h.size() == 1) {
                    Matches first = h2h.get(0);
                    boolean sameHomeAgain = first.getHomeTeam().equalsIgnoreCase(newHome);
                    if (sameHomeAgain) {
                        throw new IllegalStateException("No segundo jogo entre " + newHome + " e " + newVisit +
                                " no campeonato \"" + newChamp + "\", o mando deve ser invertido (ida/volta).");
                    }
                }
            }

            // ---------- Aplicar mudanças ----------
            existing.setHomeTeam(newHome);
            existing.setVisitingTeam(newVisit);
            existing.setChampionship(newChamp);
            existing.setMatchDate(newDate);

            // [ALTERAÇÃO - GPT] Atualização de gols: manter regra de jogos futuros = 0
            int homeGoals = Math.max(0, dto.homeTeamGoals());
            int visitGoals = Math.max(0, dto.visitingTeamGoals());
            if (newDate.isAfter(LocalDate.now())) {
                homeGoals = 0;
                visitGoals = 0;
            }
            existing.setHomeTeamGoals(homeGoals);
            existing.setVisitingTeamGoals(visitGoals);

            // [ALTERAÇÃO - GPT] Estados (started/finished) não são controlados via DTO; manter o que está
            return matchesRepository.save(existing);
        });
    }

    // ============================= [DELETE - EXCLUIR] =============================
    public void deletar(Long id) {
        // [ALTERAÇÃO - GPT] Futuro: validar vínculos antes de deletar (classificação, etc.)
        matchesRepository.deleteById(id);
    }

    // ============================= [HELPERS PRIVADOS] =============================
    // [ALTERAÇÃO - GPT] Normaliza usando trim; mantém o case original para exibir mensagens com o nome como foi enviado
    private String normalize(String s) {
        if (s == null) return null;
        return s.trim();
    }

    // [ALTERAÇÃO - GPT] Converte string vazia para null (permite interpretar amistosos quando championship faltar)
    private String normalizeToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    // [ALTERAÇÃO - GPT] Comparação segura com null para championship
    private boolean equalsNullable(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equalsIgnoreCase(b);
    }
}
