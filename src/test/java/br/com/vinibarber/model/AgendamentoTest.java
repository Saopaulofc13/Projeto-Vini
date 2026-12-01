package br.com.vinibarber.model;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
class AgendamentoTest {
    @Test void builderCreatesACompleteAppointment() {
        var when=LocalDateTime.now().plusDays(1);
        var item=Agendamento.builder().clienteId("c1").servico("Corte").barbeiro("Vini").dataHora(when).build();
        assertEquals("c1",item.clienteId()); assertEquals("Corte",item.servico()); assertEquals("Agendado",item.status());
    }
    @Test void requiresCustomer() {
        assertThrows(IllegalArgumentException.class,()->Agendamento.builder().servico("Corte").barbeiro("Vini").dataHora(LocalDateTime.now().plusDays(1)).build());
    }
}
