import { api } from "./api.js";

export const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
export const $ = (sel, el = document) => el.querySelector(sel);
export const $$ = (sel, el = document) => [...el.querySelectorAll(sel)];

export const icons = {
  logo: '<svg viewBox="0 0 32 32" aria-hidden="true"><rect width="32" height="32" rx="8" fill="currentColor"/><path d="M9 23l8-8m1-5a4 4 0 015 5l-2 1-3-3 1-2z" stroke="#fff" stroke-width="2.5" fill="none" stroke-linecap="round" stroke-linejoin="round"/></svg>',
  search: '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="M20 20l-4-4"/></svg>',
  pin: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 21s7-6.2 7-11a7 7 0 10-14 0c0 4.8 7 11 7 11z"/><circle cx="12" cy="10" r="2.5"/></svg>',
  check: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12.5l4.5 4.5L19 7.5"/></svg>',
  menu: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 7h16M4 12h16M4 17h16"/></svg>',
  close: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18"/></svg>',
  plus: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 5v14M5 12h14"/></svg>',
  edit: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 20h4L19 9l-4-4L4 16v4z"/></svg>',
  trash: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 7h14M10 7V4h4v3M7 7l1 13h8l1-13"/></svg>',
  wa: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 20l1.3-4.2A8 8 0 118 18.8L4 20z"/></svg>',
};

export function toast(msg, tipo = "ok") {
  const el = document.createElement("div");
  el.className = "toast toast--" + tipo;
  el.setAttribute("role", tipo === "erro" ? "alert" : "status");
  el.textContent = msg;
  $("#toasts").appendChild(el);
  setTimeout(() => el.classList.add("toast--out"), 3800);
  setTimeout(() => el.remove(), 4300);
}

export const moeda = (v) => Number(v).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
export const ROTULO_COBRANCA = { HORA: "/hora", DIARIA: "/diária", FIXO: " fixo", A_COMBINAR: "" };
export function preco(s) {
  if (s.tipoCobranca === "A_COMBINAR" || s.valor == null) return "A combinar";
  return moeda(s.valor) + ROTULO_COBRANCA[s.tipoCobranca];
}
export const iniciais = (nome) => (nome || "?").trim().split(/\s+/).slice(0, 2).map((p) => p[0]).join("").toUpperCase();

export function telefoneMask(input) {
  input.addEventListener("input", () => {
    let d = input.value.replace(/\D/g, "").slice(0, 11);
    if (d.length > 6) d = `(${d.slice(0, 2)}) ${d.slice(2, d.length - 4)}-${d.slice(-4)}`;
    else if (d.length > 2) d = `(${d.slice(0, 2)}) ${d.slice(2)}`;
    else if (d.length) d = `(${d}`;
    input.value = d;
  });
}

/** Mostra erros de validação do backend (campo -> mensagem) nos inputs do formulário. */
export function mostrarErros(form, err) {
  $$(".field__erro", form).forEach((e) => e.remove());
  $$("[aria-invalid]", form).forEach((e) => e.removeAttribute("aria-invalid"));
  const campos = err.campos || {};
  let algum = false;
  for (const [nome, msg] of Object.entries(campos)) {
    const input = form.elements[nome];
    if (!input) continue;
    algum = true;
    input.setAttribute("aria-invalid", "true");
    const p = document.createElement("p");
    p.className = "field__erro";
    p.textContent = msg;
    (input.closest(".field") || input.parentNode).appendChild(p);
  }
  if (!algum) toast(err.message, "erro");
  else $("[aria-invalid]", form)?.focus();
}

export function setCarregando(btn, on, texto) {
  if (on) { btn.dataset.txt = btn.textContent; btn.disabled = true; btn.textContent = texto || "Aguarde…"; }
  else { btn.disabled = false; btn.textContent = btn.dataset.txt || btn.textContent; }
}

/**
 * Campo de cidade com autocompletar (a base tem centenas de cidades).
 * Retorna { el, valor() -> {id,nome,uf}|null, definir(cidade) }.
 */
export function campoCidade({ id = "cidade", rotulo = "Cidade", obrigatorio = true } = {}) {
  const wrap = document.createElement("div");
  wrap.className = "field";
  wrap.innerHTML = `<label for="${id}">${esc(rotulo)}</label>
    <input class="input" id="${id}" name="${id}" list="${id}-lista" autocomplete="off" placeholder="Digite o nome da cidade" ${obrigatorio ? "required" : ""}>
    <datalist id="${id}-lista"></datalist>`;
  const input = $("input", wrap), lista = $("datalist", wrap);
  let opcoes = [], escolhida = null, t;
  const rot = (c) => `${c.nome} – ${c.uf}`;
  const carregar = async (txt) => {
    try {
      opcoes = (await api.cidades(txt)).slice(0, 30);
      lista.innerHTML = opcoes.map((c) => `<option value="${esc(rot(c))}"></option>`).join("");
    } catch { /* sem API: segue sem sugestões */ }
  };
  input.addEventListener("input", () => {
    escolhida = opcoes.find((c) => rot(c) === input.value) || null;
    input.setCustomValidity("");
    clearTimeout(t);
    t = setTimeout(() => carregar(input.value.split("–")[0].trim()), 220);
  });
  input.addEventListener("focus", () => { if (!opcoes.length) carregar(""); });
  return {
    el: wrap, input,
    valor() {
      if (!escolhida) escolhida = opcoes.find((c) => rot(c) === input.value) || null;
      if (!escolhida && input.value) input.setCustomValidity("Escolha uma cidade da lista");
      return escolhida;
    },
    definir(c) { escolhida = c; input.value = c ? rot(c) : ""; },
  };
}

export async function preencherCategorias(select, { todas = false, selecionada } = {}) {
  try {
    const cats = await api.categorias();
    select.innerHTML = (todas ? '<option value="">Todas as categorias</option>' : '<option value="" disabled selected>Selecione</option>') +
      cats.map((c) => `<option value="${c.id}">${esc(c.nome)}</option>`).join("");
    if (selecionada) select.value = String(selecionada);
    return cats;
  } catch {
    select.innerHTML = '<option value="">Indisponível</option>';
    return [];
  }
}

export function modal({ titulo, corpo, onFechar }) {
  const bg = document.createElement("div");
  bg.className = "modal";
  bg.innerHTML = `<div class="modal__box" role="dialog" aria-modal="true" aria-label="${esc(titulo)}">
    <div class="modal__head"><h2>${esc(titulo)}</h2><button class="icon-btn" type="button" aria-label="Fechar">${icons.close}</button></div>
    <div class="modal__body"></div></div>`;
  $(".modal__body", bg).appendChild(corpo);
  const fechar = () => { bg.remove(); document.removeEventListener("keydown", esc_); document.body.classList.remove("no-scroll"); onFechar?.(); };
  const esc_ = (e) => e.key === "Escape" && fechar();
  document.addEventListener("keydown", esc_);
  bg.addEventListener("click", (e) => e.target === bg && fechar());
  $(".icon-btn", bg).addEventListener("click", fechar);
  document.body.appendChild(bg);
  document.body.classList.add("no-scroll");
  $("input,select,textarea", bg)?.focus();
  return { fechar };
}
