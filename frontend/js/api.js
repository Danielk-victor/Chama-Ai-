// Cliente da API REST (Spring Boot). Envia o JWT em Authorization: Bearer.
const BASE = (window.CHAMA_AI_CONFIG?.API_URL || "").replace(/\/$/, "");
const KEY = "chamaai.sessao";

export class ApiError extends Error {
  constructor(status, message, campos) { super(message); this.status = status; this.campos = campos || {}; }
}

export const sessao = {
  ler() { try { return JSON.parse(localStorage.getItem(KEY)) || null; } catch { return null; } },
  salvar(s) { try { localStorage.setItem(KEY, JSON.stringify(s)); } catch {} },
  limpar() { try { localStorage.removeItem(KEY); } catch {} },
};

async function req(metodo, caminho, corpo, { auth = false } = {}) {
  const headers = {};
  if (corpo !== undefined) headers["Content-Type"] = "application/json";
  const s = sessao.ler();
  if (s?.token && auth !== "nunca") headers["Authorization"] = "Bearer " + s.token;
  let r;
  try {
    r = await fetch(BASE + caminho, { method: metodo, headers, body: corpo !== undefined ? JSON.stringify(corpo) : undefined });
  } catch {
    throw new ApiError(0, "Não foi possível falar com o servidor. Verifique se a API está rodando em " + BASE);
  }
  if (r.status === 204) return null;
  let dados = null;
  try { dados = await r.json(); } catch {}
  if (!r.ok) {
    if (r.status === 401 && s?.token && !caminho.startsWith("/api/auth/login")) {
      sessao.limpar();
      window.dispatchEvent(new Event("sessao-expirada"));
    }
    const msg = dados?.detail || (r.status === 401 ? "Sessão expirada. Entre novamente." :
      r.status === 403 ? "Você não tem permissão para isso." : "Algo deu errado (" + r.status + ").");
    throw new ApiError(r.status, msg, dados?.erros);
  }
  return dados;
}

const qs = (o) => {
  const p = new URLSearchParams();
  Object.entries(o).forEach(([k, v]) => { if (v !== undefined && v !== null && v !== "") p.set(k, v); });
  const s = p.toString(); return s ? "?" + s : "";
};

export const api = {
  categorias: () => req("GET", "/api/categorias"),
  cidades: (busca) => req("GET", "/api/cidades" + qs({ busca })),
  cadastrar: (d) => req("POST", "/api/auth/cadastro", d),
  login: (d) => req("POST", "/api/auth/login", d),
  eu: () => req("GET", "/api/auth/me"),
  perfil: () => req("GET", "/api/prestador/perfil"),
  salvarPerfil: (d) => req("PUT", "/api/prestador/perfil", d),
  servicos: () => req("GET", "/api/prestador/servicos"),
  criarServico: (d) => req("POST", "/api/prestador/servicos", d),
  atualizarServico: (id, d) => req("PUT", "/api/prestador/servicos/" + id, d),
  removerServico: (id) => req("DELETE", "/api/prestador/servicos/" + id),
  // Ainda não existem no backend (rotas já liberadas no SecurityConfig: GET /api/prestadores/**).
  buscarPrestadores: (f) => req("GET", "/api/prestadores" + qs(f)),
  prestador: (id) => req("GET", "/api/prestadores/" + id),
};
