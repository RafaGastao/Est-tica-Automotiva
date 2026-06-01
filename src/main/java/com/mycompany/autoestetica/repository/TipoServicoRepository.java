package com.mycompany.autoestetica.repository;

import com.mycompany.autoestetica.model.TipoServico;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TipoServicoRepository extends MongoRepository<TipoServico, String> {
}
