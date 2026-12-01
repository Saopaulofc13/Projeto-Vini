package br.com.vinibarber.dao;
import br.com.vinibarber.model.Cliente;
import java.nio.file.Path;
import java.util.*;
public class ClienteTsvDAO implements ClienteDAO {
    private final TsvStore store;
    public ClienteTsvDAO(Path path) { store=new TsvStore(path); }
    public List<Cliente> listar() { return store.read().stream().map(r -> new Cliente(r[0],r[1],r[2],r[3])).toList(); }
    public Optional<Cliente> buscar(String id) { return listar().stream().filter(c -> c.id().equals(id)).findFirst(); }
    public Cliente salvar(Cliente c) { var rows=new ArrayList<>(store.read()); rows.removeIf(r -> r[0].equals(c.id())); rows.add(new String[]{c.id(),c.nome(),c.telefone(),c.email()}); store.write(rows); return c; }
}
