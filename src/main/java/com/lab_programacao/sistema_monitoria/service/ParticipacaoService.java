package com.lab_programacao.sistema_monitoria.service;

import com.lab_programacao.sistema_monitoria.exception.RegraNegocioException;
import com.lab_programacao.sistema_monitoria.exception.RecursoNaoEncontradoException;
import com.lab_programacao.sistema_monitoria.dto.ParticipacaoResponse;
import com.lab_programacao.sistema_monitoria.entity.Participacao;
import com.lab_programacao.sistema_monitoria.entity.Turma;
import com.lab_programacao.sistema_monitoria.entity.Usuario;
import com.lab_programacao.sistema_monitoria.enums.PapelTurma;
import com.lab_programacao.sistema_monitoria.enums.StatusParticipacao;
import com.lab_programacao.sistema_monitoria.exception.ConflitoException;
import com.lab_programacao.sistema_monitoria.repository.ParticipacaoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParticipacaoService {
    private final ParticipacaoRepository repository;
    private final UsuarioService usuarios;
    private final AcessoTurmaService acesso;

    public ParticipacaoService(ParticipacaoRepository repository, UsuarioService usuarios, AcessoTurmaService acesso) {
        this.repository = repository;
        this.usuarios = usuarios;
        this.acesso = acesso;
    }

    @Transactional
    public Participacao vincularAluno(Long turmaId, Long usuarioId, Long executorId) {
        return vincular(turmaId, usuarioId, executorId, PapelTurma.ALUNO);
    }

    @Transactional
    public Participacao vincularMonitor(Long turmaId, Long usuarioId, Long executorId) {
        return vincular(turmaId, usuarioId, executorId, PapelTurma.MONITOR);
    }

    @Transactional
    public Participacao vincularAlunoPorEmail(Long turmaId, String email, Long executorId) {
        return vincularPorEmail(turmaId, email, executorId, PapelTurma.ALUNO);
    }

    @Transactional
    public Participacao vincularMonitorPorEmail(Long turmaId, String email, Long executorId) {
        return vincularPorEmail(turmaId, email, executorId, PapelTurma.MONITOR);
    }

    private Participacao vincularPorEmail(Long turmaId, String email, Long executorId, PapelTurma papel) {
        Turma turma = acesso.exigirEdicao(turmaId, executorId);
        return salvar(turma, usuarios.buscarPorEmail(email), papel);
    }

    private Participacao vincular(Long turmaId, Long usuarioId, Long executorId, PapelTurma papel) {
        Turma turma = acesso.exigirEdicao(turmaId, executorId);
        return salvar(turma, usuarios.buscarPorId(usuarioId), papel);
    }

    private Participacao salvar(Turma turma, Usuario usuario, PapelTurma papel) {
        if (repository.existsByUsuarioIdAndTurmaId(usuario.getId(), turma.getId())) {
            var anterior = repository.findByUsuarioIdAndTurmaIdAndStatus(usuario.getId(), turma.getId(),
                    StatusParticipacao.CANCELADA).orElseThrow(() -> new ConflitoException("Usuário já vinculado à turma"));
            anterior.ativarComo(papel);
            anterior.getUsuario().getNome();
            return anterior;
        }
        return repository.save(new Participacao(papel, StatusParticipacao.ATIVA, usuario, turma));
    }

    private Participacao exigirVinculo(Long turmaId, Long id, Long executorId) {
        acesso.exigirEdicao(turmaId, executorId);
        var p = repository.findById(Validacao.id(id))
                .filter(v -> v.getTurma().getId().equals(turmaId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Participação não encontrada"));
        if (p.getPapel() == PapelTurma.PROFESSOR)
            throw new ConflitoException("Não é possível alterar o vínculo do responsável");
        return p;
    }

    @Transactional
    public ParticipacaoResponse editar(Long turmaId, Long id, Long executorId, PapelTurma papel) {
        var p = exigirVinculo(turmaId, id, executorId);
        if (papel != PapelTurma.ALUNO && papel != PapelTurma.MONITOR)
            throw new RegraNegocioException("Papel deve ser ALUNO ou MONITOR");
        if (p.getStatus() != StatusParticipacao.ATIVA) throw new ConflitoException("Participação cancelada");
        p.ativarComo(papel);
        return ParticipacaoResponse.from(p, true);
    }

    @Transactional
    public ParticipacaoResponse cancelar(Long turmaId, Long id, Long executorId) {
        var p = exigirVinculo(turmaId, id, executorId);
        p.cancelar();
        return ParticipacaoResponse.from(p, true);
    }

    @Transactional
    public void excluir(Long turmaId, Long id, Long executorId) {
        repository.delete(exigirVinculo(turmaId, id, executorId));
    }

    @Transactional(readOnly = true)
    public List<Participacao> listarPorTurma(Long turmaId, Long executorId) {
        acesso.exigirConsulta(turmaId, executorId);
        List<Participacao> lista = repository.findByTurmaId(turmaId);
        lista.forEach(p -> p.getUsuario().getNome());
        return lista;
    }

    @Transactional(readOnly = true)
    public List<ParticipacaoResponse> listarRespostasPorTurma(Long turmaId, Long executorId) {
        Turma turma = acesso.exigirConsulta(turmaId, executorId);
        boolean incluirEmail = turma.getProfessorResponsavel().getId().equals(executorId);
        return repository.findByTurmaId(turmaId).stream()
                .filter(p -> incluirEmail || p.getStatus() == StatusParticipacao.ATIVA)
                .map(p -> ParticipacaoResponse.from(p, incluirEmail))
                .toList();
    }
}
