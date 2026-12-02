package com.projeto.estoque.service;

import com.projeto.estoque.dto.funcionario.FuncionarioResponseDTO;
import com.projeto.estoque.dto.funcionario.FuncionarioSaveRequetDTO;
import com.projeto.estoque.entity.Funcionario;
import com.projeto.estoque.enums.RoleFuncionario;
import com.projeto.estoque.enums.StatusFuncionario;
import com.projeto.estoque.exception.FuncionarioExistenteException;
import com.projeto.estoque.exception.FuncionarioNaoEncontradoException;
import com.projeto.estoque.repository.FuncionarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FuncionarioServiceTest {

    @Mock
    private FuncionarioRepository funcionarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private FuncionarioService funcionarioService;

    private final Pageable pageable = PageRequest.of(0, 10);

    private FuncionarioSaveRequetDTO novoFuncionarioDto() {
        FuncionarioSaveRequetDTO dto = new FuncionarioSaveRequetDTO();
        dto.setNome("Maria");
        dto.setCargo("Analista");
        dto.setEmail("maria@estoque.com");
        dto.setMatricula("MAT10");
        dto.setSenha("senha");
        dto.setRole(RoleFuncionario.ADMIN);
        return dto;
    }

    @Test
    void deveMapearFuncionarioCodificandoSenhaEUsandoPerfilPadrao() {
        when(passwordEncoder.encode("senha")).thenReturn("hash");

        Funcionario funcionario = funcionarioService.transformarEmDTO(novoFuncionarioDto());

        assertEquals("Maria", funcionario.getNome());
        assertEquals("Analista", funcionario.getCargo());
        assertEquals("maria@estoque.com", funcionario.getEmail());
        assertEquals("MAT10", funcionario.getMatricula());
        assertEquals("hash", funcionario.getSenha());
        assertEquals(StatusFuncionario.ATIVO, funcionario.getStatusFuncionario());
        assertEquals(RoleFuncionario.PADRAO, funcionario.getRoleFuncionario());
        verify(passwordEncoder).encode("senha");
    }

    @Test
    void deveConverterFuncionarioParaResponseSemExporSenha() {
        Funcionario funcionario = new Funcionario(
                10L, "Maria", "MAT10", "Analista", RoleFuncionario.PADRAO,
                "maria@estoque.com", "hash"
        );
        funcionario.setStatusFuncionario(StatusFuncionario.ATIVO);

        FuncionarioResponseDTO resposta = funcionarioService.transformarEmResponseDTO(funcionario);

        assertEquals(10L, resposta.getId());
        assertEquals("Maria", resposta.getNome());
        assertEquals("maria@estoque.com", resposta.getEmail());
        assertEquals(StatusFuncionario.ATIVO, resposta.getStatusFuncionario());
        assertFalse(List.of(resposta.getClass().getDeclaredFields()).stream()
                .anyMatch(field -> field.getName().equalsIgnoreCase("senha")));
    }

    @Test
    void deveSalvarFuncionarioCodificadoERejeitarMatriculaDuplicada() {
        when(passwordEncoder.encode("senha")).thenReturn("hash");
        when(funcionarioRepository.existsByMatricula("MAT10")).thenReturn(false);
        when(funcionarioRepository.save(any(Funcionario.class))).thenAnswer(invocation -> {
            Funcionario salvo = invocation.getArgument(0);
            salvo.setId(11L);
            return salvo;
        });

        FuncionarioResponseDTO resposta = funcionarioService.salvar(novoFuncionarioDto());

        assertEquals(11L, resposta.getId());
        assertEquals("Maria", resposta.getNome());
        assertEquals("hash", captureSavedPassword());
        verify(funcionarioRepository).save(any(Funcionario.class));

        when(funcionarioRepository.existsByMatricula("MAT10")).thenReturn(true);
        assertThrows(FuncionarioExistenteException.class, () -> funcionarioService.salvar(novoFuncionarioDto()));
        verify(funcionarioRepository, times(1)).save(any(Funcionario.class));
    }

    private String captureSavedPassword() {
        org.mockito.ArgumentCaptor<Funcionario> captor = org.mockito.ArgumentCaptor.forClass(Funcionario.class);
        verify(funcionarioRepository).save(captor.capture());
        return captor.getValue().getSenha();
    }

    @Test
    void deveListarFuncionariosEBuscarPorId() {
        Funcionario funcionario = new Funcionario(
                10L, "Maria", "MAT10", "Analista", RoleFuncionario.PADRAO,
                "maria@estoque.com", "hash"
        );
        funcionario.setStatusFuncionario(StatusFuncionario.ATIVO);
        Page<Funcionario> pagina = new PageImpl<>(List.of(funcionario), pageable, 1);
        when(funcionarioRepository.findAll(pageable)).thenReturn(pagina);
        when(funcionarioRepository.findById(10L)).thenReturn(Optional.of(funcionario));

        assertEquals(10L, funcionarioService.listarTodos(pageable).getContent().get(0).getId());
        assertEquals("Maria", funcionarioService.buscarPorId(10L).getNome());
        verify(funcionarioRepository).findAll(pageable);
    }

    @Test
    void deveLancarExcecaoAoBuscarFuncionarioInexistente() {
        when(funcionarioRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(FuncionarioNaoEncontradoException.class, () -> funcionarioService.buscarPorId(404L));
    }

    @Test
    void deveAtivarInativarEAtualizarNome() {
        Funcionario funcionario = new Funcionario(
                10L, "Maria", "MAT10", "Analista", RoleFuncionario.PADRAO,
                "maria@estoque.com", "hash"
        );
        when(funcionarioRepository.findById(10L)).thenReturn(Optional.of(funcionario));
        when(funcionarioRepository.save(any(Funcionario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(StatusFuncionario.INATIVO, funcionarioService.inativarFuncionario(10L).getStatusFuncionario());
        assertEquals(StatusFuncionario.ATIVO, funcionarioService.ativarFuncionario(10L).getStatusFuncionario());
        assertEquals("Maria Silva", funcionarioService.atualizaNome(10L, "Maria Silva").getNome());
        verify(funcionarioRepository, times(3)).save(funcionario);
    }

    @Test
    void deveRejeitarAlteracoesDeFuncionarioInexistente() {
        when(funcionarioRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(FuncionarioNaoEncontradoException.class, () -> funcionarioService.inativarFuncionario(404L));
        assertThrows(FuncionarioNaoEncontradoException.class, () -> funcionarioService.ativarFuncionario(404L));
        assertThrows(FuncionarioNaoEncontradoException.class, () -> funcionarioService.atualizaNome(404L, "Novo"));
        verify(funcionarioRepository, never()).save(any());
    }
}
