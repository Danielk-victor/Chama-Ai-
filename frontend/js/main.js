import { sessao } from "./api.js";
import { $, $$, esc, icons } from "./ui.js";
import * as v from "./views.js";
import * as ag from "./agenda.js";
import * as adm from "./admin.js";

const rotas = [
  { re: /^\/$/, view: v.inicio },
  { re: /^\/buscar$/, view: v.resultados },
  { re: /^\/prestador\/(\d+)$/, view: v.perfilPublico, params: ["id"] },
  { re: /^\/login$/, view: v.login, visitante: true },
  { re: /^\/cadastro$/, view: v.cadastro, visitante: true },
  { re: /^\/painel$/, view: v.painel, tipo: "PRESTADOR" },
  { re: /^\/admin$/, view: adm.verificacao, tipo: "ADMIN" },
  { re: /^\/agendamentos$/, view: ag.agendamentos, auth: true },
  { re: /^\/conversa\/(\d+)$/, view: ag.conversa, params: ["id"], auth: true },
  { re: /^\/conta$/, view: v.conta, auth: true },
];

function renderTopbar() {
  const s = sessao.ler();
  const atual = location.hash.slice(1).split("?")[0] || "/";
  const link = (href, txt) => `<a href="#${href}" ${atual === href ? 'aria-current="page"' : ""}>${txt}</a>`;
  $("#topbar").innerHTML = `<div class="container topbar__in">
    <a class="brand" href="#/" aria-label="Chama Aí – início"><span class="brand__ico">${icons.logo}</span>Chama Aí</a>
    <button class="icon-btn topbar__burger" id="burger" aria-label="Abrir menu" aria-expanded="false" aria-controls="nav">${icons.menu}</button>
    <nav class="nav" id="nav" aria-label="Principal">
      ${link("/", "Início")}${link("/buscar", "Buscar")}
      ${s?.tipo === "PRESTADOR" ? link("/painel", "Meu painel") : ""}
      ${s?.tipo === "ADMIN" ? link("/admin", "Verificação") : ""}
      ${s && s.tipo !== "ADMIN" ? link("/agendamentos", "Agendamentos") : ""}
      <span class="nav__sp"></span>
      ${s ? `${link("/conta", esc(s.nome ? s.nome.split(" ")[0] : "Minha conta"))}<button class="btn btn--ghost btn--sm" id="sair" type="button">Sair</button>`
          : `<a class="btn btn--ghost btn--sm" href="#/login">Entrar</a><a class="btn btn--primary btn--sm" href="#/cadastro">Cadastrar</a>`}
    </nav></div>`;
  const nav = $("#nav"), burger = $("#burger");
  const fechar = () => { nav.classList.remove("nav--open"); burger.setAttribute("aria-expanded", "false"); };
  burger.addEventListener("click", () => { const o = nav.classList.toggle("nav--open"); burger.setAttribute("aria-expanded", o); });
  nav.addEventListener("click", (e) => { if (e.target.closest("a,button")) fechar(); });
  $("#sair")?.addEventListener("click", () => { sessao.limpar(); renderTopbar(); location.hash = "/"; });
}

let token = 0;
async function rotear() {
  const meu = ++token;
  const raw = location.hash.slice(1) || "/";
  const [caminho, qs = ""] = raw.split("?");
  const query = Object.fromEntries(new URLSearchParams(qs));
  const s = sessao.ler();
  const root = $("#app");
  let rota = rotas.find((r) => r.re.test(caminho));
  if (rota?.auth && !s || rota?.tipo && s?.tipo !== rota.tipo) {
    if (!s) { location.hash = "/login?voltar=" + encodeURIComponent(raw); return; }
    rota = null;
  }
  if (rota?.visitante && s) { location.hash = s.tipo === "PRESTADOR" ? "/painel" : s.tipo === "ADMIN" ? "/admin" : "/"; return; }
  renderTopbar();
  window.scrollTo(0, 0);
  const m = rota && caminho.match(rota.re);
  const params = {}; (rota?.params || []).forEach((p, i) => (params[p] = m[i + 1]));
  try { await (rota ? rota.view(root, { query, params }) : v.naoEncontrada(root)); }
  catch (e) { if (meu === token) root.innerHTML = `<div class="container page"><div class="empty"><h2>Algo deu errado</h2><p>${esc(e.message)}</p></div></div>`; }
  if (meu === token) root.focus({ preventScroll: true });
}

window.addEventListener("hashchange", rotear);
window.addEventListener("sessao-mudou", renderTopbar);
window.addEventListener("sessao-expirada", () => { renderTopbar(); location.hash = "/login"; });
rotear();
