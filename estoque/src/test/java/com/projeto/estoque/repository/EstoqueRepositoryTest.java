package com.projeto.estoque.repository;

import com.projeto.estoque.entity.Categoria;
import com.projeto.estoque.entity.Produto;
import com.projeto.estoque.entity.Estoque;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class EstoqueRepositoryTest {

    @Autowired
    private EstoqueRepository estoqueRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void   deveDebitarEstoqueQuandoHouverQuantidadeSuficiente() {

        Categoria categoria = new Categoria();
        categoria.setNome("Informatica");

        categoriaRepository.save(categoria);

        Produto produto = new Produto();
        produto.setCategoria(categoria);
        produto.setNome("Notebook");

        Estoque estoque = new Estoque();
        estoque.setQuantidadeEstoque(30);

        produto.setEstoque(estoque);
        estoque.setProduto(produto);

        Produto produtoSalvo = produtoRepository.save(produto);
        Estoque estoqueSalvo = estoqueRepository.save(estoque);

        entityManager.flush();

        int linhasAlteradas = estoqueRepository.debitarEstoque(
                produtoSalvo.getId(), 20
        );

        entityManager.clear();

        Estoque estoqueAtualizado = estoqueRepository
                .findById(estoqueSalvo.getId())
                .orElseThrow();

        assertEquals(1, linhasAlteradas);
        assertEquals(10, estoqueAtualizado.getQuantidadeEstoque());
    }

    @Test
    void   nãodeveDebitarEstoqueQuandoHouverQuantidadeInsuficiente(){
        Categoria categoria = new Categoria();
        categoria.setNome("Informatica");

        categoriaRepository.save(categoria);

        Produto produto = new Produto();
        produto.setCategoria(categoria);
        produto.setNome("Notebook");

        Estoque estoque = new Estoque();
        estoque.setQuantidadeEstoque(30);

        produto.setEstoque(estoque);
        estoque.setProduto(produto);

        Produto produtoSalvo = produtoRepository.save(produto);
        Estoque estoqueSalvo = estoqueRepository.save(estoque);

        entityManager.flush();

        int linhasAlteradas = estoqueRepository.debitarEstoque(
                produtoSalvo.getId(), 40
        );

        entityManager.clear();

        Estoque estoqueAtualizado = estoqueRepository
                .findById(estoqueSalvo.getId())
                .orElseThrow();

        assertEquals(0, linhasAlteradas);
        assertEquals(30, estoqueAtualizado.getQuantidadeEstoque());
    }


    @Test
    void deveAumentarEstoqueNormalmente() {

        Categoria categoria = new Categoria();
        categoria.setNome("Informatica");

        Categoria categoriaSalva = categoriaRepository.save(categoria);

        Produto produto = new Produto();
        produto.setCategoria(categoriaSalva);
        produto.setNome("Notebook");

        Produto produtoSalvo = produtoRepository.save(produto);

        Estoque estoque = new Estoque();
        estoque.setQuantidadeEstoque(30);
        estoque.setProduto(produtoSalvo);

        produtoSalvo.setEstoque(estoque);

        Estoque estoqueSalvo = estoqueRepository.save(estoque);

        Long estoqueId = estoqueSalvo.getId();

        // Sincroniza os registros pendentes com o banco
        entityManager.flush();

        // Executa o UPDATE diretamente no banco
        int linhasAlteradas = estoqueRepository.adicionarEstoque(
                produtoSalvo.getId(), 20
        );

        // Limpa o contexto de persistência
        entityManager.clear();

        // Busca novamente o registro no banco
        Estoque estoqueAtualizado = estoqueRepository
                .findById(estoqueId)
                .orElseThrow();

        assertEquals(1, linhasAlteradas);
        assertEquals(50, estoqueAtualizado.getQuantidadeEstoque());
    }



}