package com.projeto.estoque.service;

import com.projeto.estoque.dto.fornecedor.FornecedorResponseDTO;
import com.projeto.estoque.dto.fornecedor.FornecedorSaveRequetDTO;
import com.projeto.estoque.entity.Fornecedor;
import com.projeto.estoque.enums.StatusFornecedor;
import com.projeto.estoque.exception.FornecedorExistenteException;
import com.projeto.estoque.repository.FornecedorRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class FornecedorServiceIntegrationTest {

    @Autowired
    private FornecedorService fornecedorService;

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void devePersistirFornecedorEAtualizacoesDeStatusENome() {
        FornecedorSaveRequetDTO requisicao = novoFornecedor("22.222.222/0001-22");
        long registrosAntes = fornecedorRepository.count();

        FornecedorResponseDTO criado = fornecedorService.salvar(requisicao);

        assertNotNull(criado.getId());
        assertEquals(StatusFornecedor.ATIVO, criado.getStatusFornecedor());
        assertEquals(StatusFornecedor.INATIVO,
                fornecedorService.inativarFornecedor(criado.getId()).getStatusFornecedor());
        assertEquals("Fornecedor atualizado",
                fornecedorService.atualizaNome(criado.getId(), "Fornecedor atualizado").getNome());
        assertEquals(StatusFornecedor.ATIVO,
                fornecedorService.ativarFornecedor(criado.getId()).getStatusFornecedor());

        entityManager.flush();
        entityManager.clear();
        Fornecedor persistido = fornecedorRepository.findById(criado.getId()).orElseThrow();

        assertEquals("Fornecedor atualizado", persistido.getNome());
        assertEquals("22.222.222/0001-22", persistido.getCnpj());
        assertEquals(StatusFornecedor.ATIVO, persistido.getStatusFornecedor());
        assertEquals(registrosAntes + 1, fornecedorRepository.count());
    }

    @Test
    void deveRejeitarCnpjDuplicadoSemInserirOutroFornecedor() {
        fornecedorService.salvar(novoFornecedor("33.333.333/0001-33"));
        long registrosAntes = fornecedorRepository.count();

        assertThrows(FornecedorExistenteException.class,
                () -> fornecedorService.salvar(novoFornecedor("33.333.333/0001-33")));

        assertEquals(registrosAntes, fornecedorRepository.count());
    }

    private FornecedorSaveRequetDTO novoFornecedor(String cnpj) {
        FornecedorSaveRequetDTO requisicao = new FornecedorSaveRequetDTO();
        requisicao.setNome("Fornecedor de integração");
        requisicao.setCnpj(cnpj);
        return requisicao;
    }
}
