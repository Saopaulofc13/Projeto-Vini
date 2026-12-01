package br.com.vinibarber;

import br.com.vinibarber.controller.BarberController;
import br.com.vinibarber.dao.*;
import br.com.vinibarber.server.BarberServer;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        int requestedPort = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        Path data = Path.of("data");
        BarberController controller = new BarberController(new ClienteTsvDAO(data.resolve("clientes.tsv")),
                new AgendamentoTsvDAO(data.resolve("agendamentos.tsv")));
        int port = new BarberServer(requestedPort, controller).start();
        System.out.println("ViniBarber disponível em http://localhost:" + port);
    }
}
