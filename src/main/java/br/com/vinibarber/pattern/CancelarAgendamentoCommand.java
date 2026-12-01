package br.com.vinibarber.pattern;
import br.com.vinibarber.dao.AgendamentoDAO;
public record CancelarAgendamentoCommand(AgendamentoDAO dao, String id) implements Command { public void executar() { dao.remover(id); } }
