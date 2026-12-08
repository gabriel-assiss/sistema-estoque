package com.projeto.estoque.service;

import com.projeto.estoque.entity.Categoria;
import com.projeto.estoque.entity.Estoque;
import com.projeto.estoque.entity.Funcionario;
import com.projeto.estoque.entity.MovimentacaoEstoque;
import com.projeto.estoque.entity.Produto;
import com.projeto.estoque.enums.RoleFuncionario;
import com.projeto.estoque.enums.StatusFuncionario;
import com.projeto.estoque.enums.TipoMovimentacao;
import com.projeto.estoque.repository.CategoriaRepository;
import com.projeto.estoque.repository.EstoqueRepository;
import com.projeto.estoque.repository.FuncionarioRepository;
import com.projeto.estoque.repository.MovimentacaoEstoqueRepository;
import com.projeto.estoque.repository.ProdutoRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class MovimentacaoEstoqueServiceIntegrationTest {

    @Autowired
    private MovimentacaoEstoqueService movimentacaoEstoqueService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private EstoqueRepository estoqueRepository;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void deveConsultarMovimentacoesPorFuncionarioProdutoECombinacao() {
        Funcionario funcionarioA = criarFuncionario("mov-a@estoque.com", "MAT-MOV-A");
        Funcionario funcionarioB = criarFuncionario("mov-b@estoque.com", "MAT-MOV-B");
        Produto produtoA = criarProduto("Produto movimento A");
        Produto produtoB = criarProduto("Produto movimento B");

        MovimentacaoEstoque primeira = criarMovimentacao(produtoA, funcionarioA, 4);
        MovimentacaoEstoque segunda = criarMovimentacao(produtoB, funcionarioA, 7);
        criarMovimentacao(produtoA, funcionarioB, 2);

        entityManager.flush();
        entityManager.clear();

        PageRequest pageable = PageRequest.of(0, 10);
        Page<MovimentacaoEstoque> porFuncionario =
                movimentacaoEstoqueService.movimentacaoPorFuncionario(funcionarioA.getId(), pageable);
        Page<MovimentacaoEstoque> porProduto =
                movimentacaoEstoqueService.movimentacaoPorProduto(produtoA.getId(), pageable);
        Page<MovimentacaoEstoque> combinadas =
                movimentacaoEstoqueService.movimentacaoPorFuncionarioEProduto(
                        produtoA.getId(), funcionarioA.getId(), pageable);

        assertEquals(2, porFuncionario.getTotalElements());
        assertEquals(2, porProduto.getTotalElements());
        assertEquals(1, combinadas.getTotalElements());
        assertEquals(List.of(primeira.getId(), segunda.getId()),
                porFuncionario.getContent().stream().map(MovimentacaoEstoque::getId).sorted().toList());
        assertEquals(primeira.getId(), combinadas.getContent().get(0).getId());
        assertEquals(4, combinadas.getContent().get(0).getQuantidade());
    }

    private Funcionario criarFuncionario(String email, String matricula) {
        Funcionario funcionario = new Funcionario();
        funcionario.setNome("Funcionário " + matricula);
        funcionario.setMatricula(matricula);
        funcionario.setCargo("Operador");
        funcionario.setRoleFuncionario(RoleFuncionario.PADRAO);
        funcionario.setStatusFuncionario(StatusFuncionario.ATIVO);
        funcionario.setEmail(email);
        funcionario.setSenha("senha");
        return funcionarioRepository.saveAndFlush(funcionario);
    }

    private Produto criarProduto(String nome) {
        Categoria categoria = new Categoria();
        categoria.setNome("Categoria " + nome);
        Categoria categoriaPersistida = categoriaRepository.saveAndFlush(categoria);

        Produto produto = new Produto();
        produto.setNome(nome);
        produto.setCategoria(categoriaPersistida);
        Produto produtoPersistido = produtoRepository.saveAndFlush(produto);

        Estoque estoque = new Estoque();
        estoque.setProduto(produtoPersistido);
        estoque.setQuantidadeEstoque(10);
        produtoPersistido.setEstoque(estoque);
        estoqueRepository.saveAndFlush(estoque);
        return produtoPersistido;
    }

    private MovimentacaoEstoque criarMovimentacao(Produto produto, Funcionario funcionario, int quantidade) {
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setEstoque(produto.getEstoque());
        movimentacao.setFuncionario(funcionario);
        movimentacao.setData(LocalDate.now());
        movimentacao.setTipoDeMovimentacao(TipoMovimentacao.ENTRADA);
        movimentacao.setQuantidade(quantidade);
        return movimentacaoEstoqueRepository.saveAndFlush(movimentacao);
    }
}
