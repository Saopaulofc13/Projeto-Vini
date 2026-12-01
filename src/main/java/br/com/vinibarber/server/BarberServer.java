package br.com.vinibarber.server;
import br.com.vinibarber.controller.BarberController;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.BindException;
public class BarberServer {
    private final int port; private final BarberController controller;
    public BarberServer(int port,BarberController controller){this.port=port;this.controller=controller;}
    public int start() throws Exception {
        for (int candidate=port; candidate<port+20; candidate++) {
            try {
                HttpServer server=HttpServer.create(new InetSocketAddress(candidate),0);
                server.createContext("/",controller::handle);
                server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
                server.start();
                if (candidate!=port) System.out.println("A porta "+port+" estava ocupada; usando a porta livre "+candidate+".");
                return candidate;
            } catch (BindException e) { /* Tente a próxima porta disponível. */ }
        }
        throw new BindException("Não foi encontrada uma porta livre entre "+port+" e "+(port+19)+". Feche outra execução do ViniBarber e tente novamente.");
    }
}
