package br.com.vinibarber.dao;
import br.com.vinibarber.model.Agendamento;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;
public class AgendamentoTsvDAO implements AgendamentoDAO {
    private final TsvStore store;
    public AgendamentoTsvDAO(Path path) { store=new TsvStore(path); }
    public List<Agendamento> listar() { return store.read().stream().map(r -> Agendamento.builder().id(r[0]).clienteId(r[1]).servico(r[2]).barbeiro(r[3]).dataHora(LocalDateTime.parse(r[4])).status(r[5]).build()).toList(); }
    public Optional<Agendamento> buscar(String id) { return listar().stream().filter(a -> a.id().equals(id)).findFirst(); }
    public Agendamento salvar(Agendamento a) { var rows=new ArrayList<>(store.read()); rows.removeIf(r -> r[0].equals(a.id())); rows.add(new String[]{a.id(),a.clienteId(),a.servico(),a.barbeiro(),a.dataHora().toString(),a.status()}); store.write(rows); return a; }
    public void remover(String id) { var rows=new ArrayList<>(store.read()); rows.removeIf(r -> r[0].equals(id)); store.write(rows); }
}
