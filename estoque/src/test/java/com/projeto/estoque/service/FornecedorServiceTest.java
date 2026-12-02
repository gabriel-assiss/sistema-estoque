package com.projeto.estoque.service;

import com.projeto.estoque.dto.fornecedor.FornecedorResponseDTO;
import com.projeto.estoque.dto.fornecedor.FornecedorSaveRequetDTO;
import com.projeto.estoque.entity.Fornecedor;
import com.projeto.estoque.enums.StatusFornecedor;
import com.projeto.estoque.exception.FornecedorExistenteException;
import com.projeto.estoque.exception.FornecedorNaoEncontradoException;
import com.projeto.estoque.repository.FornecedorRepository;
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
class FornecedorServiceTest {

    @Mock
    private FornecedorRepository fornecedorRepository;

    @InjectMocks
    private FornecedorService fornecedorService;

    private final Pageable pageable = PageRequest.of(0, 10);

    private FornecedorSaveRequetDTO novoFornecedorDto() {
        FornecedorSaveRequetDTO dto = new FornecedorSaveRequetDTO();
        dto.setNome("Distribuidora");
        dto.setCnpj("12.345.678/0001-90");
        return dto;
    }

    @Test
    void deveTransformarDtoEFornecedorEmDtosDeResposta() {
        Fornecedor entidade = fornecedorService.transformarDto(novoFornecedorDto());
        assertEquals("Distribuidora", entidade.getNome());
        assertEquals("12.345.678/0001-90", entidade.getCnpj());
        assertEquals(StatusFornecedor.ATIVO, entidade.getStatusFornecedor());

        entidade.setId(4L);
        FornecedorResponseDTO resposta = fornecedorService.transformarEmResponseDTO(entidade);
        assertEquals(4L, resposta.getId());
        assertEquals("Distribuidora", resposta.getNome());
    }

    @Test
    void deveSalvarFornecedorNovoERejeitarCnpjDuplicado() {
        when(fornecedorRepository.existsByCnpj("12.345.678/0001-90")).thenReturn(false);
        when(fornecedorRepository.save(any(Fornecedor.class))).thenAnswer(invocation -> {
            Fornecedor salvo = invocation.getArgument(0);
            salvo.setId(4L);
            return salvo;
        });

        FornecedorResponseDTO resposta = fornecedorService.salvar(novoFornecedorDto());

        assertEquals(4L, resposta.getId());
        assertEquals("12.345.678/0001-90", resposta.getCnpj());
        verify(fornecedorRepository).save(any(Fornecedor.class));

        when(fornecedorRepository.existsByCnpj("12.345.678/0001-90")).thenReturn(true);
        assertThrows(FornecedorExistenteException.class, () -> fornecedorService.salvar(novoFornecedorDto()));
        verify(fornecedorRepository, times(1)).save(any(Fornecedor.class));
    }

    @Test
    void deveListarFornecedoresEBuscarPorId() {
        Fornecedor fornecedor = new Fornecedor(4L, "Distribuidora", StatusFornecedor.ATIVO);
        fornecedor.setCnpj("12.345.678/0001-90");
        when(fornecedorRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(fornecedor), pageable, 1));
        when(fornecedorRepository.findById(4L)).thenReturn(Optional.of(fornecedor));

        assertEquals(1, fornecedorService.listarTodos(pageable).getNumberOfElements());
        assertEquals("Distribuidora", fornecedorService.buscarPorId(4L).getNome());
        verify(fornecedorRepository).findAll(pageable);
    }

    @Test
    void deveLancarExcecaoAoBuscarFornecedorInexistente() {
        when(fornecedorRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(FornecedorNaoEncontradoException.class, () -> fornecedorService.buscarPorId(404L));
    }

    @Test
    void deveAtivarInativarEAtualizarNome() {
        Fornecedor fornecedor = new Fornecedor(4L, "Distribuidora", StatusFornecedor.ATIVO);
        when(fornecedorRepository.findById(4L)).thenReturn(Optional.of(fornecedor));
        when(fornecedorRepository.save(any(Fornecedor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(StatusFornecedor.INATIVO, fornecedorService.inativarFornecedor(4L).getStatusFornecedor());
        assertEquals(StatusFornecedor.ATIVO, fornecedorService.ativarFornecedor(4L).getStatusFornecedor());
        assertEquals("Distribuidora Sul", fornecedorService.atualizaNome(4L, "Distribuidora Sul").getNome());
        verify(fornecedorRepository, times(3)).save(fornecedor);
    }

    @Test
    void deveRejeitarAlteracoesDeFornecedorInexistente() {
        when(fornecedorRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(FornecedorNaoEncontradoException.class, () -> fornecedorService.inativarFornecedor(404L));
        assertThrows(FornecedorNaoEncontradoException.class, () -> fornecedorService.ativarFornecedor(404L));
        assertThrows(FornecedorNaoEncontradoException.class, () -> fornecedorService.atualizaNome(404L, "Novo"));
        verify(fornecedorRepository, never()).save(any());
    }
}
