package com.projeto.estoque.service;

import com.projeto.estoque.dto.categoria.CategoriaResponseDTO;
import com.projeto.estoque.dto.categoria.CategoriaSaveRequetDTO;
import com.projeto.estoque.entity.Categoria;
import com.projeto.estoque.enums.StatusCategoria;
import com.projeto.estoque.exception.CategoriaNaoEncontradoException;
import com.projeto.estoque.repository.CategoriaRepository;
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
class CategoriaServiceIntegrationTest {

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void devePersistirCategoriaCriadaEAtualizada() {
        long registrosAntes = categoriaRepository.count();
        CategoriaResponseDTO criada = categoriaService.salvar(
                new CategoriaSaveRequetDTO("Categoria integração")
        );

        assertNotNull(criada.getId());
        assertEquals("Categoria integração", criada.getNome());
        assertEquals(StatusCategoria.ATIVO, criada.getStatusCategoria());

        Categoria atualizacao = new Categoria();
        atualizacao.setNome("Categoria atualizada");
        atualizacao.setStatusCategoria(StatusCategoria.INATIVO);
        CategoriaResponseDTO atualizada = categoriaService.atualizar(criada.getId(), atualizacao);

        assertEquals("Categoria atualizada", atualizada.getNome());
        assertEquals(StatusCategoria.INATIVO, atualizada.getStatusCategoria());

        entityManager.flush();
        entityManager.clear();
        Categoria persistida = categoriaRepository.findById(criada.getId()).orElseThrow();
        assertEquals("Categoria atualizada", persistida.getNome());
        assertEquals(StatusCategoria.INATIVO, persistida.getStatusCategoria());
        assertEquals(registrosAntes + 1, categoriaRepository.count());
    }

    @Test
    void deveRejeitarNomeDuplicadoSemCriarOutroRegistro() {
        categoriaService.salvar(new CategoriaSaveRequetDTO("Categoria duplicada"));
        long registrosAntes = categoriaRepository.count();

        assertThrows(CategoriaNaoEncontradoException.class,
                () -> categoriaService.salvar(new CategoriaSaveRequetDTO("Categoria duplicada")));

        assertEquals(registrosAntes, categoriaRepository.count());
    }
}
