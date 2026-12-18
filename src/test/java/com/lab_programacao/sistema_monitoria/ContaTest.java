package com.lab_programacao.sistema_monitoria;

import com.lab_programacao.sistema_monitoria.repository.UsuarioRepository;
import com.lab_programacao.sistema_monitoria.security.UsuarioAutenticado;
import com.lab_programacao.sistema_monitoria.service.UsuarioService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:conta", "app.email.remetente=monitoria@example.org"})
@AutoConfigureMockMvc
class ContaTest {
    @Autowired MockMvc mvc;
    @Autowired UsuarioService usuarios;
    @Autowired UsuarioRepository repository;
    @MockitoBean JavaMailSender mail;

    @Test void recuperacaoUsaCodigoUmaVezERevogaSessao() throws Exception {
        String email = UUID.randomUUID() + "@example.org";
        var conta = usuarios.cadastrar("Aluno", email, "senha-antiga-123");
        String pedido = "{\"email\":\"" + email + "\"}";
        mvc.perform(post("/api/auth/recuperar-senha").with(csrf()).contentType(APPLICATION_JSON).content(pedido))
                .andExpect(status().isAccepted()).andExpect(content().string(""));
        var mensagem = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail, timeout(5000)).send(mensagem.capture());
        assertThat(mensagem.getValue().getTo()).containsExactly(email);
        String token = mensagem.getValue().getText().split("\n")[1];
        String dados = "{\"token\":\"" + token + "\",\"novaSenha\":\"nova-senha-456\"}";
        mvc.perform(post("/api/auth/redefinir-senha").with(csrf()).contentType(APPLICATION_JSON).content(dados))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/auth/redefinir-senha").with(csrf()).contentType(APPLICATION_JSON).content(dados))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/auth/me").with(user(new UsuarioAutenticado(conta)))).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").with(csrf()).param("email", email).param("senha", "nova-senha-456"))
                .andExpect(status().isNoContent());
    }

    @Test void editarPerfilETrocarSenhaExigemCredenciais() throws Exception {
        String email = UUID.randomUUID() + "@example.org";
        var conta = usuarios.cadastrar("Aluno", email, "senha-antiga-123");
        var principal = new UsuarioAutenticado(conta);
        String perfil = "{\"nome\":\"Maria\",\"email\":\"" + email + "\"}";
        mvc.perform(put("/api/auth/me").with(user(principal)).with(csrf()).contentType(APPLICATION_JSON).content(perfil))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Maria"));
        mvc.perform(put("/api/auth/me").with(user(principal)).with(csrf()).contentType(APPLICATION_JSON)
                .content(perfil.replace(email, "outra@example.org"))).andExpect(status().isForbidden());
        String dados = "{\"senhaAtual\":\"senha-antiga-123\",\"novaSenha\":\"nova-senha-456\"}";
        mvc.perform(put("/api/auth/senha").with(user(principal)).with(csrf()).contentType(APPLICATION_JSON)
                .content(dados.replace("antiga", "errada"))).andExpect(status().isForbidden());
        mvc.perform(put("/api/auth/senha").with(user(principal)).with(csrf()).contentType(APPLICATION_JSON)
                .content(dados)).andExpect(status().isNoContent());
        assertThat(repository.findByEmail(email).orElseThrow().getSenhaHash()).isNotEqualTo(conta.getSenhaHash());
    }
}
