package br.com.vinibarber.model;

public record Cliente(String id, String nome, String telefone, String email) {
    public Cliente {
        nome = required(nome, "Nome");
        telefone = required(telefone, "Telefone");
        email = email == null ? "" : email.trim();
        if (!email.isEmpty() && !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw new IllegalArgumentException("E-mail inválido.");
    }
    public Cliente(String nome, String telefone, String email) { this(java.util.UUID.randomUUID().toString(), nome, telefone, email); }
    private static String required(String value, String label) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(label + " é obrigatório.");
        return value.trim();
    }
}
