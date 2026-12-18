package com.lab_programacao.sistema_monitoria.service;

import com.lab_programacao.sistema_monitoria.entity.*;
import com.lab_programacao.sistema_monitoria.enums.*;
import com.lab_programacao.sistema_monitoria.exception.*;
import com.lab_programacao.sistema_monitoria.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.*;

@Service
public class DisciplinaService {
    private final DisciplinaRepository repository;

    public DisciplinaService(DisciplinaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Disciplina cadastrar(String nome, String codigo) {
        return cadastrar(nome, codigo, null);
    }

    @Transactional
    public Disciplina cadastrar(String nome, String codigo, Usuario criador) {
        nome = Validacao.texto(nome, "Nome");
        codigo = Validacao.texto(codigo, "Código").toUpperCase(Locale.ROOT);
        if (repository.existsByCodigo(codigo)) throw new ConflitoException("Código já cadastrado");
        return repository.save(new Disciplina(nome, codigo, criador));
    }
    @Transactional(readOnly = true)
    public Disciplina buscarPorId(Long id) {
        return repository.findById(Validacao.id(id)).orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada"));
    }
    @Transactional(readOnly = true)
    public List<Disciplina> listar() { return repository.findAll(); }

    private Disciplina exigirPermissao(Long id, Usuario executor) {
        Disciplina disciplina = buscarPorId(id);
        if (!executor.isAdministrador() && (!executor.isProfessorHabilitado()
                || disciplina.getCriador() == null || !disciplina.getCriador().getId().equals(executor.getId())))
            throw new AcessoNegadoException("Apenas o criador habilitado ou administrador pode alterar a disciplina");
        return disciplina;
    }

    @Transactional
    public Disciplina editar(Long id, Usuario executor, String nome, String codigo) {
        Disciplina disciplina = exigirPermissao(id, executor);
        if (disciplina.isCancelada()) throw new ConflitoException("Disciplina cancelada");
        codigo = Validacao.texto(codigo, "Código").toUpperCase(Locale.ROOT);
        if (!codigo.equals(disciplina.getCodigo()) && repository.existsByCodigo(codigo))
            throw new ConflitoException("Código já cadastrado");
        disciplina.editar(Validacao.texto(nome, "Nome"), codigo);
        return disciplina;
    }

    @Transactional
    public Disciplina cancelar(Long id, Usuario executor) {
        Disciplina disciplina = exigirPermissao(id, executor);
        if (repository.contarTurmasComStatusDiferente(id, StatusTurma.CANCELADA) > 0)
            throw new ConflitoException("Cancele primeiro as turmas da disciplina");
        disciplina.cancelar();
        return disciplina;
    }

    @Transactional
    public void excluir(Long id, Usuario executor) {
        repository.delete(exigirPermissao(id, executor));
    }
}
