package com.mycompany.autoestetica.service;

import com.mycompany.autoestetica.model.Agendamento;
import com.mycompany.autoestetica.model.Cliente;
import com.mycompany.autoestetica.model.StatusAgendamento;
import com.mycompany.autoestetica.model.TipoServico;
import com.mycompany.autoestetica.repository.AgendamentoRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.PartialIndexFilter;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final ClienteService clienteService;
    private final TipoServicoService tipoServicoService;
    private final MongoTemplate mongoTemplate;

    public AgendamentoService(AgendamentoRepository agendamentoRepository,
                              ClienteService clienteService,
                              TipoServicoService tipoServicoService,
                              MongoTemplate mongoTemplate) {
        this.agendamentoRepository = agendamentoRepository;
        this.clienteService = clienteService;
        this.tipoServicoService = tipoServicoService;
        this.mongoTemplate = mongoTemplate;
    }

    @PostConstruct
    public void criarIndiceAgenda() {
        Index indice = new Index()
                .on("data", Sort.Direction.ASC)
                .on("horario", Sort.Direction.ASC)
                .unique()
                .partial(PartialIndexFilter.of(Criteria.where("status").is(StatusAgendamento.AGENDADO.name())));
        mongoTemplate.indexOps(Agendamento.class).ensureIndex(indice);
    }

    public synchronized Agendamento agendar(String clienteId, String tipoServicoId, String data, String horario, String observacoes) {
        Cliente cliente = clienteService.buscarPorId(clienteId).orElseThrow();
        TipoServico tipoServico = tipoServicoService.buscarPorId(tipoServicoId).orElseThrow();

        Agendamento agendamento = new Agendamento();
        agendamento.setClienteId(cliente.getId());
        agendamento.setNomeCliente(cliente.getNome());
        agendamento.setTipoServicoId(tipoServico.getId());
        agendamento.setNomeServico(tipoServico.getNome());
        agendamento.setData(LocalDate.parse(data));
        agendamento.setHorario(LocalTime.parse(horario));
        agendamento.setStatus(StatusAgendamento.AGENDADO);
        agendamento.setObservacoes(TextoService.limpar(observacoes));

        validarDisponibilidade(agendamento, null);
        return salvarComTratamentoDeConflito(agendamento);
    }

    public synchronized Agendamento atualizar(String id, String tipoServicoId, String data, String horario, String observacoes) {
        Agendamento agendamento = buscarPorId(id).orElseThrow();
        if (agendamento.getStatus() == StatusAgendamento.CANCELADO) {
            throw new IllegalStateException("Agendamentos cancelados não podem ser editados.");
        }
        TipoServico tipoServico = tipoServicoService.buscarPorId(tipoServicoId).orElseThrow();
        agendamento.setTipoServicoId(tipoServico.getId());
        agendamento.setNomeServico(tipoServico.getNome());
        agendamento.setData(LocalDate.parse(data));
        agendamento.setHorario(LocalTime.parse(horario));
        agendamento.setObservacoes(TextoService.limpar(observacoes));

        validarDisponibilidade(agendamento, id);
        return salvarComTratamentoDeConflito(agendamento);
    }

    public void cancelar(String id) {
        buscarPorId(id).ifPresent(agendamento -> {
            agendamento.setStatus(StatusAgendamento.CANCELADO);
            agendamentoRepository.save(agendamento);
        });
    }

    public List<Agendamento> listarPorCliente(String clienteId) {
        return agendamentoRepository.findByClienteIdOrderByDataAscHorarioAsc(clienteId);
    }

    public List<Agendamento> listarPorDia(String data) {
        return agendamentoRepository.findByDataOrderByHorarioAsc(LocalDate.parse(data));
    }

    public List<Agendamento> listarPorSemana(String dataInicial) {
        LocalDate inicio = LocalDate.parse(dataInicial);
        return agendamentoRepository.findByDataBetweenOrderByDataAscHorarioAsc(inicio, inicio.plusDays(6));
    }

    public Optional<Agendamento> buscarPorId(String id) {
        return agendamentoRepository.findById(id);
    }

    public void excluirPorCliente(String clienteId) {
        agendamentoRepository.deleteByClienteId(clienteId);
    }

    private void validarDisponibilidade(Agendamento agendamento, String idIgnorado) {
        LocalTime horario = agendamento.getHorario();
        if (horario.getSecond() != 0 || horario.getNano() != 0 || horario.getMinute() % 10 != 0) {
            throw new IllegalArgumentException("Escolha um horário de 10 em 10 minutos.");
        }
        if (LocalDateTime.of(agendamento.getData(), horario).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Não é possível agendar um horário que já passou.");
        }

        for (Agendamento existente : agendamentoRepository.findByDataAndStatus(
                agendamento.getData(), StatusAgendamento.AGENDADO)) {
            if (existente.getId().equals(idIgnorado)) {
                continue;
            }
            long diferencaEmMinutos = Math.abs(Duration.between(existente.getHorario(), horario).toMinutes());
            if (diferencaEmMinutos < 20) {
                throw new IllegalStateException("Esse horário está muito próximo de outro agendamento. Escolha um intervalo mínimo de 20 minutos.");
            }
        }
    }

    private Agendamento salvarComTratamentoDeConflito(Agendamento agendamento) {
        try {
            return agendamentoRepository.save(agendamento);
        } catch (org.springframework.dao.DuplicateKeyException ex) {
            throw new IllegalStateException("Esse dia e horário acabou de ser reservado por outro cliente.");
        }
    }
}
