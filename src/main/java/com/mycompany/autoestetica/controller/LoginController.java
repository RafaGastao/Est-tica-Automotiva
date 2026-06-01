package com.mycompany.autoestetica.controller;

import com.mycompany.autoestetica.model.Cliente;
import com.mycompany.autoestetica.model.PerfilUsuario;
import com.mycompany.autoestetica.model.Usuario;
import com.mycompany.autoestetica.service.ClienteService;
import com.mycompany.autoestetica.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class LoginController {

    private final UsuarioService usuarioService;
    private final ClienteService clienteService;

    public LoginController(UsuarioService usuarioService, ClienteService clienteService) {
        this.usuarioService = usuarioService;
        this.clienteService = clienteService;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String fazerLogin(@RequestParam String login,
                             @RequestParam String senha,
                             Model model,
                             HttpSession session) {
        Optional<Usuario> usuario = usuarioService.fazerLogin(login, senha);

        if (usuario.isEmpty()) {
            model.addAttribute("erro", "Login inválido");
            return "login";
        }

        Usuario usuarioLogado = usuario.get();
        session.setAttribute("usuarioLogado", usuarioLogado.getLogin());
        session.setAttribute("nomeUsuario", usuarioLogado.getNome());
        session.setAttribute("perfilUsuario", usuarioLogado.getPerfil().name());
        session.setAttribute("clienteId", usuarioLogado.getClienteId());

        if (usuarioLogado.getPerfil() == PerfilUsuario.GESTOR) {
            return "redirect:/gestor";
        }
        return "redirect:/cliente";
    }

    @GetMapping("/cadastro-cliente")
    public String cadastroCliente() {
        return "cadastro-cliente";
    }

    @PostMapping("/cadastro-cliente")
    public String salvarCliente(@RequestParam String nome,
                                @RequestParam String cpf,
                                @RequestParam String telefone,
                                @RequestParam String email,
                                @RequestParam String placas,
                                @RequestParam String senha,
                                @RequestParam(required = false) String aceiteLgpd,
                                Model model,
                                HttpSession session) {
        try {
            Cliente cliente = clienteService.cadastrar(nome, cpf, telefone, email, placas, "on".equals(aceiteLgpd));
            Usuario usuario = usuarioService.cadastrarCliente(cliente, senha);

            session.setAttribute("usuarioLogado", usuario.getLogin());
            session.setAttribute("nomeUsuario", usuario.getNome());
            session.setAttribute("perfilUsuario", usuario.getPerfil().name());
            session.setAttribute("clienteId", cliente.getId());
            return "redirect:/cliente";
        } catch (RuntimeException ex) {
            model.addAttribute("erro", "Não foi possível cadastrar. Confira CPF, e-mail, senha e aceite LGPD.");
            return "cadastro-cliente";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
