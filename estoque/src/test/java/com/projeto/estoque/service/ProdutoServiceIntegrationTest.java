package com.projeto.estoque.service;

import com.projeto.estoque.dto.produto.ProdutoResponseDTO;
import com.projeto.estoque.dto.produto.ProdutoSaveRequetDTO;
import com.projeto.estoque.entity.Categoria;
import com.projeto.estoque.entity.Estoque;
import com.projeto.estoque.entity.Produto;
import com.projeto.estoque.enums.StatusCategoria;
import com.projeto.estoque.enums.StatusProduto;
import com.projeto.estoque.repository.CategoriaRepository;
import com.projeto.estoque.repository.EstoqueRepository;
import com.projeto.estoque.repository.ProdutoRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class ProdutoServiceIntegrationTest {

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private EstoqueRepository estoqueRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void deveCriarProdutoComEstoqueEAlterarSeuStatus() {
        Categoria categoria = new Categoria();
        categoria.setNome("Categoria do produto");
        categoria.setStatusCategoria(StatusCategoria.ATIVO);
        Categoria categoriaPersistida = categoriaRepository.saveAndFlush(categoria);
        long produtosAntes = produtoRepository.count();
        long estoquesAntes = estoqueRepository.count();

        ProdutoSaveRequetDTO requisicao = new ProdutoSaveRequetDTO(
                "Produto integração", "UN", 12, categoriaPersistida.getId()
        );
        ProdutoResponseDTO criado = produtoService.salvar(requisicao);

        assertNotNull(criado.getId());
        assertEquals("Produto integração", criado.getNome());
        assertEquals(StatusProduto.INATIVO,
                produtoService.atualizarParaInativo(criado.getId()).getStatusProduto());
        assertEquals(StatusProduto.ATIVO,
                produtoService.atualizarParaAtivo(criado.getId()).getStatusProduto());

        entityManager.flush();
        entityManager.clear();
        Produto persistido = produtoRepository.findById(criado.getId()).orElseThrow();
        Estoque estoquePersistido = persistido.getEstoque();

        assertEquals(StatusProduto.ATIVO, persistido.getStatusProduto());
        assertEquals(categoriaPersistida.getId(), persistido.getCategoria().getId());
        assertNotNull(estoquePersistido);
        assertEquals(12, estoquePersistido.getQuantidadeEstoque());
        assertEquals(produtosAntes + 1, produtoRepository.count());
        assertEquals(estoquesAntes + 1, estoqueRepository.count());
    }
}
