package com.mycompany.autoestetica.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class InicializacaoService implements CommandLineRunner {

    private final UsuarioService usuarioService;
    private final TipoServicoService tipoServicoService;

    public InicializacaoService(UsuarioService usuarioService, TipoServicoService tipoServicoService) {
        this.usuarioService = usuarioService;
        this.tipoServicoService = tipoServicoService;
    }

    @Override
    public void run(String... args) {
        usuarioService.cadastrarGestorPadraoSeNecessario();
        tipoServicoService.cadastrarPadroesSeNecessario();
    }
}
