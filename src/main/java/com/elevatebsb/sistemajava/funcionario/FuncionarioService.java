package com.elevatebsb.sistemajava.funcionario;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FuncionarioService {

    private final FuncionarioRepository repository;

    public FuncionarioService(FuncionarioRepository repository) {
        this.repository = repository;
    }

    public List<FuncionarioEntity> listar() {
        return repository.findAll();
    }

    public FuncionarioEntity buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Funcionario nao encontrado: " + id));
    }

    public FuncionarioEntity criar(FuncionarioEntity entity) {
        entity.setId(null);
        return repository.save(entity);
    }

    public FuncionarioEntity atualizar(Long id, FuncionarioEntity body) {
        FuncionarioEntity current = buscarPorId(id);
        current.setNome(body.getNome());
        current.setCpf(body.getCpf());
        current.setEmail(body.getEmail());
        current.setFixo(body.getFixo());
        current.setIdade(body.getIdade());
        current.setSalario(body.getSalario());
        current.setCelular(body.getCelular());
        current.setNumero(body.getNumero());
        current.setData1(body.getData1());
        current.setDepartamento(body.getDepartamento());
        current.setFuncao(body.getFuncao());
        current.setObservacao(body.getObservacao());
        current.setSexo(body.getSexo());
        return repository.save(current);
    }

    public void excluir(Long id) {
        repository.deleteById(id);
    }
}
