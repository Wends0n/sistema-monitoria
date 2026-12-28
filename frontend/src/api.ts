import type {
  Disciplina,
  Encontro,
  ErroApi,
  ModalidadeEncontro,
  Participacao,
  PerfilUsuario,
  Turma,
  UsuarioItem,
} from './types';

const TOKEN_KEY = 'sistema-monitoria.access-token';
const API_BASE_URL = (import.meta.env.VITE_API_URL ?? '').replace(/\/$/, '');

function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

function setToken(token: string | null): void {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  else localStorage.removeItem(TOKEN_KEY);
}

export class ApiError extends Error {
  status: number;
  campos: Record<string, string>;

  constructor(status: number, mensagem: string, campos?: Record<string, string>) {
    super(mensagem);
    this.name = 'ApiError';
    this.status = status;
    this.campos = campos ?? {};
  }
}

async function parseError(res: Response): Promise<ApiError> {
  try {
    const body = (await res.json()) as Partial<ErroApi>;
    const msg =
      body.mensagem ||
      (res.status === 401
        ? 'Autenticação necessária'
        : res.status === 403
          ? 'Acesso negado'
          : 'Erro inesperado ao comunicar com o servidor');
    return new ApiError(res.status, msg, body.campos);
  } catch {
    return new ApiError(
      res.status,
      res.status === 401
        ? 'Autenticação necessária'
        : res.status === 403
          ? 'Acesso negado'
          : `Erro HTTP ${res.status}`,
    );
  }
}

async function request<T>(
  path: string,
  options: RequestInit = {},
): Promise<T> {
  const method = (options.method || 'GET').toUpperCase();

  const headers = new Headers(options.headers || {});
  if (!headers.has('Accept')) {
    headers.set('Accept', 'application/json');
  }

  const token = getToken();
  if (token) headers.set('Authorization', `Bearer ${token}`);

  const res = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    method,
    headers,
  });

  if (!res.ok) {
    if (res.status === 401) setToken(null);
    throw await parseError(res);
  }

  if (res.status === 204) {
    return undefined as T;
  }

  return (await res.json()) as T;
}

export const api = {
  auth: {
    async me(): Promise<PerfilUsuario> {
      return request<PerfilUsuario>('/api/auth/me');
    },
    async cadastro(nome: string, email: string, senha: string): Promise<UsuarioItem> {
      return request<UsuarioItem>('/api/auth/cadastro', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ nome, email, senha }),
      });
    },
    async login(email: string, senha: string): Promise<void> {
      setToken(null);
      const data = await request<{ accessToken: string; tokenType: string; expiresIn: number }>('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, senha }),
      });
      setToken(data.accessToken);
    },
    async logout(): Promise<void> {
      setToken(null);
    },
  },

  turmas: {
    listar(): Promise<Turma[]> {
      return request<Turma[]>('/api/turmas');
    },
    buscar(id: number): Promise<Turma> {
      return request<Turma>(`/api/turmas/${id}`);
    },
    criar(dados: {
      titulo: string;
      periodoLetivo: string;
      fusoHorario: string;
      disciplinaId: number;
    }): Promise<Turma> {
      return request<Turma>('/api/turmas', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(dados),
      });
    },
    ativar(id: number): Promise<Turma> {
      return request<Turma>(`/api/turmas/${id}/ativacao`, {
        method: 'PUT',
      });
    },
  },

  disciplinas: {
    listar(): Promise<Disciplina[]> {
      return request<Disciplina[]>('/api/disciplinas');
    },
    buscar(id: number): Promise<Disciplina> {
      return request<Disciplina>(`/api/disciplinas/${id}`);
    },
    cadastrar(dados: { nome: string; codigo: string }): Promise<Disciplina> {
      return request<Disciplina>('/api/disciplinas', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(dados),
      });
    },
  },

  participacoes: {
    listar(turmaId: number): Promise<Participacao[]> {
      return request<Participacao[]>(`/api/turmas/${turmaId}/participacoes`);
    },
    vincularAlunoPorEmail(turmaId: number, email: string): Promise<Participacao> {
      return request<Participacao>(`/api/turmas/${turmaId}/participacoes/alunos/por-email`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email }),
      });
    },
    vincularMonitorPorEmail(turmaId: number, email: string): Promise<Participacao> {
      return request<Participacao>(`/api/turmas/${turmaId}/participacoes/monitores/por-email`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email }),
      });
    },
  },

  encontros: {
    listarPorTurma(turmaId: number): Promise<Encontro[]> {
      return request<Encontro[]>(`/api/turmas/${turmaId}/encontros`);
    },
    buscar(id: number): Promise<Encontro> {
      return request<Encontro>(`/api/encontros/${id}`);
    },
    agendar(
      turmaId: number,
      dados: {
        titulo: string;
        descricao?: string | null;
        inicio: string;
        fim: string;
        modalidade: ModalidadeEncontro;
        local?: string | null;
        link?: string | null;
      },
    ): Promise<Encontro> {
      return request<Encontro>(`/api/turmas/${turmaId}/encontros`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(dados),
      });
    },
  },

  usuarios: {
    listar(): Promise<UsuarioItem[]> {
      return request<UsuarioItem[]>('/api/usuarios');
    },
    habilitarProfessor(id: number): Promise<UsuarioItem> {
      return request<UsuarioItem>(`/api/usuarios/${id}/habilitacao-professor`, {
        method: 'PUT',
      });
    },
  },
};
