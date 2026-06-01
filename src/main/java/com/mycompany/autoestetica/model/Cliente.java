package com.mycompany.autoestetica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "clientes")
public class Cliente {

    @Id
    private String id;

    private String nome;

    @Indexed(unique = true)
    private String cpf;

    private String telefone;

    @Indexed(unique = true)
    private String email;

    private List<String> placas = new ArrayList<>();
    private boolean aceiteLgpd;
    private LocalDateTime dataAceiteLgpd;

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<String> getPlacas() {
        return placas;
    }

    public void setPlacas(List<String> placas) {
        this.placas = placas;
    }

    public boolean isAceiteLgpd() {
        return aceiteLgpd;
    }

    public void setAceiteLgpd(boolean aceiteLgpd) {
        this.aceiteLgpd = aceiteLgpd;
    }

    public LocalDateTime getDataAceiteLgpd() {
        return dataAceiteLgpd;
    }

    public void setDataAceiteLgpd(LocalDateTime dataAceiteLgpd) {
        this.dataAceiteLgpd = dataAceiteLgpd;
    }
}
