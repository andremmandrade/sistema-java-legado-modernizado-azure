package com.elevatebsb.sistemajava.fornecedor;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FornecedorService {

    private final FornecedorRepository repository;

    public FornecedorService(FornecedorRepository repository) {
        this.repository = repository;
    }

    public List<FornecedorEntity> listar() {
        return repository.findAll();
    }

    public FornecedorEntity buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Fornecedor nao encontrado: " + id));
    }

    public FornecedorEntity criar(FornecedorEntity entity) {
        entity.setId(null);
        return repository.save(entity);
    }

    public FornecedorEntity atualizar(Long id, FornecedorEntity body) {
        FornecedorEntity current = buscarPorId(id);
        current.setNome(body.getNome());
        current.setCnpj(body.getCnpj());
        current.setEmail(body.getEmail());
        current.setFixo(body.getFixo());
        current.setNumero(body.getNumero());
        current.setDescricao(body.getDescricao());
        current.setCelular(body.getCelular());
        current.setCep(body.getCep());
        current.setBairro(body.getBairro());
        current.setEstado(body.getEstado());
        current.setCidade(body.getCidade());
        current.setRua(body.getRua());
        return repository.save(current);
    }

    public void excluir(Long id) {
        repository.deleteById(id);
    }
}
