package com.projeto.estoque.service;

import com.projeto.estoque.dto.produto.ProdutoResponseDTO;
import com.projeto.estoque.dto.produto.ProdutoSaveRequetDTO;
import com.projeto.estoque.entity.Categoria;
import com.projeto.estoque.entity.Estoque;
import com.projeto.estoque.entity.Produto;
import com.projeto.estoque.enums.StatusCategoria;
import com.projeto.estoque.enums.StatusProduto;
import com.projeto.estoque.exception.CategoriaNaoEncontradoException;
import com.projeto.estoque.exception.ProdutoExistenteException;
import com.projeto.estoque.exception.ProdutoNaoEncontradoExeption;
import com.projeto.estoque.exception.StatusInvalidoException;
import com.projeto.estoque.repository.CategoriaRepository;
import com.projeto.estoque.repository.EstoqueRepository;
import com.projeto.estoque.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private EstoqueRepository estoqueRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProdutoService produtoService;

    private final Pageable pageable = PageRequest.of(0, 10);

    private ProdutoSaveRequetDTO novoProdutoDto() {
        return new ProdutoSaveRequetDTO("Mouse", "UN", 12, 2L);
    }

    private Produto produto() {
        Categoria categoria = new Categoria(2L, "Acessórios", StatusCategoria.ATIVO);
        Produto produto = new Produto(6L, "Mouse", "UN", StatusProduto.ATIVO, categoria);
        produto.setEstoque(new Estoque(9L, 12, produto));
        return produto;
    }

    @Test
    void deveTransformarDtoEmProdutoAtivoAssociadoACategoria() {
        Categoria categoria = new Categoria(2L, "Acessórios", StatusCategoria.ATIVO);
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria));

        Produto produto = produtoService.transformarDTOemProduto(novoProdutoDto());

        assertEquals("Mouse", produto.getNome());
        assertEquals("UN", produto.getUnidadeMedida());
        assertEquals(StatusProduto.ATIVO, produto.getStatusProduto());
        assertSame(categoria, produto.getCategoria());
    }

    @Test
    void deveFalharAoTransformarDtoComCategoriaInexistente() {
        when(categoriaRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(CategoriaNaoEncontradoException.class,
                () -> produtoService.transformarDTOemProduto(novoProdutoDto()));
    }

    @Test
    void deveTransformarProdutoEmResponseDto() {
        ProdutoResponseDTO resposta = produtoService.transformarEmResponseDTO(produto());

        assertEquals(6L, resposta.getId());
        assertEquals("Mouse", resposta.getNome());
        assertEquals(2L, resposta.getCategoriaId());
        assertEquals("Acessórios", resposta.getCategoriaNome());
    }

    @Test
    void deveBuscarProdutosPorCategoriaERejeitarResultadoVazio() {
        Produto produto = produto();
        when(produtoRepository.findAllByCategoriaNomeIgnoreCase("Acessórios", pageable))
                .thenReturn(new PageImpl<>(List.of(produto), pageable, 1));
        when(produtoRepository.findAllByCategoriaNomeIgnoreCase("Inexistente", pageable))
                .thenReturn(Page.empty(pageable));

        assertEquals("Mouse", produtoService.buscarPorCategoria("Acessórios", pageable)
                .getContent().get(0).getNome());
        assertThrows(ProdutoNaoEncontradoExeption.class,
                () -> produtoService.buscarPorCategoria("Inexistente", pageable));
    }

    @Test
    void deveSalvarProdutoEInicializarSeuEstoque() {
        Categoria categoria = new Categoria(2L, "Acessórios", StatusCategoria.ATIVO);
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria));
        when(categoriaRepository.existsById(2L)).thenReturn(true);
        when(produtoRepository.existsByNome("Mouse")).thenReturn(false);
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> {
            Produto salvo = invocation.getArgument(0);
            salvo.setId(6L);
            return salvo;
        });
        when(estoqueRepository.save(any(Estoque.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProdutoResponseDTO resposta = produtoService.salvar(novoProdutoDto());

        assertEquals(6L, resposta.getId());
        assertEquals("Mouse", resposta.getNome());
        org.mockito.ArgumentCaptor<Estoque> captor = org.mockito.ArgumentCaptor.forClass(Estoque.class);
        verify(estoqueRepository).save(captor.capture());
        assertEquals(12, captor.getValue().getQuantidadeEstoque());
        assertEquals(6L, captor.getValue().getProduto().getId());
    }

    @Test
    void deveRejeitarProdutoDuplicadoEProdutoSemCategoria() {
        Categoria categoria = new Categoria(2L, "Acessórios", StatusCategoria.ATIVO);
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria));
        when(produtoRepository.existsByNome("Mouse")).thenReturn(true);

        assertThrows(ProdutoExistenteException.class, () -> produtoService.salvar(novoProdutoDto()));
        verify(produtoRepository, never()).save(any(Produto.class));

        when(produtoRepository.existsByNome("Mouse")).thenReturn(false);
        when(categoriaRepository.existsById(2L)).thenReturn(false);
        assertThrows(CategoriaNaoEncontradoException.class, () -> produtoService.salvar(novoProdutoDto()));
        verify(produtoRepository, never()).save(any(Produto.class));
    }

    @Test
    void deveListarProdutosEBuscarPorId() {
        Produto produto = produto();
        when(produtoRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(produto), pageable, 1));
        when(produtoRepository.findById(6L)).thenReturn(Optional.of(produto));

        assertEquals(1, produtoService.listarTodos(pageable).getNumberOfElements());
        assertEquals("Mouse", produtoService.buscarPorId(6L).getNome());
    }

    @Test
    void deveFalharAoBuscarProdutoInexistente() {
        when(produtoRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ProdutoNaoEncontradoExeption.class, () -> produtoService.buscarPorId(404L));
    }

    @Test
    void deveAlternarStatusDoProdutoERejeitarStatusJaAplicado() {
        Produto produto = produto();
        when(produtoRepository.findById(6L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(StatusProduto.INATIVO, produtoService.atualizarParaInativo(6L).getStatusProduto());
        assertThrows(StatusInvalidoException.class, () -> produtoService.atualizarParaInativo(6L));
        assertEquals(StatusProduto.ATIVO, produtoService.atualizarParaAtivo(6L).getStatusProduto());
        assertThrows(StatusInvalidoException.class, () -> produtoService.atualizarParaAtivo(6L));
        verify(produtoRepository, times(2)).save(produto);
    }

    @Test
    void deveFalharAoAlterarStatusDeProdutoInexistente() {
        when(produtoRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ProdutoNaoEncontradoExeption.class, () -> produtoService.atualizarParaInativo(404L));
        assertThrows(ProdutoNaoEncontradoExeption.class, () -> produtoService.atualizarParaAtivo(404L));
        verify(produtoRepository, never()).save(any());
    }

    @Test
    void deveDeletarProdutoPeloId() {
        produtoService.deletarPorId(6L);

        verify(produtoRepository).deleteById(6L);
    }
}
