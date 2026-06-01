package com.mycompany.autoestetica.service;

import com.mycompany.autoestetica.model.Cliente;
import com.mycompany.autoestetica.model.PerfilUsuario;
import com.mycompany.autoestetica.model.Usuario;
import com.mycompany.autoestetica.repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario cadastrarCliente(Cliente cliente, String senha) {
        if (senha == null || senha.length() < 8) {
            throw new IllegalArgumentException("A senha deve ter no mínimo 8 caracteres.");
        }
        Usuario usuario = new Usuario(cliente.getNome(), cliente.getEmail().toLowerCase(), encoder.encode(senha), PerfilUsuario.CLIENTE, cliente.getId());
        return usuarioRepository.save(usuario);
    }

    public void cadastrarGestorPadraoSeNecessario() {
        usuarioRepository.findByLogin("admin").ifPresentOrElse(usuario -> {
            if (usuario.getSenha() == null || !usuario.getSenha().startsWith("$2")) {
                usuario.setSenha(encoder.encode("123"));
                usuario.setPerfil(PerfilUsuario.GESTOR);
                usuarioRepository.save(usuario);
            }
        }, () -> {
            Usuario gestor = new Usuario("Gestor", "admin", encoder.encode("123"), PerfilUsuario.GESTOR, null);
            usuarioRepository.save(gestor);
        });
    }

    public Optional<Usuario> fazerLogin(String login, String senha) {
        return usuarioRepository.findByLogin(login.toLowerCase())
                .filter(usuario -> encoder.matches(senha, usuario.getSenha()));
    }

    public void atualizarLoginCliente(String clienteId, String email) {
        usuarioRepository.findByClienteId(clienteId).ifPresent(usuario -> {
            usuario.setLogin(email.toLowerCase());
            usuarioRepository.save(usuario);
        });
    }

    public void excluirPorCliente(String clienteId) {
        usuarioRepository.deleteByClienteId(clienteId);
    }
}
