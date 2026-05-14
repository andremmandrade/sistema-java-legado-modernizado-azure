package com.elevatebsb.sistemajava.cliente;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public List<ClienteEntity> listar() {
        return repository.findAll();
    }

    public ClienteEntity buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente nao encontrado: " + id));
    }

    public ClienteEntity criar(ClienteEntity entity) {
        entity.setId(null);
        return repository.save(entity);
    }

    public ClienteEntity atualizar(Long id, ClienteEntity body) {
        ClienteEntity current = buscarPorId(id);
        current.setNome(body.getNome());
        current.setCpf(body.getCpf());
        current.setFixo(body.getFixo());
        current.setIdade(body.getIdade());
        current.setCidade(body.getCidade());
        current.setSexo(body.getSexo());
        current.setCelular(body.getCelular());
        current.setEmail(body.getEmail());
        current.setCep(body.getCep());
        current.setEstado(body.getEstado());
        current.setBairro(body.getBairro());
        current.setNumero(body.getNumero());
        current.setRua(body.getRua());
        return repository.save(current);
    }

    public void excluir(Long id) {
        repository.deleteById(id);
    }
}
