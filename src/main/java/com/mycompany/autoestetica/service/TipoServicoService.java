package com.mycompany.autoestetica.service;

import com.mycompany.autoestetica.model.TipoServico;
import com.mycompany.autoestetica.model.StatusAgendamento;
import com.mycompany.autoestetica.repository.AgendamentoRepository;
import com.mycompany.autoestetica.repository.TipoServicoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class TipoServicoService {

    private final TipoServicoRepository tipoServicoRepository;
    private final AgendamentoRepository agendamentoRepository;

    public TipoServicoService(TipoServicoRepository tipoServicoRepository,
                              AgendamentoRepository agendamentoRepository) {
        this.tipoServicoRepository = tipoServicoRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    public TipoServico cadastrar(String nome, String descricao, String preco) {
        TipoServico tipoServico = new TipoServico();
        tipoServico.setNome(TextoService.limpar(nome));
        tipoServico.setDescricao(TextoService.limpar(descricao));
        tipoServico.setPreco(new BigDecimal(TextoService.limpar(preco).replace(",", ".")));
        if (tipoServico.getNome().isBlank() || tipoServico.getDescricao().isBlank()) {
            throw new IllegalArgumentException("Informe nome e descrição do serviço.");
        }
        return tipoServicoRepository.save(tipoServico);
    }

    public List<TipoServico> listar() {
        return tipoServicoRepository.findAll();
    }

    public Optional<TipoServico> buscarPorId(String id) {
        return tipoServicoRepository.findById(id);
    }

    public void excluir(String id) {
        if (agendamentoRepository.existsByTipoServicoIdAndStatus(id, StatusAgendamento.AGENDADO)) {
            throw new IllegalStateException("Não é possível excluir um serviço com agendamentos ativos.");
        }
        tipoServicoRepository.deleteById(id);
    }

    public void cadastrarPadroesSeNecessario() {
        if (tipoServicoRepository.count() > 0) {
            return;
        }
        cadastrar("Lavagem simples", "Lavagem externa com enxágue, shampoo automotivo e secagem.", "40.00");
        cadastrar("Lavagem completa", "Lavagem externa e interna, aspiração e limpeza de painel.", "75.00");
        cadastrar("Lavagem com cera", "Lavagem externa com aplicação de cera protetora.", "95.00");
        cadastrar("Lavagem detalhada", "Limpeza detalhada interna e externa com acabamento completo.", "150.00");
    }
}
