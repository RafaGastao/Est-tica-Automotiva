package com.mycompany.autoestetica.repository;

import com.mycompany.autoestetica.model.Cliente;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ClienteRepository extends MongoRepository<Cliente, String> {
}
