package com.lab_programacao.sistema_monitoria.service;

import com.lab_programacao.sistema_monitoria.entity.Usuario;
import com.lab_programacao.sistema_monitoria.exception.*;
import com.lab_programacao.sistema_monitoria.repository.UsuarioRepository;
import jakarta.validation.Validator;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
public class UsuarioService {
    private final UsuarioRepository repository;
    private final Validator validator;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, Validator validator, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.validator = validator;
        this.passwordEncoder = passwordEncoder;
    }

    private record Email(@jakarta.validation.constraints.Email String valor) {}

    @Transactional
    public Usuario cadastrar(String nome, String email, String senha) {
        nome = Validacao.texto(nome, "Nome");
        email = Validacao.texto(email, "E-mail").toLowerCase(Locale.ROOT);
        if (!validator.validate(new Email(email)).isEmpty()) throw new RegraNegocioException("E-mail inválido");
        validarSenha(senha);
        if (repository.existsByEmail(email)) throw new ConflitoException("E-mail já cadastrado");
        Usuario usuario = new Usuario(nome, email);
        usuario.definirSenhaHash(passwordEncoder.encode(senha));
        return repository.save(usuario);
    }

    @Transactional
    public Usuario cadastrarAdministradorBootstrap(String nome, String login, String senha) {
        nome = Validacao.texto(nome, "Nome");
        login = Validacao.texto(login, "Login").toLowerCase(Locale.ROOT);
        if (senha == null || senha.isBlank()
                || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegraNegocioException("Senha do administrador é obrigatória e deve ter no máximo 72 bytes UTF-8");
        }
        if (repository.existsByEmail(login)) throw new ConflitoException("Login já cadastrado");
        Usuario usuario = new Usuario(nome, login);
        usuario.definirSenhaHash(passwordEncoder.encode(senha));
        return repository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return repository.findById(Validacao.id(id))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        String normalizado = Validacao.texto(email, "E-mail").toLowerCase(Locale.ROOT);
        return repository.findByEmail(normalizado)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado com este e-mail"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<Usuario> listar() { return repository.findAll(); }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Usuario habilitarProfessor(Long id) {
        Usuario usuario = buscarPorId(id);
        usuario.habilitarProfessor();
        return repository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario exigirProfessorHabilitado(Long id) {
        Usuario usuario = buscarPorId(id);
        if (!usuario.isProfessorHabilitado()) throw new AcessoNegadoException("Conta não habilitada como professor");
        return usuario;
    }

    private void validarSenha(String senha) {
        if (senha == null || senha.isBlank() || senha.length() < 12
                || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegraNegocioException("Senha deve ter pelo menos 12 caracteres e no máximo 72 bytes UTF-8");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Usuario desabilitarProfessor(Long id) {
        Usuario usuario = buscarPorId(id);
        usuario.desabilitarProfessor();
        return usuario;
    }

    @Transactional
    public Usuario editarPerfil(Long id, String nome, String email, String senhaAtual) {
        Usuario usuario = buscarPorId(id);
        email = Validacao.texto(email, "E-mail").toLowerCase(Locale.ROOT);
        if (!usuario.getEmail().equals(email)) {
            conferirSenha(usuario, senhaAtual);
            if (!validator.validate(new Email(email)).isEmpty()) throw new RegraNegocioException("E-mail inválido");
            if (repository.existsByEmail(email)) throw new ConflitoException("E-mail já cadastrado");
        }
        usuario.editarPerfil(Validacao.texto(nome, "Nome"), email);
        return usuario;
    }

    private void conferirSenha(Usuario usuario, String senha) {
        if (senha == null || senha.getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(senha, usuario.getSenhaHash()))
            throw new AcessoNegadoException("Senha atual inválida");
    }

    @Transactional
    public void trocarSenha(Long id, String senhaAtual, String novaSenha) {
        Usuario usuario = buscarPorId(id);
        conferirSenha(usuario, senhaAtual);
        redefinirSenha(usuario, novaSenha);
    }

    void redefinirSenha(Usuario usuario, String novaSenha) {
        validarSenha(novaSenha);
        usuario.definirSenhaHash(passwordEncoder.encode(novaSenha));
    }
}
