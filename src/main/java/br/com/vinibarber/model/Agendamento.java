package br.com.vinibarber.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record Agendamento(String id, String clienteId, String servico, String barbeiro, LocalDateTime dataHora, String status) {
    public Agendamento {
        if (clienteId == null || clienteId.isBlank()) throw new IllegalArgumentException("Selecione um cliente.");
        if (servico == null || servico.isBlank()) throw new IllegalArgumentException("Informe o serviço.");
        if (barbeiro == null || barbeiro.isBlank()) throw new IllegalArgumentException("Informe o barbeiro.");
        if (dataHora == null) throw new IllegalArgumentException("Informe a data e o horário.");
        servico = servico.trim(); barbeiro = barbeiro.trim(); status = status == null ? "Agendado" : status;
    }
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String id = UUID.randomUUID().toString(), clienteId, servico, barbeiro, status = "Agendado";
        private LocalDateTime dataHora;
        public Builder id(String v) { id=v; return this; }
        public Builder clienteId(String v) { clienteId=v; return this; }
        public Builder servico(String v) { servico=v; return this; }
        public Builder barbeiro(String v) { barbeiro=v; return this; }
        public Builder dataHora(LocalDateTime v) { dataHora=v; return this; }
        public Builder status(String v) { status=v; return this; }
        public Agendamento build() { return new Agendamento(id, clienteId, servico, barbeiro, dataHora, status); }
    }
}
