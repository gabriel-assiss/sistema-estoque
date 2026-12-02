package com.projeto.estoque.service;

import com.projeto.estoque.dto.compra.CompraResponseDTO;
import com.projeto.estoque.dto.compra.CompraRequestDTO;
import com.projeto.estoque.dto.compra.ItemCompraRequestDTO;
import com.projeto.estoque.entity.*;
import com.projeto.estoque.enums.StatusCompra;
import com.projeto.estoque.enums.TipoMovimentacao;
import com.projeto.estoque.exception.CompraNaoEncontradaException;
import com.projeto.estoque.exception.EstoqueInsuficienteException;
import com.projeto.estoque.exception.FuncionarioNaoEncontradoException;
import com.projeto.estoque.exception.FornecedorNaoEncontradoException;
import com.projeto.estoque.exception.ProdutoNaoEncontradoExeption;
import com.projeto.estoque.exception.StatusInvalidoException;
import com.projeto.estoque.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompraServiceTest {

    @Mock
    private CompraRepository compraRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private FornecedorRepository fornecedorRepository;

    @Mock
    private FuncionarioRepository funcionarioRepository;

    @Mock
    private MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    @Mock
    private ItemCompraRepository itemCompraRepository;

    @InjectMocks
    private CompraService compraService;

    private final Pageable pageable = PageRequest.of(0, 10);

    @Test
    void deveSalvarCompraAtualizandoEstoqueERegistrandoEntrada() {
        CompraRequestDTO request = new CompraRequestDTO();
        request.setFornecedor(4L);
        request.setFuncionario(2L);
        ItemCompraRequestDTO item = new ItemCompraRequestDTO();
        item.setProdutoId(9L);
        item.setQuantidade(5);
        request.setItens(List.of(item));

        Fornecedor fornecedor = new Fornecedor(4L, "Fornecedor", null);
        Funcionario funcionario = new Funcionario();
        funcionario.setId(2L);
        Produto produto = new Produto();
        produto.setId(9L);
        Estoque estoque = new Estoque(3L, 10, produto);
        produto.setEstoque(estoque);

        when(fornecedorRepository.findById(4L)).thenReturn(Optional.of(fornecedor));
        when(funcionarioRepository.findById(2L)).thenReturn(Optional.of(funcionario));
        when(produtoRepository.findById(9L)).thenReturn(Optional.of(produto));
        when(compraRepository.save(any(Compra.class))).thenAnswer(invocation -> {
            Compra salva = invocation.getArgument(0);
            salva.setId(12L);
            return salva;
        });

        CompraResponseDTO resposta = compraService.salvar(request);

        assertEquals(12L, resposta.getId());
        assertEquals(StatusCompra.CONCLUIDA, resposta.getStatusCompra());
        assertEquals(15, estoque.getQuantidadeEstoque());

        ArgumentCaptor<MovimentacaoEstoque> captor = ArgumentCaptor.forClass(MovimentacaoEstoque.class);
        verify(movimentacaoEstoqueRepository).save(captor.capture());
        assertSame(estoque, captor.getValue().getEstoque());
        assertSame(funcionario, captor.getValue().getFuncionario());
        assertEquals(5, captor.getValue().getQuantidade());
        assertEquals(TipoMovimentacao.ENTRADA, captor.getValue().getTipoDeMovimentacao());
        ArgumentCaptor<Compra> compraCaptor = ArgumentCaptor.forClass(Compra.class);
        verify(compraRepository).save(compraCaptor.capture());
        assertEquals(1, compraCaptor.getValue().getItensCompra().size());
        assertEquals(5, compraCaptor.getValue().getItensCompra().get(0).getQuantidade());
    }

    @Test
    void deveLancarExcecaoAoSalvarCompraComFornecedorInexistente() {
        CompraRequestDTO request = new CompraRequestDTO();
        request.setFornecedor(4L);
        when(fornecedorRepository.findById(4L)).thenReturn(Optional.empty());

        assertThrows(FornecedorNaoEncontradoException.class, () -> compraService.salvar(request));

        verifyNoInteractions(funcionarioRepository, produtoRepository, movimentacaoEstoqueRepository);
        verify(compraRepository, never()).save(any(Compra.class));
    }

    @Test
    void deveLancarExcecaoAoSalvarCompraComFuncionarioInexistente() {
        CompraRequestDTO request = new CompraRequestDTO();
        request.setFornecedor(4L);
        request.setFuncionario(2L);
        when(fornecedorRepository.findById(4L)).thenReturn(Optional.of(new Fornecedor()));
        when(funcionarioRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(FuncionarioNaoEncontradoException.class, () -> compraService.salvar(request));

        verifyNoInteractions(produtoRepository, movimentacaoEstoqueRepository);
        verify(compraRepository, never()).save(any(Compra.class));
    }

    @Test
    void deveLancarExcecaoAoSalvarCompraComProdutoInexistente() {
        CompraRequestDTO request = new CompraRequestDTO();
        request.setFornecedor(4L);
        request.setFuncionario(2L);
        ItemCompraRequestDTO item = new ItemCompraRequestDTO();
        item.setProdutoId(9L);
        item.setQuantidade(5);
        request.setItens(List.of(item));
        when(fornecedorRepository.findById(4L)).thenReturn(Optional.of(new Fornecedor()));
        when(funcionarioRepository.findById(2L)).thenReturn(Optional.of(new Funcionario()));
        when(produtoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ProdutoNaoEncontradoExeption.class, () -> compraService.salvar(request));

        verifyNoInteractions(movimentacaoEstoqueRepository);
        verify(compraRepository, never()).save(any(Compra.class));
    }

    @Test
    void deveListarComprasEBuscarPorId() {
        Compra compra = new Compra();
        compra.setId(1L);
        compra.setStatusCompra(StatusCompra.CONCLUIDA);
        Page<Compra> pagina = new PageImpl<>(List.of(compra), pageable, 1);
        when(compraRepository.findAll(pageable)).thenReturn(pagina);
        when(compraRepository.findById(1L)).thenReturn(Optional.of(compra));
        when(compraRepository.findById(404L)).thenReturn(Optional.empty());

        assertEquals(1, compraService.listarTodos(pageable).getNumberOfElements());
        assertEquals(1L, compraService.buscarPorId(1L).getId());
        assertThrows(CompraNaoEncontradaException.class, () -> compraService.buscarPorId(404L));
        verify(compraRepository).findAll(pageable);
    }

    @Test
    void deveBuscarComprasPorFuncionarioEFornecedor() {
        Funcionario funcionario = new Funcionario();
        Fornecedor fornecedor = new Fornecedor();
        Compra compra = new Compra();
        compra.setId(5L);
        Page<Compra> pagina = new PageImpl<>(List.of(compra), pageable, 1);
        when(funcionarioRepository.findById(2L)).thenReturn(Optional.of(funcionario));
        when(fornecedorRepository.findById(4L)).thenReturn(Optional.of(fornecedor));
        when(compraRepository.findByFuncionario(funcionario, pageable)).thenReturn(pagina);
        when(compraRepository.findByFornecedor(fornecedor, pageable)).thenReturn(pagina);

        assertEquals(5L, compraService.buscarPorFuncionario(2L, pageable).getContent().get(0).getId());
        assertEquals(5L, compraService.buscarPorFornecedor(4L, pageable).getContent().get(0).getId());
        verify(compraRepository).findByFuncionario(funcionario, pageable);
        verify(compraRepository).findByFornecedor(fornecedor, pageable);
    }

    @Test
    void deveRejeitarBuscaDeComprasPorFuncionarioOuFornecedorInexistente() {
        when(funcionarioRepository.findById(404L)).thenReturn(Optional.empty());
        when(fornecedorRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(FuncionarioNaoEncontradoException.class,
                () -> compraService.buscarPorFuncionario(404L, pageable));
        assertThrows(FornecedorNaoEncontradoException.class,
                () -> compraService.buscarPorFornecedor(404L, pageable));

        verify(compraRepository, never()).findByFuncionario(any(), any());
        verify(compraRepository, never()).findByFornecedor(any(), any());
    }

    @Test
    void LancarExcecaoSeCompraNaoExiste(){
        Long idCompra = 1L;
        Long idFuncionario = 2L;

        when(compraRepository.findById(idCompra)).thenReturn(Optional.empty());

        assertThrows(CompraNaoEncontradaException.class,
                ()->compraService.cancelar(idCompra,idFuncionario));

        verify(compraRepository).findById(idCompra);

        verifyNoInteractions(
                produtoRepository,
                fornecedorRepository,
                funcionarioRepository,
                movimentacaoEstoqueRepository,
                itemCompraRepository
        );

    }

    @Test
    void LancarExcecaoSeFuncionarioNaoExiste(){
        Long idCompra = 1L;
        Long idFuncionario = 2L;
    Compra compra = new Compra();
        when(funcionarioRepository.findById(idFuncionario)).thenReturn(Optional.empty());
        when(compraRepository.findById(idCompra)).thenReturn(Optional.of(compra));

        assertThrows(FuncionarioNaoEncontradoException.class,
                ()->compraService.cancelar(idCompra,idFuncionario));

        verify(funcionarioRepository).findById(idFuncionario);
        verify(compraRepository).findById(idCompra);

        verifyNoInteractions(
                produtoRepository,
                fornecedorRepository,
                movimentacaoEstoqueRepository,
                itemCompraRepository
        );

    }
    @Test
    void deveLancarExcecaoQuandoCompraJaEstiverCancelada(){
        Long idCompra = 1L;
        Long idFuncionario = 2L;
        StatusCompra statusCompra = StatusCompra.CANCELADA;
        Compra compra = new Compra();
        compra.setStatusCompra(statusCompra);
        Funcionario funcionario = new Funcionario();
        when(funcionarioRepository.findById(idFuncionario)).thenReturn(Optional.of(funcionario));
        when(compraRepository.findById(idCompra)).thenReturn(Optional.of(compra));
        assertThrows(StatusInvalidoException.class,
                ()->compraService.cancelar(idCompra,idFuncionario));

        verify(funcionarioRepository).findById(idFuncionario);
        verify(compraRepository).findById(idCompra);
        verify(compraRepository, never()).save(any(Compra.class));

        verifyNoInteractions(
                produtoRepository,
                fornecedorRepository,
                movimentacaoEstoqueRepository,
                itemCompraRepository
        );

    }
    @Test
    void deveLancarExcecaoQuandoEstoqueInsuficiente(){
        Long idCompra = 1L;
        Long idFuncionario = 2L;
        Produto produto1 = new Produto();
        Estoque estoque1 = new Estoque();
        estoque1.setQuantidadeEstoque(1);
        produto1.setEstoque(estoque1);

        StatusCompra statusCompra = StatusCompra.CONCLUIDA;
        Compra compra = new Compra();
        compra.setStatusCompra(statusCompra);

        ItemCompra itemCompra1 = new ItemCompra();
        itemCompra1.setProduto(produto1);
        itemCompra1.setQuantidade(23);

        List<ItemCompra> itens = Arrays.asList(itemCompra1);



        Funcionario funcionario = new Funcionario();
        when(funcionarioRepository.findById(idFuncionario)).thenReturn(Optional.of(funcionario));
        when(compraRepository.findById(idCompra)).thenReturn(Optional.of(compra));
        when(itemCompraRepository.findByCompra(compra)).thenReturn(itens);


        assertThrows(EstoqueInsuficienteException.class,
                ()->compraService.cancelar(idCompra,idFuncionario));


        assertEquals(1, estoque1.getQuantidadeEstoque());
        verify(itemCompraRepository).findByCompra(compra);
        verify(funcionarioRepository).findById(idFuncionario);
        verify(compraRepository).findById(idCompra);
        verify(compraRepository, never()).save(any(Compra.class));

        verifyNoInteractions(
                fornecedorRepository,
                movimentacaoEstoqueRepository,
                produtoRepository
        );

    }
    @Test
    void deveCancelarCompraQuandoEstoqueForSuficiente() {
        Long idCompra = 1L;
        Long idFuncionario = 2L;

        Compra compra = new Compra();
        compra.setId(idCompra);
        compra.setStatusCompra(StatusCompra.CONCLUIDA);

        ItemCompra itemCompra1 = new ItemCompra();
        Produto produto1 = new Produto();
        itemCompra1.setProduto(produto1);

        Funcionario funcionario = new Funcionario();

        Estoque estoque = new Estoque();
        estoque.setQuantidadeEstoque(30);
        estoque.setProduto(produto1);
        produto1.setEstoque(estoque);

        itemCompra1.setQuantidade(5);
        List<ItemCompra> itens = Arrays.asList(itemCompra1);

        when(compraRepository.findById(idCompra))
                .thenReturn(Optional.of(compra));

        when(funcionarioRepository.findById(idFuncionario))
                .thenReturn(Optional.of(funcionario));

        when(itemCompraRepository.findByCompra(compra))
                .thenReturn(itens);

        when(compraRepository.save(compra))
                .thenReturn(compra);

        // Act
        CompraResponseDTO resultado =
                compraService.cancelar(idCompra, idFuncionario);

        // Captura da movimentação
        ArgumentCaptor<MovimentacaoEstoque> movimentacaoCaptor =
                ArgumentCaptor.forClass(MovimentacaoEstoque.class);

        verify(movimentacaoEstoqueRepository, times(1))
                .save(movimentacaoCaptor.capture());

        MovimentacaoEstoque movimentacao = movimentacaoCaptor.getValue();

        // Assert
        assertNotNull(resultado);
        assertEquals(idCompra, resultado.getId());
        assertEquals(StatusCompra.CANCELADA, resultado.getStatusCompra());

        assertEquals(25, estoque.getQuantidadeEstoque());

        assertEquals(5, movimentacao.getQuantidade());
        assertEquals(TipoMovimentacao.MUDANCA,
                movimentacao.getTipoDeMovimentacao());

        assertSame(funcionario, movimentacao.getFuncionario());
        assertSame(estoque, movimentacao.getEstoque());




        verify(compraRepository).save(compra);
    }


}


