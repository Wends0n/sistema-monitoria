package com.lab_programacao.sistema_monitoria.service;

import com.lab_programacao.sistema_monitoria.exception.ConflitoException;
import com.lab_programacao.sistema_monitoria.entity.Encontro;
import com.lab_programacao.sistema_monitoria.entity.Participacao;
import com.lab_programacao.sistema_monitoria.entity.Turma;
import com.lab_programacao.sistema_monitoria.enums.ModalidadeEncontro;
import com.lab_programacao.sistema_monitoria.enums.PapelTurma;
import com.lab_programacao.sistema_monitoria.enums.StatusEncontro;
import com.lab_programacao.sistema_monitoria.enums.StatusTurma;
import com.lab_programacao.sistema_monitoria.exception.AcessoNegadoException;
import com.lab_programacao.sistema_monitoria.exception.RecursoNaoEncontradoException;
import com.lab_programacao.sistema_monitoria.exception.RegraNegocioException;
import com.lab_programacao.sistema_monitoria.repository.EncontroRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EncontroService {
    private final EncontroRepository repository;
    private final AcessoTurmaService acesso;

    public EncontroService(EncontroRepository repository, AcessoTurmaService acesso) {
        this.repository = repository;
        this.acesso = acesso;
    }

    @Transactional
    public Encontro agendar(Long turmaId, Long executorId, String titulo, String descricao,
                            Instant inicio, Instant fim, ModalidadeEncontro modalidade, String local, String link) {
        Participacao autor = acesso.consultarVinculo(turmaId, executorId);
        Turma turma = autor.getTurma();
        if (turma.getStatus() != StatusTurma.ATIVA) throw new RegraNegocioException("Turma deve estar ativa");
        if (autor.getPapel() != PapelTurma.PROFESSOR && autor.getPapel() != PapelTurma.MONITOR)
            throw new AcessoNegadoException("Apenas professor ou monitor da turma pode agendar");
        if (autor.getPapel() == PapelTurma.PROFESSOR && !turma.getProfessorResponsavel().getId().equals(executorId))
            throw new AcessoNegadoException("Professor não é responsável pela turma");
        Encontro encontro = new Encontro(titulo, descricao, inicio, fim, modalidade, local, link,
                StatusEncontro.AGENDADO, turma, autor.getUsuario());
        preencher(encontro, titulo, descricao, inicio, fim, modalidade, local, link);
        Encontro salvo = repository.save(encontro);
        salvo.getCriador().getNome();
        return salvo;
    }

    private void preencher(Encontro encontro, String titulo, String descricao, Instant inicio,
                           Instant fim, ModalidadeEncontro modalidade, String local, String link) {
        titulo = Validacao.texto(titulo, "Título");
        if (inicio == null || fim == null || !inicio.isBefore(fim)) throw new RegraNegocioException("Início deve ser anterior ao fim");
        if (modalidade == null) throw new RegraNegocioException("Modalidade é obrigatória");
        if (descricao != null && descricao.length() > 4000) throw new RegraNegocioException("Descrição deve ter até 4000 caracteres");
        if (modalidade == ModalidadeEncontro.PRESENCIAL) { local = Validacao.texto(local, "Local"); link = null; }
        else { link = Validacao.link(link); local = null; }
        encontro.editar(titulo, descricao, inicio, fim, modalidade, local, link);
    }

    private Encontro exigirPermissao(Long id, Long executorId) {
        Encontro encontro = obter(id);
        var vinculo = acesso.consultarVinculo(encontro.getTurma().getId(), executorId);
        Turma turma = vinculo.getTurma();
        if (turma.getStatus() != StatusTurma.ATIVA) throw new ConflitoException("Turma não está ativa");
        boolean responsavel = vinculo.getPapel() == PapelTurma.PROFESSOR
                && turma.getProfessorResponsavel().getId().equals(executorId);
        boolean criador = vinculo.getPapel() == PapelTurma.MONITOR && encontro.getCriador().getId().equals(executorId);
        if (!responsavel && !criador) throw new AcessoNegadoException("Sem permissão para alterar o encontro");
        return encontro;
    }

    @Transactional
    public Encontro editar(Long id, Long executorId, String titulo, String descricao, Instant inicio,
                           Instant fim, ModalidadeEncontro modalidade, String local, String link) {
        Encontro encontro = exigirPermissao(id, executorId);
        if (encontro.getStatus() != StatusEncontro.AGENDADO) throw new ConflitoException("Encontro cancelado");
        preencher(encontro, titulo, descricao, inicio, fim, modalidade, local, link);
        return encontro;
    }

    @Transactional
    public Encontro cancelar(Long id, Long executorId) {
        Encontro encontro = exigirPermissao(id, executorId);
        encontro.cancelar();
        return encontro;
    }

    @Transactional
    public void excluir(Long id, Long executorId) {
        repository.delete(exigirPermissao(id, executorId));
    }

    @Transactional(readOnly = true)
    public Encontro buscarPorId(Long id, Long executorId) {
        Encontro encontro = obter(id);
        acesso.exigirConsulta(encontro.getTurma().getId(), executorId);
        return encontro;
    }

    @Transactional(readOnly = true)
    public List<Encontro> listarPorTurma(Long turmaId, Long executorId) {
        acesso.exigirConsulta(turmaId, executorId);
        return repository.findByTurmaIdOrderByInicioAsc(turmaId);
    }

    private Encontro obter(Long id) {
        return repository.findById(Validacao.id(id))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encontro não encontrado"));
    }
}
