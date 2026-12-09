import { api, ApiError, sessao } from "./api.js";
import { $, $$, esc, icons, toast, preco, iniciais, telefoneMask, mostrarErros, setCarregando, campoCidade, preencherCategorias, modal } from "./ui.js";
import { agendarBloco, blocoDisponibilidade, blocoDisponibilidadePublica } from "./agenda.js";
import { blocoDocumento } from "./documento.js";

export const irPara = (rota) => { location.hash = rota; };

async function buscar(filtros) {
  const lista = await api.buscarPrestadores(filtros);
  return Array.isArray(lista) ? lista : lista.content || [];
}

const aPartirDe = (p) => {
  if (p.aPartirDe) return p.aPartirDe;
  const com = (p.servicos || []).filter((s) => s.valor != null);
  if (!com.length) return (p.servicos || []).length ? "Valor a combinar" : "";
  const m = com.reduce((a, b) => (a.valor <= b.valor ? a : b));
  return "a partir de " + preco(m);
};

const cardPrestador = (p) => `
  <a class="pcard" href="#/prestador/${p.id}">
    <span class="avatar" aria-hidden="true">${esc(iniciais(p.nome))}</span>
    <span class="pcard__main">
      <span class="pcard__nome">${esc(p.nome)} ${p.verificado ? `<span class="verif">${icons.check}verificado</span>` : ""}</span>
      <span class="pcard__sub">${esc(p.categoriaNome)} · ${esc(p.cidadeNome)}</span>
      <span class="pcard__preco">${esc(aPartirDe(p))}</span>
    </span>
    <span class="pcard__go" aria-hidden="true">›</span>
  </a>`;

export async function inicio(root) {
  root.innerHTML = `
    <section class="hero">
      <div class="container hero__in">
        <div class="hero__txt">
          <p class="eyebrow">Serviços do interior</p>
          <h1>Encontre quem resolve, <span>perto de você</span></h1>
          <p class="lead">Eletricistas, encanadores, pedreiros, babás, diaristas e mais, com identidade verificada.</p>
        </div>
        <form class="searchbox" id="busca" novalidate>
          <div class="field"><label for="categoria">Categoria</label><select class="input" id="categoria" name="categoria"></select></div>
          <div id="slot-cidade"></div>
          <button class="btn btn--primary btn--lg" type="submit">${icons.search}Buscar prestadores</button>
        </form>
      </div>
    </section>
    <section class="container section">
      <h2 class="section__t">Categorias populares</h2>
      <div class="chips" id="chips" aria-label="Categorias"></div>
    </section>
    <section class="container section">
      <h2 class="section__t">Como funciona</h2>
      <ol class="steps">
        <li><span class="steps__n">1</span><div><h3>Busque</h3><p>Escolha a categoria e a sua cidade.</p></div></li>
        <li><span class="steps__n">2</span><div><h3>Compare</h3><p>Veja perfil, valores e região atendida.</p></div></li>
        <li><span class="steps__n">3</span><div><h3>Combine</h3><p>Fale direto com o prestador. Sem taxas.</p></div></li>
      </ol>
    </section>
    <section class="container section">
      <div class="cta">
        <div><h2>Você presta serviços?</h2><p>Crie seu perfil grátis e apareça para quem procura na sua cidade.</p></div>
        <a class="btn btn--light" href="#/cadastro?tipo=PRESTADOR">Quero ser prestador</a>
      </div>
    </section>`;
  const cidade = campoCidade({ obrigatorio: false });
  $("#slot-cidade", root).appendChild(cidade.el);
  const cats = await preencherCategorias($("#categoria", root), { todas: true });
  $("#chips", root).innerHTML = cats.map((c) => `<a class="chip" href="#/buscar?categoriaId=${c.id}">${esc(c.nome)}</a>`).join("") ||
    '<p class="muted">Não foi possível carregar as categorias. Verifique a API.</p>';
  $("#busca", root).addEventListener("submit", (e) => {
    e.preventDefault();
    const c = cidade.valor();
    if (!$("#cidade", root).reportValidity()) return;
    const p = new URLSearchParams();
    if ($("#categoria", root).value) p.set("categoriaId", $("#categoria", root).value);
    if (c) { p.set("cidadeId", c.id); p.set("cidade", c.nome); }
    irPara("/buscar?" + p);
  });
}

export async function resultados(root, { query }) {
  root.innerHTML = `<div class="container page">
    <div class="page__head"><h1 id="titulo">Prestadores</h1><p class="muted" id="contagem" aria-live="polite">Buscando…</p></div>
    <form class="filters" id="filtros" novalidate>
      <div class="field"><label for="categoria">Categoria</label><select class="input" id="categoria"></select></div>
      <div id="slot-cidade"></div>
      <button class="btn btn--primary" type="submit">Filtrar</button>
    </form>
    <div id="lista" class="plist"><div class="skel"></div><div class="skel"></div><div class="skel"></div></div></div>`;
  const cidade = campoCidade({ obrigatorio: false });
  $("#slot-cidade", root).appendChild(cidade.el);
  if (query.cidade) cidade.input.value = query.cidade;
  const cats = await preencherCategorias($("#categoria", root), { todas: true, selecionada: query.categoriaId });
  $("#filtros", root).addEventListener("submit", (e) => {
    e.preventDefault();
    if (!$("#cidade", root).reportValidity()) return;
    const c = cidade.valor(), p = new URLSearchParams();
    if ($("#categoria", root).value) p.set("categoriaId", $("#categoria", root).value);
    if (c) { p.set("cidadeId", c.id); p.set("cidade", c.nome); }
    irPara("/buscar?" + p);
  });
  const catNome = cats.find((c) => String(c.id) === query.categoriaId)?.nome;
  $("#titulo", root).textContent = [catNome || "Todos os prestadores", query.cidade].filter(Boolean).join(" · ");
  try {
    const lista = await buscar({ categoriaId: query.categoriaId, cidadeId: query.cidadeId });
    $("#contagem", root).textContent = lista.length === 1 ? "1 resultado" : lista.length + " resultados";
    $("#lista", root).innerHTML = lista.length ? lista.map(cardPrestador).join("") :
      `<div class="empty"><h2>Nenhum prestador encontrado</h2><p>Tente outra cidade ou veja todas as categorias.</p><a class="btn btn--ghost" href="#/buscar">Limpar filtros</a></div>`;
  } catch (e) {
    $("#contagem", root).textContent = "";
    $("#lista", root).innerHTML = `<div class="empty"><h2>Não foi possível buscar</h2><p>${esc(e.message)}</p></div>`;
  }
}

export async function perfilPublico(root, { params }) {
  root.innerHTML = `<div class="container page page--narrow"><div class="skel"></div><div class="skel"></div></div>`;
  let p;
  try { p = await api.prestador(params.id); }
  catch (e) {
    root.innerHTML = `<div class="container page page--narrow"><div class="empty"><h2>Perfil não encontrado</h2><p>${esc(e.message)}</p><a class="btn btn--ghost" href="#/buscar">Voltar à busca</a></div></div>`;
    return;
  }
  const servs = p.servicos || [];
  const zap = p.whatsapp ? String(p.whatsapp).replace(/\D/g, "") : "";
  const linkZap = (servico) => {
    const assunto = servico ? ` e quero saber mais sobre o serviço "${servico}"` : "";
    return `https://wa.me/${zap}?text=${encodeURIComponent(`Olá, ${p.nome}! Vi seu perfil no Chama Aí${assunto}.`)}`;
  };
  root.innerHTML = `<div class="container page page--narrow">
    <a class="back" href="javascript:history.back()">‹ Voltar</a>
    <section class="card profile">
      <span class="avatar avatar--lg" aria-hidden="true">${esc(iniciais(p.nome))}</span>
      <div><h1>${esc(p.nome)}</h1>
        ${p.verificado ? `<p class="verif verif--lg">${icons.check}Identidade verificada</p>` : ""}
        <p class="muted">${esc(p.categoriaNome)} · ${esc(p.cidadeNome)}</p></div>
    </section>
    ${p.descricao ? `<section class="card"><h2>Sobre</h2><p class="desc">${esc(p.descricao)}</p>${p.regiaoAtendida ? `<p class="muted mt">${icons.pin}Atende: ${esc(p.regiaoAtendida)}</p>` : ""}</section>` : ""}
    <section class="card"><h2>Serviços e valores</h2>
      ${servs.length ? `<ul class="rows">${servs.map((s) => `<li><span>${esc(s.nome)}</span><strong>${esc(preco(s))}</strong></li>`).join("")}</ul>` : '<p class="muted">Nenhum serviço cadastrado ainda.</p>'}
    </section>
    <section class="card" id="card-disp-publica"></section>
    <section class="card" id="card-contato">
      <h2>Contato</h2>
      ${zap ? `${servs.length ? `<div class="field"><label for="zap-serv">Falar sobre o serviço</label>
          <select class="input" id="zap-serv">${servs.map((s) => `<option value="${esc(s.nome)}">${esc(s.nome)}</option>`).join("")}</select></div>` : ""}
        <a class="btn btn--wa btn--lg" id="zap-link" target="_blank" rel="noopener" href="${esc(linkZap(servs[0]?.nome))}">${icons.wa}Chamar no WhatsApp</a>` :
        '<p class="muted">Este prestador não exibe o WhatsApp. Use o agendamento abaixo.</p>'}
    </section>
    <section class="card" id="card-agendar"></section></div>`;
  $("#zap-serv", root)?.addEventListener("change", (e) => { $("#zap-link", root).href = linkZap(e.target.value); });
  blocoDisponibilidadePublica($("#card-disp-publica", root), p.id);
  agendarBloco($("#card-agendar", root), p);
}

export function login(root, { query }) {
  root.innerHTML = `<div class="container auth">
    <div class="card auth__card">
      <h1>Entrar</h1><p class="muted">Acesse sua conta para gerenciar seus serviços.</p>
      <form id="f" novalidate>
        <div class="field"><label for="email">E-mail</label><input class="input" id="email" name="email" type="email" autocomplete="email" required></div>
        <div class="field"><label for="senha">Senha</label><input class="input" id="senha" name="senha" type="password" autocomplete="current-password" required></div>
        <p class="field__erro" id="erro" role="alert" hidden></p>
        <button class="btn btn--primary btn--block btn--lg" type="submit">Entrar</button>
      </form>
      <p class="auth__alt">Não tem conta? <a href="#/cadastro">Cadastre-se</a></p>
    </div></div>`;
  const f = $("#f", root), erro = $("#erro", root);
  f.addEventListener("submit", async (e) => {
    e.preventDefault(); erro.hidden = true;
    if (!f.reportValidity()) return;
    const btn = $("button", f); setCarregando(btn, true, "Entrando…");
    try {
      const t = await api.login({ email: f.email.value, senha: f.senha.value });
      sessao.salvar({ token: t.token, tipo: t.tipo, nome: "", email: f.email.value });
      try { const u = await api.eu(); sessao.salvar({ token: t.token, tipo: t.tipo, nome: u.nome, email: u.email }); } catch {}
      window.dispatchEvent(new Event("sessao-mudou"));
      irPara(query.voltar || (t.tipo === "PRESTADOR" ? "/painel" : t.tipo === "ADMIN" ? "/admin" : "/"));
    } catch (err) { erro.textContent = err.message; erro.hidden = false; setCarregando(btn, false); }
  });
}

export function cadastro(root, { query }) {
  let tipo = query.tipo === "PRESTADOR" ? "PRESTADOR" : "CONTRATANTE";
  root.innerHTML = `<div class="container auth">
    <div class="card auth__card">
      <h1>Criar conta</h1><p class="muted">Leva menos de 2 minutos.</p>
      <div class="seg" role="radiogroup" aria-label="Tipo de conta">
        <button type="button" role="radio" data-t="CONTRATANTE">Contratante</button>
        <button type="button" role="radio" data-t="PRESTADOR">Prestador</button>
      </div>
      <form id="f" novalidate>
        <div class="field"><label for="nome">Nome completo</label><input class="input" id="nome" name="nome" autocomplete="name" maxlength="120" required></div>
        <div class="field"><label for="email">E-mail</label><input class="input" id="email" name="email" type="email" autocomplete="email" maxlength="150" required></div>
        <div class="field"><label for="telefoneWhatsapp">WhatsApp</label><input class="input" id="telefoneWhatsapp" name="telefoneWhatsapp" type="tel" inputmode="tel" autocomplete="tel" placeholder="(83) 90000-0000" required></div>
        <div id="slot-cidade"></div>
        <div class="field"><label for="senha">Senha <span class="muted">(mín. 8 caracteres)</span></label><input class="input" id="senha" name="senha" type="password" autocomplete="new-password" minlength="8" maxlength="72" required></div>
        <p class="hint" id="dica-prestador" hidden>Depois de criar a conta, você monta seu perfil, cadastra seus serviços e envia o documento de identificação para a verificação.</p>
        <button class="btn btn--primary btn--block btn--lg" type="submit">Criar conta</button>
      </form>
      <p class="auth__alt">Já tenho conta. <a href="#/login">Entrar</a></p>
    </div></div>`;
  const f = $("#f", root), cidade = campoCidade();
  $("#slot-cidade", root).appendChild(cidade.el);
  telefoneMask(f.telefoneWhatsapp);
  const marcar = () => { $$(".seg button", root).forEach((b) => b.setAttribute("aria-checked", b.dataset.t === tipo)); $("#dica-prestador", root).hidden = tipo !== "PRESTADOR"; };
  $$(".seg button", root).forEach((b) => b.addEventListener("click", () => { tipo = b.dataset.t; marcar(); }));
  marcar();
  f.addEventListener("submit", async (e) => {
    e.preventDefault();
    const c = cidade.valor();
    if (!f.reportValidity()) return;
    const btn = $("button[type=submit]", f); setCarregando(btn, true, "Criando…");
    try {
      await api.cadastrar({ nome: f.nome.value, email: f.email.value, senha: f.senha.value, telefoneWhatsapp: f.telefoneWhatsapp.value, cidadeId: c.id, tipo });
      const t = await api.login({ email: f.email.value, senha: f.senha.value });
      sessao.salvar({ token: t.token, tipo: t.tipo, nome: f.nome.value.trim(), email: f.email.value });
      window.dispatchEvent(new Event("sessao-mudou"));
      toast("Conta criada! Bem-vindo(a).");
      irPara(tipo === "PRESTADOR" ? "/painel?etapa=documento" : "/");
    } catch (err) { mostrarErros(f, err); setCarregando(btn, false); }
  });
}

const STATUS = { RASCUNHO: ["Rascunho", "gray"], PUBLICADO: ["Publicado", "green"], SUSPENSO: ["Suspenso", "red"] };

const avisarMudanca = () => window.dispatchEvent(new Event("painel-mudou"));

async function blocoChecklist(el) {
  const ler = (promessa) => promessa.then((d) => d, () => null);
  const atualizar = async () => {
    const [perfil, servicos, documento, disp] = await Promise.all([
      ler(api.perfil()), ler(api.servicos()), ler(api.documento()), ler(api.disponibilidade())]);
    const passos = [
      ["Criar o perfil", !!perfil],
      ["Cadastrar ao menos um serviço", !!servicos?.length],
      ["Enviar o documento de identificação", !!documento],
      ["Documento aprovado pela equipe", documento?.status === "APROVADO"],
      ["Definir a disponibilidade", !!disp?.faixas?.length],
    ];
    const prontos = passos.filter((x) => x[1]).length;
    el.innerHTML = `<div class="card__head"><h2>Primeiros passos</h2><span class="badge badge--${prontos === passos.length ? "green" : "blue"}">${prontos} de ${passos.length}</span></div>
      <ul class="checklist">${passos.map(([txt, ok]) => `<li class="${ok ? "checklist--ok" : ""}"><span class="checklist__ico" aria-hidden="true">${ok ? icons.check : ""}</span><span>${esc(txt)}${ok ? '<span class="sr-only"> (concluído)</span>' : ""}</span></li>`).join("")}</ul>
      <p class="muted mt">${perfil?.status === "PUBLICADO" ? "Seu perfil está publicado e aparece na busca." : "Seu perfil aparece na busca assim que o documento for aprovado e houver ao menos um serviço."}</p>`;
  };
  const ouvir = () => atualizar();
  window.addEventListener("painel-mudou", ouvir);
  window.addEventListener("hashchange", () => window.removeEventListener("painel-mudou", ouvir), { once: true });
  await atualizar();
}

export async function painel(root, { query }) {
  const s = sessao.ler();
  root.innerHTML = `<div class="container page">
    <div class="page__head"><h1>Olá${s?.nome ? ", " + esc(s.nome.split(" ")[0]) : ""}</h1><p class="muted">Gerencie seu perfil, seus serviços, sua verificação e sua agenda.</p></div>
    <section class="card" id="card-check"><div class="skel"></div></section>
    <div class="grid2 mt">
      <section class="card" id="card-perfil"><div class="skel"></div></section>
      <section class="card" id="card-serv"><div class="skel"></div></section>
    </div>
    <div class="grid2 mt">
      <section class="card" id="card-doc"><div class="skel"></div></section>
      <section class="card" id="card-disp"><div class="skel"></div></section>
    </div></div>`;
  await Promise.all([
    blocoChecklist($("#card-check", root)),
    blocoPerfil($("#card-perfil", root)),
    blocoServicos($("#card-serv", root)),
    blocoDocumento($("#card-doc", root), avisarMudanca),
    blocoDisponibilidade($("#card-disp", root), avisarMudanca),
  ]);
  if (query?.etapa === "documento") $("#card-doc", root).scrollIntoView({ behavior: "smooth", block: "start" });
}

async function blocoPerfil(el) {
  let perfil = null;
  try { perfil = await api.perfil(); } catch (e) { if (e.status !== 404) { el.innerHTML = `<h2>Meu perfil</h2><p class="field__erro">${esc(e.message)}</p>`; return; } }
  el.innerHTML = `<div class="card__head"><h2>Meu perfil</h2><span class="badge" id="status"></span></div>
    <p class="hint" id="aviso"></p>
    <form id="f" novalidate>
      <div class="field"><label for="categoriaId">Categoria</label><select class="input" id="categoriaId" name="categoriaId" required></select></div>
      <div id="slot-cidade"></div>
      <div class="field"><label for="descricao">Descrição</label><textarea class="input" id="descricao" name="descricao" rows="4" maxlength="1000" placeholder="Conte o que você faz e sua experiência"></textarea></div>
      <div class="field"><label for="regiaoAtendida">Região atendida</label><input class="input" id="regiaoAtendida" name="regiaoAtendida" maxlength="200" placeholder="Ex.: cidade e sítios próximos"></div>
      <label class="check"><input type="checkbox" name="exibirWhatsapp" checked><span>Exibir meu WhatsApp no perfil público</span></label>
      <button class="btn btn--primary btn--block" type="submit">Salvar perfil</button>
    </form>`;
  const f = $("#f", el), cidade = campoCidade();
  $("#slot-cidade", el).appendChild(cidade.el);
  await preencherCategorias(f.categoriaId, { selecionada: perfil?.categoriaId });
  const pintarStatus = (p) => {
    const [txt, cor] = STATUS[p?.status] || ["Não criado", "gray"];
    $("#status", el).textContent = txt; $("#status", el).className = "badge badge--" + cor;
    $("#aviso", el).textContent = !p ? "Preencha seu perfil para começar. Ele fica visível a partir da verificação de identidade."
      : p.status === "PUBLICADO" ? "Seu perfil está visível para os contratantes."
      : p.status === "SUSPENSO" ? "Seu perfil está suspenso. Entre em contato com a equipe."
      : "Seu perfil será publicado depois da verificação de identidade pela equipe.";
  };
  if (perfil) {
    cidade.input.value = perfil.cidadeNome;
    f.descricao.value = perfil.descricao || ""; f.regiaoAtendida.value = perfil.regiaoAtendida || "";
    f.exibirWhatsapp.checked = perfil.exibirWhatsapp;
    cidade.definir({ id: perfil.cidadeId, nome: perfil.cidadeNome, uf: "" });
    cidade.input.value = perfil.cidadeNome;
  }
  pintarStatus(perfil);
  f.addEventListener("submit", async (e) => {
    e.preventDefault();
    const c = cidade.valor();
    if (!f.reportValidity()) return;
    const btn = $("button[type=submit]", f); setCarregando(btn, true, "Salvando…");
    try {
      const body = { categoriaId: Number(f.categoriaId.value), cidadeId: c.id, descricao: f.descricao.value, regiaoAtendida: f.regiaoAtendida.value, exibirWhatsapp: f.exibirWhatsapp.checked };
      perfil = await api.salvarPerfil(body); pintarStatus(perfil); toast("Perfil salvo.");
      avisarMudanca();
    } catch (err) { mostrarErros(f, err); }
    setCarregando(btn, false);
  });
}

async function blocoServicos(el) {
  el.innerHTML = `<div class="card__head"><h2>Meus serviços</h2><button class="btn btn--ghost btn--sm" id="novo" type="button">${icons.plus}Adicionar</button></div>
    <div id="lista"></div>`;
  const lista = $("#lista", el);
  const carregar = async () => {
    try {
      const itens = await api.servicos();
      lista.innerHTML = itens.length ? `<ul class="rows rows--actions">${itens.map((s) => `
        <li><span class="rows__main"><span>${esc(s.nome)}</span><strong>${esc(preco(s))}</strong></span>
          <span class="rows__btns"><button class="icon-btn" data-ed="${s.id}" aria-label="Editar ${esc(s.nome)}">${icons.edit}</button>
          <button class="icon-btn icon-btn--danger" data-rm="${s.id}" aria-label="Remover ${esc(s.nome)}">${icons.trash}</button></span></li>`).join("")}</ul>`
        : '<p class="muted">Nenhum serviço ainda. Adicione o primeiro para mostrar seus valores.</p>';
      $$("[data-ed]", lista).forEach((b) => b.addEventListener("click", () => formServico(itens.find((i) => String(i.id) === b.dataset.ed), carregar)));
      $$("[data-rm]", lista).forEach((b) => b.addEventListener("click", async () => {
        const it = itens.find((i) => String(i.id) === b.dataset.rm);
        if (!confirm(`Remover "${it.nome}"?`)) return;
        try { await api.removerServico(it.id); toast("Serviço removido."); carregar(); avisarMudanca(); } catch (e) { toast(e.message, "erro"); }
      }));
    } catch (e) { lista.innerHTML = `<p class="field__erro">${esc(e.message)}</p>`; }
  };
  $("#novo", el).addEventListener("click", () => formServico(null, carregar));
  await carregar();
}

function formServico(servico, aoSalvar) {
  const corpo = document.createElement("form");
  corpo.noValidate = true;
  corpo.innerHTML = `
    <div class="field"><label for="nome">Nome do serviço</label><input class="input" id="nome" name="nome" maxlength="100" required placeholder="Ex.: Instalação de tomadas"></div>
    <div class="field"><label for="tipoCobranca">Tipo de cobrança</label>
      <select class="input" id="tipoCobranca" name="tipoCobranca"><option value="HORA">Por hora</option><option value="DIARIA">Por diária</option><option value="FIXO">Valor fixo</option><option value="A_COMBINAR">A combinar</option></select></div>
    <div class="field" id="f-valor"><label for="valor">Valor (R$)</label><input class="input" id="valor" name="valor" inputmode="decimal" placeholder="80,00"></div>
    <button class="btn btn--primary btn--block" type="submit">${servico ? "Salvar alterações" : "Adicionar serviço"}</button>`;
  const m = modal({ titulo: servico ? "Editar serviço" : "Novo serviço", corpo });
  const tipo = corpo.tipoCobranca, valor = corpo.valor;
  const sync = () => { $("#f-valor", corpo).hidden = tipo.value === "A_COMBINAR"; };
  tipo.addEventListener("change", sync);
  if (servico) { corpo.nome.value = servico.nome; tipo.value = servico.tipoCobranca; valor.value = servico.valor != null ? String(servico.valor).replace(".", ",") : ""; }
  sync();
  corpo.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!corpo.nome.value.trim()) return mostrarErros(corpo, new ApiError(400, "", { nome: "Informe o nome do serviço" }));
    let v = null;
    if (tipo.value !== "A_COMBINAR") {
      v = Number(valor.value.replace(/\./g, "").replace(",", "."));
      if (!(v > 0)) return mostrarErros(corpo, new ApiError(400, "", { valor: "Informe um valor maior que zero" }));
    }
    const btn = $("button[type=submit]", corpo); setCarregando(btn, true, "Salvando…");
    try {
      const body = { nome: corpo.nome.value, tipoCobranca: tipo.value, valor: v };
      servico ? await api.atualizarServico(servico.id, body) : await api.criarServico(body);
      m.fechar(); toast("Serviço salvo."); aoSalvar(); avisarMudanca();
    } catch (err) { mostrarErros(corpo, err); setCarregando(btn, false); }
  });
}

export async function conta(root) {
  root.innerHTML = `<div class="container page page--narrow"><div class="card" id="c"><div class="skel"></div></div></div>`;
  try {
    const u = await api.eu();
    const tipo = { CONTRATANTE: "Contratante", PRESTADOR: "Prestador", ADMIN: "Administrador" }[u.tipo] || u.tipo;
    $("#c", root).innerHTML = `<h1>Minha conta</h1><ul class="rows"><li><span>Nome</span><strong>${esc(u.nome)}</strong></li><li><span>E-mail</span><strong>${esc(u.email)}</strong></li><li><span>Tipo</span><strong>${esc(tipo)}</strong></li></ul>
      <button class="btn btn--ghost btn--block mt" id="sair" type="button">Sair da conta</button>`;
    $("#sair", root).addEventListener("click", () => { sessao.limpar(); window.dispatchEvent(new Event("sessao-mudou")); irPara("/"); toast("Você saiu da conta."); });
  } catch (e) { $("#c", root).innerHTML = `<p class="field__erro">${esc(e.message)}</p>`; }
}

export function naoEncontrada(root) {
  root.innerHTML = `<div class="container page page--narrow"><div class="empty"><h1>Página não encontrada</h1><a class="btn btn--primary" href="#/">Ir para o início</a></div></div>`;
}
