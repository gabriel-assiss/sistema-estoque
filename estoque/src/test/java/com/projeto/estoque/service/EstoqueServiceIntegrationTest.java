package com.projeto.estoque.service;

import com.projeto.estoque.entity.Categoria;
import com.projeto.estoque.entity.Estoque;
import com.projeto.estoque.entity.Produto;
import com.projeto.estoque.exception.EstoqueInsuficienteException;
import com.projeto.estoque.repository.CategoriaRepository;
import com.projeto.estoque.repository.EstoqueRepository;
import com.projeto.estoque.repository.ProdutoRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class EstoqueServiceIntegrationTest {

    @Autowired
    private EstoqueService estoqueService;

    @Autowired
    private EstoqueRepository estoqueRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void devePersistirAumentoDeEstoque() {
        Estoque estoque = criarEstoque(10);
        long registrosAntes = estoqueRepository.count();

        estoqueService.atualizarQuantidadeMais(estoque.getProduto().getId(), 5);

        Estoque estoquePersistido = recarregarEstoque(estoque.getId());

        assertEquals(15, estoquePersistido.getQuantidadeEstoque());
        assertEquals(registrosAntes, estoqueRepository.count());
    }

    @Test
    void devePersistirDebitoDeEstoque() {
        Estoque estoque = criarEstoque(10);
        long registrosAntes = estoqueRepository.count();

        estoqueService.atualizarQuantidadeMenos(estoque.getProduto().getId(), 4);

        Estoque estoquePersistido = recarregarEstoque(estoque.getId());

        assertEquals(6, estoquePersistido.getQuantidadeEstoque());
        assertEquals(registrosAntes, estoqueRepository.count());
    }

    @Test
    void deveManterEstoqueQuandoDebitoForInsuficiente() {
        Estoque estoque = criarEstoque(3);
        long registrosAntes = estoqueRepository.count();

        assertThrows(EstoqueInsuficienteException.class,
                () -> estoqueService.atualizarQuantidadeMenos(
                        estoque.getProduto().getId(), 4));

        Estoque estoquePersistido = recarregarEstoque(estoque.getId());

        assertEquals(3, estoquePersistido.getQuantidadeEstoque());
        assertEquals(registrosAntes, estoqueRepository.count());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void deveRejeitarAumentoComQuantidadeInvalida(int quantidade) {
        Estoque estoque = criarEstoque(8);
        long registrosAntes = estoqueRepository.count();

        assertThrows(IllegalArgumentException.class,
                () -> estoqueService.atualizarQuantidadeMais(
                        estoque.getProduto().getId(), quantidade));

        Estoque estoquePersistido = recarregarEstoque(estoque.getId());

        assertEquals(8, estoquePersistido.getQuantidadeEstoque());
        assertEquals(registrosAntes, estoqueRepository.count());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void deveRejeitarDebitoComQuantidadeInvalida(int quantidade) {
        Estoque estoque = criarEstoque(8);
        long registrosAntes = estoqueRepository.count();

        assertThrows(IllegalArgumentException.class,
                () -> estoqueService.atualizarQuantidadeMenos(
                        estoque.getProduto().getId(), quantidade));

        Estoque estoquePersistido = recarregarEstoque(estoque.getId());

        assertEquals(8, estoquePersistido.getQuantidadeEstoque());
        assertEquals(registrosAntes, estoqueRepository.count());
    }

    private Estoque criarEstoque(int quantidade) {
        Categoria categoria = new Categoria();
        categoria.setNome("Categoria de integração");
        Categoria categoriaPersistida = categoriaRepository.save(categoria);

        Produto produto = new Produto();
        produto.setNome("Produto de integração");
        produto.setCategoria(categoriaPersistida);
        Produto produtoPersistido = produtoRepository.save(produto);

        Estoque estoque = new Estoque();
        estoque.setQuantidadeEstoque(quantidade);
        estoque.setProduto(produtoPersistido);
        produtoPersistido.setEstoque(estoque);

        return estoqueRepository.saveAndFlush(estoque);
    }

    private Estoque recarregarEstoque(Long id) {
        entityManager.flush();
        entityManager.clear();
        return estoqueRepository.findById(id).orElseThrow();
    }
}
