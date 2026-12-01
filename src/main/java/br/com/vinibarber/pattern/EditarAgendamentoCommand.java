package br.com.vinibarber.pattern;
import br.com.vinibarber.dao.AgendamentoDAO;
import br.com.vinibarber.model.Agendamento;
public record EditarAgendamentoCommand(AgendamentoDAO dao, Agendamento agendamento) implements Command { public void executar() { dao.salvar(agendamento); } }
