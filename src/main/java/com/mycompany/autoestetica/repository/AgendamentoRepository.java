package com.mycompany.autoestetica.repository;

import com.mycompany.autoestetica.model.Agendamento;
import com.mycompany.autoestetica.model.StatusAgendamento;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AgendamentoRepository extends MongoRepository<Agendamento, String> {
    Optional<Agendamento> findByDataAndHorarioAndStatus(LocalDate data, LocalTime horario, StatusAgendamento status);
    List<Agendamento> findByDataAndStatus(LocalDate data, StatusAgendamento status);
    List<Agendamento> findByClienteIdOrderByDataAscHorarioAsc(String clienteId);
    List<Agendamento> findByDataOrderByHorarioAsc(LocalDate data);
    List<Agendamento> findByDataBetweenOrderByDataAscHorarioAsc(LocalDate inicio, LocalDate fim);
    boolean existsByTipoServicoIdAndStatus(String tipoServicoId, StatusAgendamento status);
    void deleteByClienteId(String clienteId);
}
