package br.com.vinibarber.dao;
import br.com.vinibarber.model.Cliente;
import java.util.List;
import java.util.Optional;
public interface ClienteDAO { List<Cliente> listar(); Optional<Cliente> buscar(String id); Cliente salvar(Cliente cliente); }
