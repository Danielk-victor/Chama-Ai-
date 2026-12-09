import { api, sessao } from "./api.js";
import { $, $$, esc, toast, setCarregando } from "./ui.js";

const STATUS = {
  PENDENTE: ["Aguardando resposta", "blue"],
  CONFIRMADO: ["Confirmado", "green"],
  RECUSADO: ["Recusado", "red"],
  CANCELADO: ["Cancelado", "red"],
  CONCLUIDO: ["Concluído", "gray"],
};
const DIAS = ["domingo", "segunda-feira", "terça-feira", "quarta-feira", "quinta-feira", "sexta-feira", "sábado"];
const DIAS_CURTOS = [null, "Segunda-feira", "Terça-feira", "Quarta-feira", "Quinta-feira", "Sexta-feira", "Sábado", "Domingo"];

const dois = (n) => String(n).padStart(2, "0");
const hora = (h) => String(h).slice(0, 5);
const hoje = () => { const d = new Date(); return `${d.getFullYear()}-${dois(d.getMonth() + 1)}-${dois(d.getDate())}`; };
function dataExtenso(iso) {
  const [a, m, d] = iso.split("-").map(Number);
  return `${DIAS[new Date(a, m - 1, d).getDay()]}, ${dois(d)}/${dois(m)}/${a}`;
}
const selo = (st) => { const [txt, cor] = STATUS[st] || [st, "gray"]; return `<span class="badge badge--${cor}">${esc(txt)}</span>`; };
const aberto = (st) => st === "PENDENTE" || st === "CONFIRMADO";

export function agendarBloco(el, p) {
  const s = sessao.ler();
  const servs = p.servicos || [];
  const titulo = "<h2>Agendar serviço</h2>";
  if (!s) {
    el.innerHTML = `${titulo}<p class="muted">Entre na sua conta para escolher a data e o horário.</p>
      <a class="btn btn--primary" href="#/login?voltar=${encodeURIComponent("/prestador/" + p.id)}">Entrar para agendar</a>`;
    return;
  }
  if (s.tipo !== "CONTRATANTE") {
    el.innerHTML = `${titulo}<p class="muted">Somente contratantes podem agendar serviços. Entre com uma conta de contratante para agendar.</p>`;
    return;
  }
  if (!servs.length) {
    el.innerHTML = `${titulo}<p class="muted">Este prestador ainda não cadastrou serviços.</p>`;
    return;
  }
  el.innerHTML = `${titulo}
    <form id="form-ag" novalidate>
      <div class="field"><label for="ag-serv">Serviço</label>
        <select class="input" id="ag-serv">${servs.map((x) => `<option value="${esc(x.id)}">${esc(x.nome)}</option>`).join("")}</select></div>
      <div class="field"><label for="ag-data">Data</label>
        <input class="input" id="ag-data" type="date" min="${hoje()}"></div>
      <div class="field"><label id="ag-rot">Horário (1 hora)</label>
        <div class="slots" id="ag-slots" role="radiogroup" aria-labelledby="ag-rot"><p class="muted">Escolha uma data para ver os horários livres.</p></div></div>
      <div class="field"><label for="ag-obs">Observações (endereço e detalhes)</label>
        <textarea class="input" id="ag-obs" rows="3" maxlength="500"></textarea></div>
      <button class="btn btn--primary btn--block" type="submit">Solicitar agendamento</button>
    </form>`;
  const form = $("#form-ag", el), caixa = $("#ag-slots", el), campoData = $("#ag-data", el);
  let escolhido = null;

  async function carregarHorarios() {
    escolhido = null;
    if (!campoData.value) { caixa.innerHTML = '<p class="muted">Escolha uma data para ver os horários livres.</p>'; return; }
    caixa.innerHTML = '<p class="muted">Carregando horários…</p>';
    try {
      const r = await api.horarios(p.id, campoData.value);
      caixa.innerHTML = r.horarios.length
        ? r.horarios.map((h) => `<button type="button" class="slot" role="radio" aria-checked="false" data-h="${esc(h)}">${esc(h)}</button>`).join("")
        : '<p class="muted">Sem horários livres neste dia. Tente outra data.</p>';
    } catch (e) { caixa.innerHTML = `<p class="field__erro">${esc(e.message)}</p>`; }
  }
  campoData.addEventListener("change", carregarHorarios);
  caixa.addEventListener("click", (e) => {
    const b = e.target.closest(".slot");
    if (!b) return;
    $$(".slot", caixa).forEach((x) => { x.classList.remove("slot--on"); x.setAttribute("aria-checked", "false"); });
    b.classList.add("slot--on"); b.setAttribute("aria-checked", "true");
    escolhido = b.dataset.h;
  });
  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!campoData.value) { toast("Escolha a data.", "erro"); return; }
    if (!escolhido) { toast("Escolha um horário.", "erro"); return; }
    const btn = $("button[type=submit]", form);
    setCarregando(btn, true, "Enviando…");
    try {
      await api.criarAgendamento({
        prestadorId: p.id, servicoId: Number($("#ag-serv", el).value), data: campoData.value,
        horaInicio: escolhido, observacoes: $("#ag-obs", el).value.trim(),
      });
      toast("Solicitação enviada! Aguarde a resposta do prestador.");
      location.hash = "/agendamentos";
    } catch (err) {
      toast(err.message, "erro");
      if (err.status === 400 || err.status === 409) carregarHorarios();
    } finally { setCarregando(btn, false); }
  });
}

function cartao(a) {
  const outro = a.papel === "CONTRATANTE" ? `Prestador: ${a.prestadorNome}` : `Cliente: ${a.contratanteNome}`;
  const botoes = [];
  if (a.status === "PENDENTE" && a.papel === "PRESTADOR") {
    botoes.push(`<button class="btn btn--primary btn--sm" type="button" data-acao="confirmar" data-id="${esc(a.id)}">Confirmar</button>`);
    botoes.push(`<button class="btn btn--ghost btn--sm" type="button" data-acao="recusar" data-id="${esc(a.id)}">Recusar</button>`);
  }
  if (a.status === "PENDENTE" && a.papel === "CONTRATANTE") {
    botoes.push(`<button class="btn btn--ghost btn--sm" type="button" data-acao="cancelar" data-id="${esc(a.id)}">Cancelar</button>`);
  }
  if (a.status === "CONFIRMADO") {
    if (a.papel === "PRESTADOR") botoes.push(`<button class="btn btn--primary btn--sm" type="button" data-acao="concluir" data-id="${esc(a.id)}">Marcar como concluído</button>`);
    botoes.push(`<button class="btn btn--ghost btn--sm" type="button" data-acao="cancelar" data-id="${esc(a.id)}">Cancelar</button>`);
  }
  botoes.push(`<a class="btn btn--ghost btn--sm" href="#/conversa/${esc(a.id)}">${aberto(a.status) ? "Conversar" : "Ver conversa"}</a>`);
  return `<article class="card ag">
    <div class="ag__top"><div><strong>${esc(a.servicoNome)}</strong><p class="muted">${esc(outro)}</p></div>${selo(a.status)}</div>
    <p class="ag__quando">${esc(dataExtenso(a.data))} · ${esc(hora(a.horaInicio))} às ${esc(hora(a.horaFim))}</p>
    ${a.observacoes ? `<p class="muted desc">${esc(a.observacoes)}</p>` : ""}
    <div class="ag__acoes">${botoes.join("")}</div></article>`;
}

export async function agendamentos(root) {
  const s = sessao.ler();
  root.innerHTML = `<div class="container page page--narrow">
    <div class="page__head"><h1>Agendamentos</h1>
      <p class="muted">${s?.tipo === "PRESTADOR" ? "Responda às solicitações dos clientes e acompanhe seus serviços." : "Acompanhe suas solicitações e converse com os prestadores."}</p></div>
    <div id="lista"><div class="skel"></div><div class="skel"></div></div></div>`;
  const alvo = $("#lista", root);

  async function carregar() {
    const lista = await api.agendamentos();
    if (!lista.length) {
      alvo.innerHTML = `<div class="empty"><h2>Nenhum agendamento ainda</h2>
        <p>${s?.tipo === "PRESTADOR" ? "Quando um cliente solicitar um horário, ele aparecerá aqui." : "Escolha um prestador e solicite um horário."}</p>
        ${s?.tipo === "PRESTADOR" ? "" : '<a class="btn btn--primary" href="#/buscar">Buscar prestadores</a>'}</div>`;
      return;
    }
    const andamento = lista.filter((a) => aberto(a.status)).reverse();
    const historico = lista.filter((a) => !aberto(a.status));
    alvo.innerHTML = `${andamento.length ? `<h2>Em andamento</h2>${andamento.map(cartao).join("")}` : ""}
      ${historico.length ? `<h2>Histórico</h2>${historico.map(cartao).join("")}` : ""}`;
  }
  try { await carregar(); } catch (e) { alvo.innerHTML = `<div class="empty"><p>${esc(e.message)}</p></div>`; return; }

  alvo.addEventListener("click", async (e) => {
    const b = e.target.closest("[data-acao]");
    if (!b) return;
    const acao = b.dataset.acao;
    if (acao === "cancelar" && !window.confirm("Deseja cancelar este agendamento?")) return;
    b.disabled = true;
    try {
      await api.acaoAgendamento(b.dataset.id, acao);
      toast({ confirmar: "Agendamento confirmado.", recusar: "Solicitação recusada.", cancelar: "Agendamento cancelado.", concluir: "Serviço concluído." }[acao]);
    } catch (err) { toast(err.message, "erro"); }
    try { await carregar(); } catch (erro) { toast(erro.message, "erro"); }
  });

  const timer = setInterval(() => { if (!document.body.contains(alvo)) { clearInterval(timer); return; } carregar().catch(() => {}); }, 20000);
  window.addEventListener("hashchange", () => clearInterval(timer), { once: true });
}

export async function conversa(root, { params }) {
  const id = Number(params.id);
  root.innerHTML = `<div class="container page page--narrow"><div class="skel"></div><div class="skel"></div></div>`;
  let ag;
  try { ag = await api.agendamento(id); }
  catch (e) {
    root.innerHTML = `<div class="container page page--narrow"><div class="empty"><h2>Conversa não encontrada</h2><p>${esc(e.message)}</p><a class="btn btn--ghost" href="#/agendamentos">Voltar</a></div></div>`;
    return;
  }
  const outro = ag.papel === "CONTRATANTE" ? ag.prestadorNome : ag.contratanteNome;
  root.innerHTML = `<div class="container page page--narrow">
    <a class="back" href="#/agendamentos">‹ Agendamentos</a>
    <section class="card"><div class="ag__top"><div><h1 class="chat__titulo">Conversa com ${esc(outro)}</h1>
      <p class="muted">${esc(ag.servicoNome)} · ${esc(dataExtenso(ag.data))} às ${esc(hora(ag.horaInicio))}</p></div>${selo(ag.status)}</div></section>
    <section class="card chat">
      <div class="chat__lista" id="msgs" role="log" aria-live="polite" aria-label="Mensagens"><p class="muted chat__vazio">Nenhuma mensagem ainda. Diga olá!</p></div>
      ${aberto(ag.status)
        ? `<form class="chat__form" id="form-msg"><label class="sr-only" for="txt">Mensagem</label>
            <textarea class="input" id="txt" rows="2" maxlength="1000" placeholder="Escreva sua mensagem"></textarea>
            <button class="btn btn--primary" type="submit">Enviar</button></form>`
        : '<p class="muted chat__fim">Esta conversa foi encerrada. Não é possível enviar novas mensagens.</p>'}
    </section></div>`;
  const lista = $("#msgs", root);
  const vistas = new Set();
  let ultimo = 0;

  function mostrar(m) {
    if (vistas.has(m.id)) return;
    vistas.add(m.id);
    ultimo = Math.max(ultimo, m.id);
    $(".chat__vazio", lista)?.remove();
    const perto = lista.scrollHeight - lista.scrollTop - lista.clientHeight < 80;
    const quando = new Date(m.enviadaEm).toLocaleTimeString("pt-BR", { hour: "2-digit", minute: "2-digit" });
    const el = document.createElement("div");
    el.className = "msg" + (m.minha ? " msg--minha" : "");
    el.innerHTML = `<p>${esc(m.texto)}</p><time>${esc(m.minha ? "" : m.remetenteNome + " · ")}${esc(quando)}</time>`;
    lista.appendChild(el);
    if (perto || m.minha) lista.scrollTop = lista.scrollHeight;
  }
  async function novas() { (await api.mensagens(id, ultimo)).forEach(mostrar); }
  try { await novas(); lista.scrollTop = lista.scrollHeight; } catch (e) { toast(e.message, "erro"); }

  const form = $("#form-msg", root), txt = $("#txt", root);
  if (form) {
    async function enviar() {
      const texto = txt.value.trim();
      if (!texto) return;
      const btn = $("button[type=submit]", form);
      setCarregando(btn, true, "Enviando…");
      try { mostrar(await api.enviarMensagem(id, texto)); txt.value = ""; txt.focus(); }
      catch (err) { toast(err.message, "erro"); }
      finally { setCarregando(btn, false); }
    }
    form.addEventListener("submit", (e) => { e.preventDefault(); enviar(); });
    txt.addEventListener("keydown", (e) => { if (e.key === "Enter" && !e.shiftKey) { e.preventDefault(); enviar(); } });
  }
  const timer = setInterval(() => { if (!document.body.contains(lista)) { clearInterval(timer); return; } novas().catch(() => {}); }, 4000);
  window.addEventListener("hashchange", () => clearInterval(timer), { once: true });
}

export async function blocoDisponibilidade(el, aoSalvar) {
  el.innerHTML = `<h2>Disponibilidade</h2>
    <p class="muted">Marque os dias e os horários em que você atende. Os clientes escolhem horários de 1 hora dentro desses intervalos.</p>
    <div id="disp"><div class="skel"></div></div>`;
  const alvo = $("#disp", el);
  let faixas;
  try { faixas = (await api.disponibilidade()).faixas; }
  catch (e) {
    alvo.innerHTML = `<p class="muted">${esc(e.status === 400 ? "Salve seu perfil primeiro para definir a disponibilidade." : e.message)}</p>
      <button class="btn btn--ghost btn--sm" type="button" id="disp-tentar">Tentar novamente</button>`;
    $("#disp-tentar", el).addEventListener("click", () => blocoDisponibilidade(el, aoSalvar));
    return;
  }
  const porDia = {};
  let multiplas = false;
  faixas.forEach((f) => { if (porDia[f.diaSemana]) multiplas = true; else porDia[f.diaSemana] = f; });
  let linhas = "";
  for (let d = 1; d <= 7; d++) {
    const f = porDia[d];
    linhas += `<div class="disp__linha">
      <label class="disp__dia"><input type="checkbox" data-dia="${d}" ${f ? "checked" : ""}> ${DIAS_CURTOS[d]}</label>
      <span class="disp__horas"><input class="input" type="time" data-ini="${d}" value="${esc(f ? hora(f.horaInicio) : "08:00")}" aria-label="Início, ${DIAS_CURTOS[d]}" ${f ? "" : "disabled"}>
      <span>às</span>
      <input class="input" type="time" data-fim="${d}" value="${esc(f ? hora(f.horaFim) : "17:00")}" aria-label="Fim, ${DIAS_CURTOS[d]}" ${f ? "" : "disabled"}></span></div>`;
  }
  alvo.innerHTML = `${multiplas ? '<p class="muted">Alguns dias têm mais de um intervalo. Ao salvar, só o primeiro de cada dia será mantido.</p>' : ""}
    ${linhas}<button class="btn btn--primary mt" type="button" id="disp-salvar">Salvar disponibilidade</button>`;
  $$("input[type=checkbox]", alvo).forEach((c) => c.addEventListener("change", () => {
    $$(`[data-ini="${c.dataset.dia}"],[data-fim="${c.dataset.dia}"]`, alvo).forEach((i) => { i.disabled = !c.checked; });
  }));
  $("#disp-salvar", el).addEventListener("click", async (e) => {
    const botao = e.currentTarget;
    const lista = [];
    for (const c of $$("input[type=checkbox]:checked", alvo)) {
      const d = c.dataset.dia, ini = $(`[data-ini="${d}"]`, alvo).value, fim = $(`[data-fim="${d}"]`, alvo).value;
      if (!ini || !fim || fim <= ini) { toast(`${DIAS_CURTOS[d]}: a hora final deve ser maior que a inicial.`, "erro"); return; }
      lista.push({ diaSemana: Number(d), horaInicio: ini, horaFim: fim });
    }
    setCarregando(botao, true, "Salvando…");
    try { await api.salvarDisponibilidade({ faixas: lista }); toast("Disponibilidade salva."); aoSalvar?.(); }
    catch (err) { toast(err.message, "erro"); }
    finally { setCarregando(botao, false); }
  });
}

export async function blocoDisponibilidadePublica(el, prestadorId) {
  el.innerHTML = "<h2>Disponibilidade</h2><div class=\"skel\"></div>";
  try {
    const { faixas } = await api.disponibilidadePublica(prestadorId);
    el.innerHTML = `<h2>Disponibilidade</h2>${faixas.length
      ? `<ul class="rows">${faixas.map((f) => `<li><span>${esc(DIAS_CURTOS[f.diaSemana])}</span><strong>${esc(hora(f.horaInicio))} às ${esc(hora(f.horaFim))}</strong></li>`).join("")}</ul>`
      : '<p class="muted">O prestador ainda não informou os dias de atendimento.</p>'}`;
  } catch (e) {
    el.innerHTML = `<h2>Disponibilidade</h2><p class="muted">${esc(e.message)}</p>`;
  }
}
