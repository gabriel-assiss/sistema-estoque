package com.projeto.estoque.service;

import com.projeto.estoque.dto.funcionario.FuncionarioResponseDTO;
import com.projeto.estoque.dto.funcionario.FuncionarioSaveRequetDTO;
import com.projeto.estoque.entity.Funcionario;
import com.projeto.estoque.enums.RoleFuncionario;
import com.projeto.estoque.enums.StatusFuncionario;
import com.projeto.estoque.exception.FuncionarioExistenteException;
import com.projeto.estoque.repository.FuncionarioRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class FuncionarioServiceIntegrationTest {

    @Autowired
    private FuncionarioService funcionarioService;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    @Test
    void devePersistirFuncionarioComSenhaCodificadaEAlteracoes() {
        FuncionarioSaveRequetDTO requisicao = novoFuncionario("MAT-FUNC-1");
        long registrosAntes = funcionarioRepository.count();

        FuncionarioResponseDTO criado = funcionarioService.salvar(requisicao);

        assertNotNull(criado.getId());
        assertEquals(RoleFuncionario.PADRAO, funcionarioRepository.findById(criado.getId())
                .orElseThrow().getRoleFuncionario());
        assertEquals(StatusFuncionario.INATIVO,
                funcionarioService.inativarFuncionario(criado.getId()).getStatusFuncionario());
        assertEquals("Funcionário atualizado",
                funcionarioService.atualizaNome(criado.getId(), "Funcionário atualizado").getNome());
        assertEquals(StatusFuncionario.ATIVO,
                funcionarioService.ativarFuncionario(criado.getId()).getStatusFuncionario());

        entityManager.flush();
        entityManager.clear();
        Funcionario persistido = funcionarioRepository.findById(criado.getId()).orElseThrow();

        assertEquals("Funcionário atualizado", persistido.getNome());
        assertEquals(StatusFuncionario.ATIVO, persistido.getStatusFuncionario());
        assertEquals(RoleFuncionario.PADRAO, persistido.getRoleFuncionario());
        assertNotEquals(requisicao.getSenha(), persistido.getSenha());
        assertTrue(passwordEncoder.matches(requisicao.getSenha(), persistido.getSenha()));
        assertEquals(registrosAntes + 1, funcionarioRepository.count());
    }

    @Test
    void deveRejeitarMatriculaDuplicadaSemInserirOutroFuncionario() {
        funcionarioService.salvar(novoFuncionario("MAT-FUNC-DUP"));
        long registrosAntes = funcionarioRepository.count();

        assertThrows(FuncionarioExistenteException.class,
                () -> funcionarioService.salvar(novoFuncionario("MAT-FUNC-DUP")));

        assertEquals(registrosAntes, funcionarioRepository.count());
    }

    private FuncionarioSaveRequetDTO novoFuncionario(String matricula) {
        FuncionarioSaveRequetDTO requisicao = new FuncionarioSaveRequetDTO();
        requisicao.setNome("Funcionário de integração");
        requisicao.setCargo("Analista");
        requisicao.setEmail("funcionario@estoque.com");
        requisicao.setMatricula(matricula);
        requisicao.setSenha("senha-de-integracao");
        requisicao.setRole(RoleFuncionario.ADMIN);
        return requisicao;
    }
}
