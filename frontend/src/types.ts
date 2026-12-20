export type StatusTurma = 'EM_PREPARACAO' | 'ATIVA';
export type PapelTurma = 'PROFESSOR' | 'MONITOR' | 'ALUNO';
export type StatusParticipacao = 'ATIVA';
export type ModalidadeEncontro = 'PRESENCIAL' | 'ONLINE';
export type StatusEncontro = 'AGENDADO';

export interface PerfilUsuario {
  id: number;
  nome: string;
  email: string;
  professorHabilitado: boolean;
  administrador: boolean;
}

export interface UsuarioItem {
  id: number;
  nome: string;
  email: string;
  professorHabilitado: boolean;
}

export interface Disciplina {
  id: number;
  nome: string;
  codigo: string;
  cancelada: boolean;
}

export interface Turma {
  id: number;
  titulo: string;
  periodoLetivo: string;
  fusoHorario: string;
  status: StatusTurma;
  disciplinaId: number;
  disciplinaNome: string;
  disciplinaCodigo: string;
  professorResponsavelId: number;
  professorResponsavelNome: string;
  meuPapel: PapelTurma;
}

export interface Participacao {
  id: number;
  papel: PapelTurma;
  status: StatusParticipacao;
  usuarioId: number;
  usuarioNome?: string;
  usuarioEmail?: string;
  turmaId: number;
}

export interface Encontro {
  id: number;
  titulo: string;
  descricao: string | null;
  inicio: string;
  fim: string;
  modalidade: ModalidadeEncontro;
  local: string | null;
  link: string | null;
  status: StatusEncontro;
  turmaId: number;
  criadorId: number;
  criadorNome?: string;
}

export interface ErroApi {
  status: number;
  mensagem: string;
  campos?: Record<string, string>;
}
