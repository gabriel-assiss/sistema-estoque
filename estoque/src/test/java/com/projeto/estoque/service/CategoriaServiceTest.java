package com.projeto.estoque.service;

import com.projeto.estoque.dto.categoria.CategoriaResponseDTO;
import com.projeto.estoque.dto.categoria.CategoriaSaveRequetDTO;
import com.projeto.estoque.entity.Categoria;
import com.projeto.estoque.enums.StatusCategoria;
import com.projeto.estoque.exception.CategoriaNaoEncontradoException;
import com.projeto.estoque.repository.CategoriaRepository;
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
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    private final Pageable pageable = PageRequest.of(0, 10);

    @Test
    void deveTransformarDtoEmCategoriaAtiva() {
        Categoria categoria = categoriaService.transformarDTO(new CategoriaSaveRequetDTO("Eletrônicos"));

        assertEquals("Eletrônicos", categoria.getNome());
        assertEquals(StatusCategoria.ATIVO, categoria.getStatusCategoria());
    }

    @Test
    void deveTransformarCategoriaEmResponseDto() {
        CategoriaResponseDTO resposta = categoriaService.transformarEmResponseDTO(
                new Categoria(3L, "Casa", StatusCategoria.ATIVO)
        );

        assertEquals(3L, resposta.getId());
        assertEquals("Casa", resposta.getNome());
        assertEquals(StatusCategoria.ATIVO, resposta.getStatusCategoria());
    }

    @Test
    void deveSalvarCategoriaNovaERejeitarNomeExistente() {
        CategoriaSaveRequetDTO dto = new CategoriaSaveRequetDTO("Papelaria");
        when(categoriaRepository.existsByNome("Papelaria")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(invocation -> {
            Categoria salvo = invocation.getArgument(0);
            salvo.setId(8L);
            return salvo;
        });

        CategoriaResponseDTO resposta = categoriaService.salvar(dto);

        assertEquals(8L, resposta.getId());
        assertEquals("Papelaria", resposta.getNome());
        assertEquals(StatusCategoria.ATIVO, resposta.getStatusCategoria());
        verify(categoriaRepository).save(any(Categoria.class));

        when(categoriaRepository.existsByNome("Papelaria")).thenReturn(true);
        assertThrows(CategoriaNaoEncontradoException.class, () -> categoriaService.salvar(dto));
        verify(categoriaRepository, times(1)).save(any(Categoria.class));
    }

    @Test
    void deveListarTodasEFiltrarPorStatus() {
        Page<Categoria> pagina = new PageImpl<>(List.of(
                new Categoria(1L, "Ativa", StatusCategoria.ATIVO)
        ), pageable, 1);
        when(categoriaRepository.findAll(pageable)).thenReturn(pagina);
        when(categoriaRepository.findAllByStatusCategoria(pageable, StatusCategoria.ATIVO)).thenReturn(pagina);
        when(categoriaRepository.findAllByStatusCategoria(pageable, StatusCategoria.INATIVO))
                .thenReturn(Page.empty(pageable));

        assertEquals("Ativa", categoriaService.listarTodos(pageable).getContent().get(0).getNome());
        assertEquals(StatusCategoria.ATIVO,
                categoriaService.buscarCategoriasAtivas(pageable).getContent().get(0).getStatusCategoria());
        assertTrue(categoriaService.buscarCategoriasInativas(pageable).isEmpty());
        verify(categoriaRepository).findAll(pageable);
        verify(categoriaRepository).findAllByStatusCategoria(pageable, StatusCategoria.ATIVO);
        verify(categoriaRepository).findAllByStatusCategoria(pageable, StatusCategoria.INATIVO);
    }

    @Test
    void deveBuscarPorIdEInformarQuandoNaoEncontrada() {
        Categoria categoria = new Categoria(5L, "Limpeza", StatusCategoria.ATIVO);
        when(categoriaRepository.findById(5L)).thenReturn(Optional.of(categoria));
        when(categoriaRepository.findById(6L)).thenReturn(Optional.empty());

        assertEquals(5L, categoriaService.buscarPorId(5L).getId());
        assertThrows(CategoriaNaoEncontradoException.class, () -> categoriaService.buscarPorId(6L));
    }

    @Test
    void deveAtualizarCategoriaERejeitarIdInexistente() {
        Categoria existente = new Categoria(5L, "Antiga", StatusCategoria.INATIVO);
        when(categoriaRepository.findById(5L)).thenReturn(Optional.of(existente));
        when(categoriaRepository.findById(9L)).thenReturn(Optional.empty());
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategoriaResponseDTO resposta = categoriaService.atualizar(
                5L, new Categoria(10L, "Nova", StatusCategoria.ATIVO)
        );

        assertEquals("Nova", resposta.getNome());
        assertEquals(StatusCategoria.ATIVO, resposta.getStatusCategoria());
        assertThrows(CategoriaNaoEncontradoException.class, () ->
                categoriaService.atualizar(9L, new Categoria()));
    }

    @Test
    void deveDeletarCategoriaEncontradaERejeitarIdInexistente() {
        Categoria categoria = new Categoria(5L, "Excluir", StatusCategoria.ATIVO);
        when(categoriaRepository.findById(5L)).thenReturn(Optional.of(categoria));
        when(categoriaRepository.findById(9L)).thenReturn(Optional.empty());

        categoriaService.deletarPorId(5L);

        verify(categoriaRepository).delete(categoria);
        assertThrows(CategoriaNaoEncontradoException.class, () -> categoriaService.deletarPorId(9L));
    }
}
