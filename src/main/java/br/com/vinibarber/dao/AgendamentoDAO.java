package br.com.vinibarber.dao;
import br.com.vinibarber.model.Agendamento;
import java.util.List;
import java.util.Optional;
public interface AgendamentoDAO { List<Agendamento> listar(); Optional<Agendamento> buscar(String id); Agendamento salvar(Agendamento item); void remover(String id); }
