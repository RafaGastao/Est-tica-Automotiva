package com.mycompany.autoestetica.service;

import java.util.Arrays;
import java.util.List;

public final class TextoService {

    private TextoService() {
    }

    public static String limpar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public static String somenteNumeros(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    public static List<String> placas(String valor) {
        return Arrays.stream(limpar(valor).split("[,;\\n]"))
                .map(String::trim)
                .filter(item -> !item.isBlank())
                .map(String::toUpperCase)
                .toList();
    }

    public static String mascararCpf(String cpf) {
        String digitos = somenteNumeros(cpf);
        if (digitos.length() != 11) {
            return "***";
        }
        return "***." + digitos.substring(3, 6) + "." + digitos.substring(6, 9) + "-**";
    }

    public static String mascararTelefone(String telefone) {
        String digitos = somenteNumeros(telefone);
        if (digitos.length() < 4) {
            return "***";
        }
        return "****-" + digitos.substring(digitos.length() - 4);
    }

    public static String mascararEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }
        String[] partes = email.split("@", 2);
        String prefixo = partes[0].length() <= 2 ? partes[0].substring(0, 1) : partes[0].substring(0, 2);
        return prefixo + "***@" + partes[1];
    }
}
