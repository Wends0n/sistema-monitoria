package com.lab_programacao.sistema_monitoria.service;

import com.lab_programacao.sistema_monitoria.dto.TurmaResponse;
import com.lab_programacao.sistema_monitoria.entity.*;
import com.lab_programacao.sistema_monitoria.enums.*;
import com.lab_programacao.sistema_monitoria.exception.*;
import com.lab_programacao.sistema_monitoria.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.*;

@Service
public class TurmaService {
    private final TurmaRepository repository;
    private final ParticipacaoRepository participacoes;
    private final UsuarioService usuarios;
    private final DisciplinaService disciplinas;
    private final AcessoTurmaService acesso;

    public TurmaService(TurmaRepository repository, ParticipacaoRepository participacoes, UsuarioService usuarios, DisciplinaService disciplinas, AcessoTurmaService acesso) {
        this.repository = repository;
        this.participacoes = participacoes;
        this.usuarios = usuarios;
        this.disciplinas = disciplinas;
        this.acesso = acesso;
    }

    @Transactional
    public Turma criar(String titulo, String periodoLetivo, String fusoHorario, Long disciplinaId, Long responsavelId) {
        Disciplina disciplina = validar(titulo, periodoLetivo, fusoHorario, disciplinaId);
        Usuario professor = usuarios.exigirProfessorHabilitado(responsavelId);
        Turma turma = repository.save(new Turma(titulo.strip(), periodoLetivo.strip(), fusoHorario.strip(), StatusTurma.EM_PREPARACAO, disciplina, professor));
        participacoes.save(new Participacao(PapelTurma.PROFESSOR, StatusParticipacao.ATIVA, professor, turma));
        return turma;
    }
    @Transactional(readOnly = true)
    public Turma buscarPorId(Long id, Long executorId) { return acesso.exigirConsulta(id, executorId); }

    @Transactional(readOnly = true)
    public List<Turma> listarPorUsuario(Long executorId) {
        return visiveis(executorId).map(Participacao::getTurma).toList();
    }

    private java.util.stream.Stream<Participacao> visiveis(Long executorId) {
        usuarios.buscarPorId(executorId);
        return participacoes.findByUsuarioIdAndStatus(executorId, StatusParticipacao.ATIVA).stream()
                .filter(p -> p.getPapel() != PapelTurma.PROFESSOR
                        || p.getTurma().getProfessorResponsavel().isProfessorHabilitado())
                .filter(p -> p.getTurma().getStatus() == StatusTurma.ATIVA
                        || p.getTurma().getProfessorResponsavel().getId().equals(executorId));
    }
    @Transactional
    public Turma ativar(Long id, Long executorId) {
        Turma turma = acesso.exigirResponsavel(id, executorId);
        if (turma.getStatus() != StatusTurma.EM_PREPARACAO)
            throw new ConflitoException("Apenas turmas em preparação podem ser ativadas");
        turma.ativar();
        return repository.save(turma);
    }

    @Transactional(readOnly = true)
    public List<TurmaResponse> listarRespostas(Long executorId) {
        return visiveis(executorId).map(p -> TurmaResponse.from(p.getTurma(), p.getPapel())).toList();
    }

    @Transactional(readOnly = true)
    public TurmaResponse detalhar(Long id, Long executorId) {
        Participacao vinculo = acesso.consultarVinculo(id, executorId);
        return TurmaResponse.from(vinculo.getTurma(), vinculo.getPapel());
    }

    private Disciplina validar(String titulo, String periodoLetivo, String fusoHorario, Long disciplinaId) {
        Validacao.texto(titulo, "Título");
        Validacao.texto(periodoLetivo, "Período letivo");
        fusoHorario = Validacao.texto(fusoHorario, "Fuso horário");
        try { ZoneId.of(fusoHorario); }
        catch (DateTimeException e) { throw new RegraNegocioException("Fuso horário inválido"); }
        Disciplina disciplina = disciplinas.buscarPorId(disciplinaId);
        if (disciplina.isCancelada()) throw new ConflitoException("Disciplina cancelada");
        return disciplina;
    }

    @Transactional
    public Turma editar(Long id, Long executorId, String titulo, String periodo, String fuso, Long disciplinaId) {
        Turma turma = acesso.exigirEdicao(id, executorId);
        Disciplina disciplina = validar(titulo, periodo, fuso, disciplinaId);
        turma.editar(titulo.strip(), periodo.strip(), fuso.strip(), disciplina);
        return turma;
    }

    @Transactional
    public Turma cancelar(Long id, Long executorId) {
        Turma turma = acesso.exigirResponsavel(id, executorId);
        turma.cancelar();
        return turma;
    }

    @Transactional
    public void excluir(Long id, Long executorId) {
        repository.delete(acesso.exigirResponsavel(id, executorId));
    }
}
