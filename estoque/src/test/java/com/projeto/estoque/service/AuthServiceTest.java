package com.projeto.estoque.service;

import com.projeto.estoque.dto.funcionario.FuncionarioLoginResponseDTO;
import com.projeto.estoque.dto.funcionario.LoginFuncionarioDTO;
import com.projeto.estoque.entity.Funcionario;
import com.projeto.estoque.enums.RoleFuncionario;
import com.projeto.estoque.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void deveAutenticarEMapearDadosDoFuncionarioParaResposta() {
        LoginFuncionarioDTO login = new LoginFuncionarioDTO();
        login.setEmail("funcionario@estoque.com");
        login.setSenha("senha");
        Funcionario funcionario = new Funcionario(
                7L, "Ana", "MAT7", "Gerente", RoleFuncionario.ADMIN,
                "funcionario@estoque.com", "hash"
        );
        Authentication autenticado = mock(Authentication.class);
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(autenticado);
        when(autenticado.getPrincipal()).thenReturn(funcionario);
        when(jwtService.gerarToken(funcionario)).thenReturn("jwt-token");

        FuncionarioLoginResponseDTO resposta = authService.autenticar(login);

        assertEquals(7L, resposta.getId());
        assertEquals("Ana", resposta.getNome());
        assertEquals("funcionario@estoque.com", resposta.getEmail());
        assertEquals("ADMIN", resposta.getRole());
        assertEquals("jwt-token", resposta.getToken());
        verify(authenticationManager).authenticate(any(Authentication.class));
        verify(jwtService).gerarToken(funcionario);
    }

    @Test
    void devePropagarFalhaDaAutenticacaoSemGerarToken() {
        LoginFuncionarioDTO login = new LoginFuncionarioDTO();
        login.setEmail("invalido@estoque.com");
        login.setSenha("senha-incorreta");
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Credenciais inválidas"));

        assertThrows(BadCredentialsException.class, () -> authService.autenticar(login));

        verifyNoInteractions(jwtService);
    }
}
