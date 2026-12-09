import { api } from "./api.js";
import { $, esc, toast, setCarregando } from "./ui.js";

const TAMANHO_MAXIMO = 5 * 1024 * 1024;
const EXTENSOES = ["jpg", "jpeg", "png", "pdf"];
const SELO = {
  EM_ANALISE: ["Em análise", "blue"],
  APROVADO: ["Aprovado", "green"],
  REJEITADO: ["Rejeitado", "red"],
};
const TIPOS = { CPF: "CPF (foto ou imagem do documento)", RG: "RG", CNH: "CNH", OUTRO: "Outro documento com foto" };

const quando = (iso) => new Date(iso).toLocaleString("pt-BR", { dateStyle: "short", timeStyle: "short" });

export async function blocoDocumento(el, aoMudar) {
  const ouvir = () => { if (el.dataset.semPerfil) carregar(el, aoMudar, false); };
  window.addEventListener("painel-mudou", ouvir);
  window.addEventListener("hashchange", () => window.removeEventListener("painel-mudou", ouvir), { once: true });
  await carregar(el, aoMudar, true);
}

async function carregar(el, aoMudar, primeira) {
  if (primeira) el.innerHTML = '<h2>Documento de identificação</h2><div class="skel"></div>';
  let perfil = null;
  try { perfil = await api.perfil(); } catch (e) { if (e.status !== 404) { erro(el, e); return; } }
  if (!perfil) {
    el.dataset.semPerfil = "1";
    el.innerHTML = `<h2>Documento de identificação</h2>
      <p class="muted">Primeiro clique em <strong>Salvar perfil</strong>, no quadro ao lado. Assim que o perfil for salvo, o envio do CPF aparece aqui.</p>`;
    return;
  }
  delete el.dataset.semPerfil;
  let doc = null;
  try { doc = await api.documento(); } catch (e) { if (e.status !== 404) { erro(el, e); return; } }
  desenhar(el, doc, aoMudar);
}

function erro(el, e) {
  el.innerHTML = `<h2>Documento de identificação</h2><p class="field__erro">${esc(e.message)}</p>`;
}

function desenhar(el, doc, aoMudar) {
  const [rotulo, cor] = SELO[doc?.status] || ["Não enviado", "gray"];
  const podeEnviar = !doc || doc.status === "REJEITADO";
  el.innerHTML = `<div class="card__head"><h2>Documento de identificação</h2><span class="badge badge--${cor}">${esc(rotulo)}</span></div>
    ${doc ? `<p class="muted">${esc(TIPOS[doc.tipoDocumento] || doc.tipoDocumento)} enviado em ${esc(quando(doc.enviadoEm))}.</p>` : ""}
    ${doc?.status === "EM_ANALISE" ? '<p class="hint">Recebemos o seu documento. A equipe vai analisá-lo e o resultado aparece aqui.</p>' : ""}
    ${doc?.status === "APROVADO" ? '<p class="hint">Identidade verificada. Seu perfil exibe o selo de verificação.</p>' : ""}
    ${doc?.status === "REJEITADO" ? `<p class="notice" role="alert"><strong>Documento rejeitado.</strong> Motivo: ${esc(doc.motivoRejeicao)}. Envie um novo arquivo abaixo.</p>` : ""}
    ${podeEnviar ? `<form id="form-doc" novalidate>
      <p class="hint">Seu documento é usado somente para confirmar a sua identidade. Ele fica guardado com acesso restrito à equipe administradora e nunca aparece no seu perfil público.</p>
      <div class="field"><label for="doc-tipo">Tipo de documento</label>
        <select class="input" id="doc-tipo" name="tipo">${Object.entries(TIPOS).map(([v, t]) => `<option value="${v}">${esc(t)}</option>`).join("")}</select></div>
      <div class="field"><label for="doc-arquivo">Arquivo (JPG, PNG ou PDF, até 5 MB)</label>
        <input class="input" id="doc-arquivo" name="arquivo" type="file" accept=".jpg,.jpeg,.png,.pdf,image/jpeg,image/png,application/pdf"></div>
      <label class="check"><input type="checkbox" name="consentimento"><span>Li o aviso de privacidade e autorizo o uso do documento para verificar minha identidade.</span></label>
      <p class="field__erro" id="doc-erro" role="alert" hidden></p>
      <button class="btn btn--primary btn--block" type="submit">${doc ? "Enviar novo documento" : "Enviar documento"}</button>
    </form>` : ""}`;
  const form = $("#form-doc", el);
  if (!form) return;
  const mostrar = (msg) => { const p = $("#doc-erro", el); p.textContent = msg; p.hidden = !msg; };
  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    mostrar("");
    const arquivo = form.arquivo.files[0];
    if (!arquivo) return mostrar("Selecione o arquivo do documento.");
    const extensao = arquivo.name.split(".").pop().toLowerCase();
    if (!EXTENSOES.includes(extensao)) return mostrar("Formato inválido. Envie JPG, PNG ou PDF.");
    if (arquivo.size > TAMANHO_MAXIMO) return mostrar("O arquivo deve ter até 5 MB.");
    if (!form.consentimento.checked) return mostrar("Marque a autorização para enviar o documento.");
    const dados = new FormData();
    dados.append("tipo", form.tipo.value);
    dados.append("consentimento", "true");
    dados.append("arquivo", arquivo);
    const botao = $("button[type=submit]", form);
    setCarregando(botao, true, "Enviando…");
    try {
      const novo = await api.enviarDocumento(dados);
      toast("Documento enviado. Agora ele está em análise.");
      desenhar(el, novo, aoMudar);
      aoMudar?.();
    } catch (err) {
      mostrar(err.message);
      setCarregando(botao, false);
    }
  });
}
