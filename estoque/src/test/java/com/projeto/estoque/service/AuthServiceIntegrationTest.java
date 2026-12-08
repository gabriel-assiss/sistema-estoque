package com.projeto.estoque.service;

import com.projeto.estoque.dto.funcionario.FuncionarioLoginResponseDTO;
import com.projeto.estoque.dto.funcionario.LoginFuncionarioDTO;
import com.projeto.estoque.entity.Funcionario;
import com.projeto.estoque.enums.RoleFuncionario;
import com.projeto.estoque.enums.StatusFuncionario;
import com.projeto.estoque.repository.FuncionarioRepository;
import com.projeto.estoque.security.JwtService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class AuthServiceIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void deveAutenticarFuncionarioPersistidoEEmitirTokenValido() {
        Funcionario funcionario = criarFuncionario("auth.sucesso@estoque.com", "MAT-AUTH-1");

        LoginFuncionarioDTO login = new LoginFuncionarioDTO();
        login.setEmail(funcionario.getEmail());
        login.setSenha("senha-de-integracao");

        FuncionarioLoginResponseDTO resposta = authService.autenticar(login);

        assertEquals(funcionario.getId(), resposta.getId());
        assertEquals(funcionario.getEmail(), resposta.getEmail());
        assertEquals(funcionario.getNome(), resposta.getNome());
        assertEquals(RoleFuncionario.PADRAO.name(), resposta.getRole());
        assertNotNull(resposta.getToken());
        assertEquals(funcionario.getEmail(), jwtService.extrairEmail(resposta.getToken()));

        entityManager.flush();
        entityManager.clear();
        Funcionario persistido = funcionarioRepository.findById(funcionario.getId()).orElseThrow();
        assertEquals(funcionario.getEmail(), persistido.getEmail());
        assertEquals(RoleFuncionario.PADRAO, persistido.getRoleFuncionario());
    }

    @Test
    void deveRejeitarSenhaIncorretaUsandoAutenticacaoReal() {
        Funcionario funcionario = criarFuncionario("auth.falha@estoque.com", "MAT-AUTH-2");

        LoginFuncionarioDTO login = new LoginFuncionarioDTO();
        login.setEmail(funcionario.getEmail());
        login.setSenha("senha-incorreta");

        assertThrows(BadCredentialsException.class, () -> authService.autenticar(login));
    }

    private Funcionario criarFuncionario(String email, String matricula) {
        Funcionario funcionario = new Funcionario();
        funcionario.setNome("Funcionário de integração");
        funcionario.setMatricula(matricula);
        funcionario.setCargo("Analista");
        funcionario.setRoleFuncionario(RoleFuncionario.PADRAO);
        funcionario.setStatusFuncionario(StatusFuncionario.ATIVO);
        funcionario.setEmail(email);
        funcionario.setSenha(passwordEncoder.encode("senha-de-integracao"));
        return funcionarioRepository.saveAndFlush(funcionario);
    }
}
