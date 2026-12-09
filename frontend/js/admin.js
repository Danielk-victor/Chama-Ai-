import { api } from "./api.js";
import { $, $$, esc, toast, modal, setCarregando } from "./ui.js";

const ABAS = [
  ["EM_ANALISE", "Em análise"],
  ["APROVADO", "Aprovados"],
  ["REJEITADO", "Rejeitados"],
];
const TIPOS = { CPF: "CPF", RG: "RG", CNH: "CNH", OUTRO: "Outro documento" };

const quando = (iso) => new Date(iso).toLocaleString("pt-BR", { dateStyle: "short", timeStyle: "short" });

export async function verificacao(root) {
  let aba = "EM_ANALISE";
  root.innerHTML = `<div class="container page page--narrow">
    <div class="page__head"><h1>Verificação de documentos</h1>
      <p class="muted">Analise os documentos enviados pelos prestadores. Aprovar publica o perfil na busca.</p></div>
    <div class="seg seg--tabs" role="tablist" aria-label="Situação do documento">
      ${ABAS.map(([v, t]) => `<button type="button" role="tab" data-aba="${v}" aria-selected="${v === aba}">${esc(t)}</button>`).join("")}
    </div>
    <div id="lista" class="mt"><div class="skel"></div><div class="skel"></div></div></div>`;
  const pagina = $(".page", root);
  const lista = $("#lista", root);

  async function carregar() {
    $$("[data-aba]", root).forEach((b) => b.setAttribute("aria-selected", b.dataset.aba === aba));
    let docs;
    try { docs = await api.documentosAdmin(aba); }
    catch (e) { lista.innerHTML = `<div class="empty"><p>${esc(e.message)}</p></div>`; return; }
    if (!docs.length) {
      lista.innerHTML = `<div class="empty"><h2>Nada por aqui</h2><p>${aba === "EM_ANALISE" ? "Nenhum documento aguardando análise." : "Nenhum documento nesta situação."}</p></div>`;
      return;
    }
    lista.innerHTML = docs.map((d) => `<article class="card ag" data-id="${esc(d.id)}">
      <div class="ag__top"><div><strong>${esc(d.prestadorNome)}</strong>
        <p class="muted">${esc(d.categoriaNome)} · ${esc(d.prestadorEmail)}</p></div></div>
      <p class="ag__quando">${esc(TIPOS[d.tipoDocumento] || d.tipoDocumento)} · enviado em ${esc(quando(d.enviadoEm))}</p>
      ${d.motivoRejeicao ? `<p class="muted desc">Motivo: ${esc(d.motivoRejeicao)}</p>` : ""}
      <div class="ag__acoes">
        <button class="btn btn--ghost btn--sm" type="button" data-acao="ver">Ver documento</button>
        ${d.status === "EM_ANALISE" ? `<button class="btn btn--primary btn--sm" type="button" data-acao="aprovar">Aprovar</button>
        <button class="btn btn--ghost btn--sm" type="button" data-acao="rejeitar">Rejeitar</button>` : ""}
      </div></article>`).join("");
  }

  async function ver(botao, id) {
    const janela = window.open("about:blank", "_blank");
    if (!janela) { toast("Permita pop-ups deste site para ver o documento.", "erro"); return; }
    setCarregando(botao, true, "Abrindo…");
    try {
      const arquivo = await api.arquivoDocumento(id);
      const url = URL.createObjectURL(arquivo);
      janela.location.href = url;
      setTimeout(() => URL.revokeObjectURL(url), 60000);
    } catch (e) {
      janela.close();
      toast(e.message, "erro");
    }
    setCarregando(botao, false);
  }

  function rejeitar(id) {
    const corpo = document.createElement("form");
    corpo.noValidate = true;
    corpo.innerHTML = `<div class="field"><label for="motivo">Motivo da rejeição</label>
        <textarea class="input" id="motivo" name="motivo" rows="3" maxlength="300" placeholder="Ex.: foto ilegível, documento sem foto…"></textarea></div>
      <button class="btn btn--primary btn--block" type="submit">Rejeitar documento</button>`;
    const m = modal({ titulo: "Rejeitar documento", corpo });
    corpo.addEventListener("submit", async (e) => {
      e.preventDefault();
      const motivo = corpo.motivo.value.trim();
      if (!motivo) { toast("Informe o motivo da rejeição.", "erro"); return; }
      const botao = $("button[type=submit]", corpo);
      setCarregando(botao, true, "Enviando…");
      try {
        await api.rejeitarDocumento(id, motivo);
        m.fechar();
        toast("Documento rejeitado.");
        await carregar();
      } catch (err) {
        toast(err.message, "erro");
        setCarregando(botao, false);
      }
    });
  }

  pagina.addEventListener("click", async (e) => {
    const abaBtn = e.target.closest("[data-aba]");
    if (abaBtn) { aba = abaBtn.dataset.aba; await carregar(); return; }
    const b = e.target.closest("[data-acao]");
    if (!b) return;
    const id = Number(b.closest("[data-id]").dataset.id);
    if (b.dataset.acao === "ver") return ver(b, id);
    if (b.dataset.acao === "rejeitar") return rejeitar(id);
    if (b.dataset.acao === "aprovar") {
      if (!window.confirm("Aprovar este documento e publicar o perfil do prestador?")) return;
      b.disabled = true;
      try { await api.aprovarDocumento(id); toast("Documento aprovado. Perfil publicado."); }
      catch (err) { toast(err.message, "erro"); }
      await carregar();
    }
  });
  await carregar();
}
