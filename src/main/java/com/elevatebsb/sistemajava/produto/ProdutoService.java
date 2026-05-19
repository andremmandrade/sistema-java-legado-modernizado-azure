package com.elevatebsb.sistemajava.produto;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public List<ProdutoEntity> listar() {
        return repository.findAll();
    }

    public ProdutoEntity buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produto nao encontrado: " + id));
    }

    public ProdutoEntity criar(ProdutoEntity entity) {
        entity.setId(null);
        return repository.save(entity);
    }

    public ProdutoEntity atualizar(Long id, ProdutoEntity body) {
        ProdutoEntity current = buscarPorId(id);
        current.setNome(body.getNome());
        current.setValorDaCompra(body.getValorDaCompra());
        current.setMarca(body.getMarca());
        current.setValorDaVenda(body.getValorDaVenda());
        current.setCategoria(body.getCategoria());
        current.setDescricao(body.getDescricao());
        current.setFornecedor(body.getFornecedor());
        current.setPrateleira(body.getPrateleira());
        current.setDataDaCompra(body.getDataDaCompra());
        current.setQuantidade(body.getQuantidade());
        return repository.save(current);
    }

    public void excluir(Long id) {
        repository.deleteById(id);
    }
}
