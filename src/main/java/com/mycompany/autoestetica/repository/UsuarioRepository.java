package com.mycompany.autoestetica.repository;

import com.mycompany.autoestetica.model.Usuario;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UsuarioRepository extends MongoRepository<Usuario, String> {
    Optional<Usuario> findByLogin(String login);
    boolean existsByLogin(String login);
    Optional<Usuario> findByClienteId(String clienteId);
    void deleteByClienteId(String clienteId);
}
