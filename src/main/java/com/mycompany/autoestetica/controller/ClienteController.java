package com.mycompany.autoestetica.controller;

import com.mycompany.autoestetica.model.Agendamento;
import com.mycompany.autoestetica.service.AgendamentoService;
import com.mycompany.autoestetica.service.TipoServicoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class ClienteController {

    private final TipoServicoService tipoServicoService;
    private final AgendamentoService agendamentoService;

    public ClienteController(TipoServicoService tipoServicoService, AgendamentoService agendamentoService) {
        this.tipoServicoService = tipoServicoService;
        this.agendamentoService = agendamentoService;
    }

    @GetMapping("/cliente")
    public String areaCliente(Model model, HttpSession session) {
        if (!logado(session)) {
            return "redirect:/login";
        }
        String clienteId = (String) session.getAttribute("clienteId");
        model.addAttribute("servicos", tipoServicoService.listar());
        model.addAttribute("agendamentos", agendamentoService.listarPorCliente(clienteId));
        model.addAttribute("dataHoje", LocalDate.now().toString());
        return "cliente";
    }

    @PostMapping("/cliente/agendar")
    public String agendar(@RequestParam String tipoServicoId,
                          @RequestParam String data,
                          @RequestParam String horario,
                          @RequestParam String observacoes,
                          Model model,
                          HttpSession session) {
        if (!logado(session)) {
            return "redirect:/login";
        }
        try {
            String clienteId = (String) session.getAttribute("clienteId");
            agendamentoService.agendar(clienteId, tipoServicoId, data, horario, observacoes);
            return "redirect:/cliente";
        } catch (RuntimeException ex) {
            String clienteId = (String) session.getAttribute("clienteId");
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("servicos", tipoServicoService.listar());
            model.addAttribute("agendamentos", agendamentoService.listarPorCliente(clienteId));
            model.addAttribute("dataHoje", LocalDate.now().toString());
            return "cliente";
        }
    }

    @GetMapping("/cliente/agendamentos/{id}/editar")
    public String editarAgendamento(@PathVariable String id, Model model, HttpSession session) {
        if (!logado(session)) {
            return "redirect:/login";
        }
        Agendamento agendamento = agendamentoService.buscarPorId(id).orElse(null);
        if (agendamento == null || !agendamento.getClienteId().equals(session.getAttribute("clienteId"))) {
            return "redirect:/cliente";
        }
        model.addAttribute("agendamento", agendamento);
        model.addAttribute("servicos", tipoServicoService.listar());
        model.addAttribute("voltar", "/cliente");
        model.addAttribute("acaoSalvar", "/cliente/agendamentos/" + id + "/salvar");
        return "editar-agendamento";
    }

    @PostMapping("/cliente/agendamentos/{id}/salvar")
    public String salvarAgendamento(@PathVariable String id,
                                    @RequestParam String tipoServicoId,
                                    @RequestParam String data,
                                    @RequestParam String horario,
                                    @RequestParam String observacoes,
                                    Model model,
                                    HttpSession session) {
        if (!logado(session)) {
            return "redirect:/login";
        }
        try {
            Agendamento agendamento = agendamentoService.buscarPorId(id).orElse(null);
            if (agendamento == null || !agendamento.getClienteId().equals(session.getAttribute("clienteId"))) {
                return "redirect:/cliente";
            }
            agendamentoService.atualizar(id, tipoServicoId, data, horario, observacoes);
            return "redirect:/cliente";
        } catch (RuntimeException ex) {
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("agendamento", agendamentoService.buscarPorId(id).orElse(null));
            model.addAttribute("servicos", tipoServicoService.listar());
            model.addAttribute("voltar", "/cliente");
            model.addAttribute("acaoSalvar", "/cliente/agendamentos/" + id + "/salvar");
            return "editar-agendamento";
        }
    }

    @GetMapping("/cliente/agendamentos/{id}/cancelar")
    public String cancelarAgendamento(@PathVariable String id, HttpSession session) {
        if (!logado(session)) {
            return "redirect:/login";
        }
        Agendamento agendamento = agendamentoService.buscarPorId(id).orElse(null);
        if (agendamento == null || !agendamento.getClienteId().equals(session.getAttribute("clienteId"))) {
            return "redirect:/cliente";
        }
        agendamentoService.cancelar(id);
        return "redirect:/cliente";
    }

    private boolean logado(HttpSession session) {
        return session.getAttribute("usuarioLogado") != null;
    }
}
