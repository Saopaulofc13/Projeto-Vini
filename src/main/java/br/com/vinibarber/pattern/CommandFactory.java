package br.com.vinibarber.pattern;
import br.com.vinibarber.dao.AgendamentoDAO;
import br.com.vinibarber.model.Agendamento;
public class CommandFactory {
    private final AgendamentoDAO dao;
    public CommandFactory(AgendamentoDAO dao) { this.dao=dao; }
    public Command criar(String acao, Agendamento agendamento, String id) {
        return switch (acao) {
            case "criar" -> new CriarAgendamentoCommand(dao, agendamento);
            case "editar" -> new EditarAgendamentoCommand(dao, agendamento);
            case "cancelar" -> new CancelarAgendamentoCommand(dao, id);
            default -> throw new IllegalArgumentException("Ação desconhecida.");
        };
    }
}
