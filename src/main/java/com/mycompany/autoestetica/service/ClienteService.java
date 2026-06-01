package com.mycompany.autoestetica.service;

import com.mycompany.autoestetica.model.Cliente;
import com.mycompany.autoestetica.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public Cliente cadastrar(String nome, String cpf, String telefone, String email, String placas, boolean aceiteLgpd) {
        if (!aceiteLgpd) {
            throw new IllegalArgumentException("É necessário aceitar os termos LGPD.");
        }
        validarCpf(cpf);
        Cliente cliente = new Cliente();
        cliente.setNome(TextoService.limpar(nome));
        cliente.setCpf(cpf);
        cliente.setTelefone(TextoService.limpar(telefone));
        cliente.setEmail(TextoService.limpar(email).toLowerCase());
        cliente.setPlacas(TextoService.placas(placas));
        cliente.setAceiteLgpd(true);
        cliente.setDataAceiteLgpd(LocalDateTime.now());
        validar(cliente);
        return clienteRepository.save(cliente);
    }

    public Cliente atualizar(String id, String nome, String cpf, String telefone, String email, String placas) {
        Cliente cliente = buscarPorId(id).orElseThrow();
        validarCpf(cpf);
        cliente.setNome(TextoService.limpar(nome));
        cliente.setCpf(cpf);
        cliente.setTelefone(TextoService.limpar(telefone));
        cliente.setEmail(TextoService.limpar(email).toLowerCase());
        cliente.setPlacas(TextoService.placas(placas));
        validar(cliente);
        return clienteRepository.save(cliente);
    }

    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    public Optional<Cliente> buscarPorId(String id) {
        return clienteRepository.findById(id);
    }

    public void excluir(String id) {
        clienteRepository.deleteById(id);
    }

    private void validar(Cliente cliente) {
        if (cliente.getNome().isBlank() || cliente.getCpf().length() != 11 || cliente.getTelefone().isBlank() || cliente.getEmail().isBlank()) {
            throw new IllegalArgumentException("Preencha os dados obrigatórios do cliente.");
        }
    }

    private void validarCpf(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}")) {
            throw new IllegalArgumentException("Informe o CPF com exatamente 11 números, sem pontos ou traços.");
        }
    }
}
