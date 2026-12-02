package com.projeto.estoque.service;

import com.projeto.estoque.entity.MovimentacaoEstoque;
import com.projeto.estoque.exception.FuncionarioNaoEncontradoException;
import com.projeto.estoque.exception.ProdutoNaoEncontradoExeption;
import com.projeto.estoque.repository.FuncionarioRepository;
import com.projeto.estoque.repository.MovimentacaoEstoqueRepository;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovimentacaoEstoqueServiceTest {

    @Mock
    private MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    @Mock
    private FuncionarioRepository funcionarioRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private MovimentacaoEstoqueService movimentacaoEstoqueService;

    private final Pageable pageable = PageRequest.of(0, 10);

    @Test
    void deveListarMovimentacoesPorFuncionarioExistente() {
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        Page<MovimentacaoEstoque> pagina = new PageImpl<>(List.of(movimentacao), pageable, 1);
        when(funcionarioRepository.existsById(3L)).thenReturn(true);
        when(movimentacaoEstoqueRepository.findAllByFuncionarioId(3L, pageable)).thenReturn(pagina);

        assertSame(pagina, movimentacaoEstoqueService.movimentacaoPorFuncionario(3L, pageable));

        verify(funcionarioRepository).existsById(3L);
        verify(movimentacaoEstoqueRepository).findAllByFuncionarioId(3L, pageable);
    }

    @Test
    void deveRejeitarFuncionarioInexistenteSemConsultarMovimentacoes() {
        when(funcionarioRepository.existsById(3L)).thenReturn(false);

        assertThrows(FuncionarioNaoEncontradoException.class,
                () -> movimentacaoEstoqueService.movimentacaoPorFuncionario(3L, pageable));

        verifyNoInteractions(movimentacaoEstoqueRepository);
    }

    @Test
    void deveListarMovimentacoesPorFuncionarioEProdutoExistentes() {
        Page<MovimentacaoEstoque> pagina = new PageImpl<>(
                List.of(new MovimentacaoEstoque()), pageable, 1
        );
        when(funcionarioRepository.existsById(3L)).thenReturn(true);
        when(produtoRepository.existsById(8L)).thenReturn(true);
        when(movimentacaoEstoqueRepository.findAllByEstoqueProdutoIdAndFuncionarioId(8L, 3L, pageable))
                .thenReturn(pagina);

        assertSame(pagina, movimentacaoEstoqueService.movimentacaoPorFuncionarioEProduto(8L, 3L, pageable));

        verify(movimentacaoEstoqueRepository).findAllByEstoqueProdutoIdAndFuncionarioId(8L, 3L, pageable);
    }

    @Test
    void deveRejeitarFuncionarioOuProdutoAusenteNaBuscaCombinada() {
        when(funcionarioRepository.existsById(3L)).thenReturn(false);

        assertThrows(FuncionarioNaoEncontradoException.class,
                () -> movimentacaoEstoqueService.movimentacaoPorFuncionarioEProduto(8L, 3L, pageable));
        verifyNoInteractions(movimentacaoEstoqueRepository, produtoRepository);

        reset(funcionarioRepository);
        when(funcionarioRepository.existsById(3L)).thenReturn(true);
        when(produtoRepository.existsById(8L)).thenReturn(false);

        assertThrows(FuncionarioNaoEncontradoException.class,
                () -> movimentacaoEstoqueService.movimentacaoPorFuncionarioEProduto(8L, 3L, pageable));
        verifyNoInteractions(movimentacaoEstoqueRepository);
    }

    @Test
    void deveListarMovimentacoesPorProdutoExistente() {
        Page<MovimentacaoEstoque> pagina = new PageImpl<>(
                List.of(new MovimentacaoEstoque()), pageable, 1
        );
        when(produtoRepository.existsById(8L)).thenReturn(true);
        when(movimentacaoEstoqueRepository.findAllByEstoqueProdutoId(8L, pageable)).thenReturn(pagina);

        assertSame(pagina, movimentacaoEstoqueService.movimentacaoPorProduto(8L, pageable));

        verify(movimentacaoEstoqueRepository).findAllByEstoqueProdutoId(8L, pageable);
    }

    @Test
    void deveRejeitarProdutoInexistenteSemConsultarMovimentacoes() {
        when(produtoRepository.existsById(8L)).thenReturn(false);

        assertThrows(ProdutoNaoEncontradoExeption.class,
                () -> movimentacaoEstoqueService.movimentacaoPorProduto(8L, pageable));

        verifyNoInteractions(movimentacaoEstoqueRepository);
    }
}
