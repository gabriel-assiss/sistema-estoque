package com.projeto.estoque.service;

import com.projeto.estoque.dto.compra.CompraRequestDTO;
import com.projeto.estoque.dto.compra.CompraResponseDTO;
import com.projeto.estoque.dto.compra.ItemCompraRequestDTO;
import com.projeto.estoque.entity.Categoria;
import com.projeto.estoque.entity.Compra;
import com.projeto.estoque.entity.Estoque;
import com.projeto.estoque.entity.Fornecedor;
import com.projeto.estoque.entity.Funcionario;
import com.projeto.estoque.entity.ItemCompra;
import com.projeto.estoque.entity.MovimentacaoEstoque;
import com.projeto.estoque.entity.Produto;
import com.projeto.estoque.enums.RoleFuncionario;
import com.projeto.estoque.enums.StatusCompra;
import com.projeto.estoque.enums.StatusFornecedor;
import com.projeto.estoque.enums.StatusFuncionario;
import com.projeto.estoque.enums.TipoMovimentacao;
import com.projeto.estoque.repository.CategoriaRepository;
import com.projeto.estoque.repository.CompraRepository;
import com.projeto.estoque.repository.EstoqueRepository;
import com.projeto.estoque.repository.FornecedorRepository;
import com.projeto.estoque.repository.FuncionarioRepository;
import com.projeto.estoque.repository.ItemCompraRepository;
import com.projeto.estoque.repository.MovimentacaoEstoqueRepository;
import com.projeto.estoque.repository.ProdutoRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class CompraServiceIntegrationTest {

    @Autowired
    private CompraService compraService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private EstoqueRepository estoqueRepository;

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private ItemCompraRepository itemCompraRepository;

    @Autowired
    private MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void devePersistirCompraEEntradaDeEstoque() {
        DadosCompra dados = criarDadosCompra(20);
        long comprasAntes = compraRepository.count();
        long itensAntes = itemCompraRepository.count();
        long movimentacoesAntes = movimentacaoEstoqueRepository.count();

        CompraResponseDTO resposta = compraService.salvar(criarRequisicao(dados, 5));

        assertNotNull(resposta.getId());
        assertEquals(StatusCompra.CONCLUIDA, resposta.getStatusCompra());

        entityManager.flush();
        entityManager.clear();

        Compra compraPersistida = compraRepository.findById(resposta.getId()).orElseThrow();
        List<ItemCompra> itens = itemCompraRepository.findByCompra(compraPersistida);
        Estoque estoquePersistido = estoqueRepository.findById(dados.estoqueId()).orElseThrow();
        List<MovimentacaoEstoque> movimentacoes = movimentacaoEstoqueRepository
                .findAllByEstoqueProdutoId(dados.produtoId(), org.springframework.data.domain.PageRequest.of(0, 10))
                .getContent();

        assertEquals(comprasAntes + 1, compraRepository.count());
        assertEquals(itensAntes + 1, itemCompraRepository.count());
        assertEquals(movimentacoesAntes + 1, movimentacaoEstoqueRepository.count());
        assertEquals(1, itens.size());
        assertEquals(5, itens.get(0).getQuantidade());
        assertEquals(25, estoquePersistido.getQuantidadeEstoque());
        assertEquals(1, movimentacoes.size());
        assertEquals(TipoMovimentacao.ENTRADA, movimentacoes.get(0).getTipoDeMovimentacao());
        assertEquals(dados.funcionarioId(), movimentacoes.get(0).getFuncionario().getId());
    }

    @Test
    void deveCancelarCompraEReverterEstoqueComMovimentacao() {
        DadosCompra dados = criarDadosCompra(20);
        CompraResponseDTO criada = compraService.salvar(criarRequisicao(dados, 5));

        CompraResponseDTO cancelada = compraService.cancelar(criada.getId(), dados.funcionarioId());

        assertEquals(StatusCompra.CANCELADA, cancelada.getStatusCompra());

        entityManager.flush();
        entityManager.clear();

        Compra compraPersistida = compraRepository.findById(criada.getId()).orElseThrow();
        Estoque estoquePersistido = estoqueRepository.findById(dados.estoqueId()).orElseThrow();
        List<MovimentacaoEstoque> movimentacoes = movimentacaoEstoqueRepository
                .findAllByEstoqueProdutoId(dados.produtoId(), org.springframework.data.domain.PageRequest.of(0, 10))
                .getContent();

        assertEquals(StatusCompra.CANCELADA, compraPersistida.getStatusCompra());
        assertEquals(20, estoquePersistido.getQuantidadeEstoque());
        assertEquals(2, movimentacoes.size());
        assertEquals(1, movimentacoes.stream()
                .filter(m -> m.getTipoDeMovimentacao() == TipoMovimentacao.ENTRADA).count());
        assertEquals(1, movimentacoes.stream()
                .filter(m -> m.getTipoDeMovimentacao() == TipoMovimentacao.MUDANCA).count());
    }

    private CompraRequestDTO criarRequisicao(DadosCompra dados, int quantidade) {
        ItemCompraRequestDTO item = new ItemCompraRequestDTO();
        item.setProdutoId(dados.produtoId());
        item.setQuantidade(quantidade);
        item.setPrecoUnitario(new BigDecimal("12.50"));

        CompraRequestDTO requisicao = new CompraRequestDTO();
        requisicao.setFornecedor(dados.fornecedorId());
        requisicao.setFuncionario(dados.funcionarioId());
        requisicao.setItens(List.of(item));
        return requisicao;
    }

    private DadosCompra criarDadosCompra(int quantidadeInicial) {
        Categoria categoria = new Categoria();
        categoria.setNome("Categoria da compra");
        Categoria categoriaPersistida = categoriaRepository.saveAndFlush(categoria);

        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome("Fornecedor da compra");
        fornecedor.setCnpj("11.111.111/0001-11");
        fornecedor.setStatusFornecedor(StatusFornecedor.ATIVO);
        Fornecedor fornecedorPersistido = fornecedorRepository.saveAndFlush(fornecedor);

        Funcionario funcionario = new Funcionario();
        funcionario.setNome("Funcionário da compra");
        funcionario.setMatricula("MAT-COMPRA");
        funcionario.setCargo("Operador");
        funcionario.setRoleFuncionario(RoleFuncionario.PADRAO);
        funcionario.setStatusFuncionario(StatusFuncionario.ATIVO);
        funcionario.setEmail("compra@estoque.com");
        funcionario.setSenha("senha");
        Funcionario funcionarioPersistido = funcionarioRepository.saveAndFlush(funcionario);

        Produto produto = new Produto();
        produto.setNome("Produto da compra");
        produto.setCategoria(categoriaPersistida);
        Produto produtoPersistido = produtoRepository.saveAndFlush(produto);

        Estoque estoque = new Estoque();
        estoque.setProduto(produtoPersistido);
        estoque.setQuantidadeEstoque(quantidadeInicial);
        produtoPersistido.setEstoque(estoque);
        Estoque estoquePersistido = estoqueRepository.saveAndFlush(estoque);

        return new DadosCompra(
                fornecedorPersistido.getId(),
                funcionarioPersistido.getId(),
                produtoPersistido.getId(),
                estoquePersistido.getId()
        );
    }

    private record DadosCompra(Long fornecedorId, Long funcionarioId, Long produtoId, Long estoqueId) {
    }
}
