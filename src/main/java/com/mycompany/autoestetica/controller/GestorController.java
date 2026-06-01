package com.mycompany.autoestetica.controller;

import com.mycompany.autoestetica.model.Cliente;
import com.mycompany.autoestetica.model.Agendamento;
import com.mycompany.autoestetica.service.AgendamentoService;
import com.mycompany.autoestetica.service.ClienteService;
import com.mycompany.autoestetica.service.TextoService;
import com.mycompany.autoestetica.service.TipoServicoService;
import com.mycompany.autoestetica.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class GestorController {

    private final ClienteService clienteService;
    private final UsuarioService usuarioService;
    private final TipoServicoService tipoServicoService;
    private final AgendamentoService agendamentoService;

    public GestorController(ClienteService clienteService,
                            UsuarioService usuarioService,
                            TipoServicoService tipoServicoService,
                            AgendamentoService agendamentoService) {
        this.clienteService = clienteService;
        this.usuarioService = usuarioService;
        this.tipoServicoService = tipoServicoService;
        this.agendamentoService = agendamentoService;
    }

    @GetMapping("/gestor")
    public String painelGestor(Model model, HttpSession session) {
        if (!gestor(session)) {
            return "redirect:/login";
        }
        String hoje = LocalDate.now().toString();
        model.addAttribute("agendamentos", agendamentoService.listarPorDia(hoje));
        model.addAttribute("dataSelecionada", hoje);
        return "gestor";
    }

    @GetMapping("/gestor/clientes")
    public String clientes(Model model, HttpSession session) {
        if (!gestor(session)) {
            return "redirect:/login";
        }
        model.addAttribute("clientes", clientesMascarados());
        return "clientes";
    }

    @GetMapping("/gestor/clientes/{id}/editar")
    public String editarCliente(@PathVariable String id, Model model, HttpSession session) {
        if (!gestor(session)) {
            return "redirect:/login";
        }
        Cliente cliente = clienteService.buscarPorId(id).orElse(null);
        model.addAttribute("cliente", cliente);
        model.addAttribute("placasTexto", cliente == null ? "" : String.join(", ", cliente.getPlacas()));
        return "editar-cliente";
    }

    @PostMapping("/gestor/clientes/{id}/salvar")
    public String salvarCliente(@PathVariable String id,
                                @RequestParam String nome,
                                @RequestParam String cpf,
                                @RequestParam String telefone,
                                @RequestParam String email,
                                @RequestParam String placas,
                                Model model,
                                HttpSession session) {
        if (!gestor(session)) {
            return "redirect:/login";
        }
        try {
            Cliente cliente = clienteService.atualizar(id, nome, cpf, telefone, email, placas);
            usuarioService.atualizarLoginCliente(id, cliente.getEmail());
            return "redirect:/gestor/clientes";
        } catch (RuntimeException ex) {
            Cliente cliente = clienteService.buscarPorId(id).orElse(null);
            model.addAttribute("erro", "Não foi possível salvar. Confira CPF, e-mail e campos obrigatórios.");
            model.addAttribute("cliente", cliente);
            model.addAttribute("placasTexto", cliente == null ? "" : String.join(", ", cliente.getPlacas()));
            return "editar-cliente";
        }
    }

    @GetMapping("/gestor/clientes/{id}/excluir")
    public String excluirCliente(@PathVariable String id, HttpSession session) {
        if (!gestor(session)) {
            return "redirect:/login";
        }
        agendamentoService.excluirPorCliente(id);
        usuarioService.excluirPorCliente(id);
        clienteService.excluir(id);
        return "redirect:/gestor/clientes";
    }

    @GetMapping("/gestor/servicos")
    public String servicos(Model model, HttpSession session) {
        if (!gestor(session)) {
            return "redirect:/login";
        }
        model.addAttribute("servicos", tipoServicoService.listar());
        return "servicos";
    }

    @PostMapping("/gestor/servicos/salvar")
    public String salvarServico(@RequestParam String nome,
                                @RequestParam String descricao,
                                @RequestParam String preco,
                                Model model,
                                HttpSession session) {
        if (!gestor(session)) {
            return "redirect:/login";
        }
        try {
            tipoServicoService.cadastrar(nome, descricao, preco);
            return "redirect:/gestor/servicos";
        } catch (RuntimeException ex) {
            model.addAttribute("erro", "Informe nome, descrição e preço válido.");
            model.addAttribute("servicos", tipoServicoService.listar());
            return "servicos";
        }
    }

    @PostMapping("/gestor/servicos/{id}/excluir")
    public String excluirServico(@PathVariable String id,
                                 RedirectAttributes redirectAttributes,
                                 HttpSession session) {
        if (!gestor(session)) {
            return "redirect:/login";
        }
        try {
            tipoServicoService.excluir(id);
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        }
        return "redirect:/gestor/servicos";
    }

    @GetMapping("/gestor/agenda")
    public String agendaGestor(@RequestParam(defaultValue = "") String data,
                               @RequestParam(defaultValue = "dia") String modo,
                               Model model,
                               HttpSession session) {
        if (!gestor(session)) {
            return "redirect:/login";
        }
        String dataBase = data.isBlank() ? LocalDate.now().toString() : data;
        model.addAttribute("dataSelecionada", dataBase);
        model.addAttribute("modo", modo);
        model.addAttribute("agendamentos", "semana".equals(modo)
                ? agendamentoService.listarPorSemana(dataBase)
                : agendamentoService.listarPorDia(dataBase));
        return "agenda-gestor";
    }

    @GetMapping("/gestor/agendamentos/{id}/editar")
    public String editarAgendamentoGestor(@PathVariable String id, Model model, HttpSession session) {
        if (!gestor(session)) {
            return "redirect:/login";
        }
        Agendamento agendamento = agendamentoService.buscarPorId(id).orElse(null);
        model.addAttribute("agendamento", agendamento);
        model.addAttribute("servicos", tipoServicoService.listar());
        model.addAttribute("voltar", "/gestor/agenda");
        model.addAttribute("acaoSalvar", "/gestor/agendamentos/" + id + "/salvar");
        return "editar-agendamento";
    }

    @PostMapping("/gestor/agendamentos/{id}/salvar")
    public String salvarAgendamentoGestor(@PathVariable String id,
                                          @RequestParam String tipoServicoId,
                                          @RequestParam String data,
                                          @RequestParam String horario,
                                          @RequestParam String observacoes,
                                          Model model,
                                          HttpSession session) {
        if (!gestor(session)) {
            return "redirect:/login";
        }
        try {
            agendamentoService.atualizar(id, tipoServicoId, data, horario, observacoes);
            return "redirect:/gestor/agenda";
        } catch (RuntimeException ex) {
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("agendamento", agendamentoService.buscarPorId(id).orElse(null));
            model.addAttribute("servicos", tipoServicoService.listar());
            model.addAttribute("voltar", "/gestor/agenda");
            model.addAttribute("acaoSalvar", "/gestor/agendamentos/" + id + "/salvar");
            return "editar-agendamento";
        }
    }

    @GetMapping("/gestor/agendamentos/{id}/cancelar")
    public String cancelarAgendamentoGestor(@PathVariable String id, HttpSession session) {
        if (!gestor(session)) {
            return "redirect:/login";
        }
        agendamentoService.cancelar(id);
        return "redirect:/gestor/agenda";
    }

    private boolean gestor(HttpSession session) {
        return "GESTOR".equals(session.getAttribute("perfilUsuario"));
    }

    private List<Map<String, String>> clientesMascarados() {
        return clienteService.listar().stream().map(cliente -> {
            Map<String, String> item = new HashMap<>();
            item.put("id", cliente.getId());
            item.put("nome", cliente.getNome());
            item.put("cpf", TextoService.mascararCpf(cliente.getCpf()));
            item.put("telefone", TextoService.mascararTelefone(cliente.getTelefone()));
            item.put("email", TextoService.mascararEmail(cliente.getEmail()));
            item.put("placas", String.join(", ", cliente.getPlacas()));
            return item;
        }).toList();
    }
}
