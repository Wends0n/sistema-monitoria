package com.lab_programacao.sistema_monitoria.service;

import com.lab_programacao.sistema_monitoria.exception.RegraNegocioException;
import com.lab_programacao.sistema_monitoria.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecuperacaoSenhaService {
    private static final Logger LOG = LoggerFactory.getLogger(RecuperacaoSenhaService.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UsuarioRepository repository;
    private final UsuarioService usuarios;
    private final ObjectProvider<JavaMailSender> mail;
    private final String remetente;

    public RecuperacaoSenhaService(UsuarioRepository repository, UsuarioService usuarios,
            ObjectProvider<JavaMailSender> mail, @Value("${app.email.remetente:}") String remetente) {
        this.repository = repository;
        this.usuarios = usuarios;
        this.mail = mail;
        this.remetente = remetente;
    }

    public boolean disponivel() {
        return mail.getIfAvailable() != null && !remetente.isBlank();
    }

    @Async
    @Transactional
    public void solicitar(String email) {
        var usuario = repository.findByEmail(email.strip().toLowerCase(Locale.ROOT)).orElse(null);
        if (usuario == null) return;
        Instant agora = Instant.now();
        if (usuario.emIntervaloRecuperacao(agora)) return;
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = HexFormat.of().formatHex(bytes);
        usuario.iniciarRecuperacao(hash(token), agora.plusSeconds(900));
        var mensagem = new SimpleMailMessage();
        mensagem.setTo(usuario.getEmail());
        mensagem.setFrom(remetente);
        mensagem.setSubject("Sistema de Monitoria – Recuperação de senha");
        mensagem.setText("Código de uso único válido por 15 minutos:\n" + token
                + "\nSe você não solicitou a troca, ignore esta mensagem.");
        try {
            repository.flush();
            mail.getObject().send(mensagem);
        } catch (MailException e) {
            LOG.warn("Falha ao enviar mensagem de recuperação");
            throw new IllegalStateException("Serviço de e-mail indisponível");
        }
    }

    @Transactional
    public void redefinir(String token, String novaSenha) {
        var usuario = repository.findByRecuperacaoHashAndRecuperacaoExpiraAfter(hash(token), Instant.now())
                .orElseThrow(() -> new RegraNegocioException("Código inválido ou expirado"));
        usuarios.redefinirSenha(usuario, novaSenha);
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
