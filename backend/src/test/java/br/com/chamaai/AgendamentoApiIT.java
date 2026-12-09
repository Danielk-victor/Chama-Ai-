package br.com.chamaai;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.chamaai.catalogo.Categoria;
import br.com.chamaai.catalogo.CategoriaRepository;
import br.com.chamaai.catalogo.Cidade;
import br.com.chamaai.catalogo.CidadeRepository;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AgendamentoApiIT {

    record Prestador(String auth, int perfilId, int servicoId) {}

    @Autowired MockMvc mvc;
    @Autowired CidadeRepository cidades;
    @Autowired CategoriaRepository categorias;

    Long cidadeId;
    Long categoriaId;
    String dia;

    @BeforeEach
    void dadosBasicos() {
        Cidade cidade = new Cidade();
        cidade.setNome("São Vicente do Seridó");
        cidade.setUf("PB");
        cidadeId = cidades.save(cidade).getId();
        Categoria categoria = new Categoria();
        categoria.setNome("Eletricista");
        categoriaId = categorias.save(categoria).getId();
        dia = LocalDate.now(ZoneId.of("America/Sao_Paulo")).plusDays(7).toString();
    }

    private void cadastrar(String email, String tipo) throws Exception {
        String corpo = """
            {"nome":"Usuario Teste","email":"%s","senha":"senha1234","telefoneWhatsapp":"(83) 9 9999-0000",
             "cidadeId":%d,"tipo":"%s"}""".formatted(email, cidadeId, tipo);
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated());
    }

    private String logar(String email) throws Exception {
        String corpo = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"senha1234\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(corpo, "$.token");
    }

    private String contratante(String email) throws Exception {
        cadastrar(email, "CONTRATANTE");
        return logar(email);
    }

    private Prestador prestador(String email) throws Exception {
        cadastrar(email, "PRESTADOR");
        String auth = logar(email);
        String perfil = mvc.perform(put("/api/prestador/perfil").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoriaId\":%d,\"cidadeId\":%d,\"descricao\":\"Eletricista\"}".formatted(categoriaId, cidadeId)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String servico = mvc.perform(post("/api/prestador/servicos").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Tomadas\",\"tipoCobranca\":\"A_COMBINAR\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        StringBuilder faixas = new StringBuilder();
        for (int d = 1; d <= 7; d++) {
            faixas.append(d > 1 ? "," : "").append("{\"diaSemana\":%d,\"horaInicio\":\"08:00\",\"horaFim\":\"18:00\"}".formatted(d));
        }
        mvc.perform(put("/api/prestador/disponibilidade").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"faixas\":[" + faixas + "]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.faixas.length()").value(7));
        return new Prestador(auth, JsonPath.read(perfil, "$.id"), JsonPath.read(servico, "$.id"));
    }

    private String corpoAgendamento(Prestador p, String hora) {
        return """
            {"prestadorId":%d,"servicoId":%d,"data":"%s","horaInicio":"%s","observacoes":"Sítio Boa Vista"}"""
                .formatted(p.perfilId(), p.servicoId(), dia, hora);
    }

    private int solicitar(String authContratante, Prestador p, String hora) throws Exception {
        String corpo = mvc.perform(post("/api/agendamentos").header("Authorization", authContratante)
                        .contentType(MediaType.APPLICATION_JSON).content(corpoAgendamento(p, hora)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.id");
    }

    @Test
    void horariosLivres_saoPublicosEVemDaFaixaDoPrestador() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        mvc.perform(get("/api/prestadores/" + p.perfilId() + "/horarios").param("data", dia))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horarios.length()").value(10))
                .andExpect(jsonPath("$.horarios[0]").value("08:00"));
    }

    @Test
    void horariosDePrestadorInexistente_retorna404() throws Exception {
        mvc.perform(get("/api/prestadores/999999/horarios").param("data", dia)).andExpect(status().isNotFound());
    }

    @Test
    void contratanteSolicita_ficaPendente() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        String maria = contratante("maria@exemplo.com");
        mvc.perform(post("/api/agendamentos").header("Authorization", maria)
                        .contentType(MediaType.APPLICATION_JSON).content(corpoAgendamento(p, "09:00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.papel").value("CONTRATANTE"))
                .andExpect(jsonPath("$.horaInicio").value("09:00"))
                .andExpect(jsonPath("$.horaFim").value("10:00"));
    }

    @Test
    void horarioForaDaDisponibilidade_retorna400() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        String maria = contratante("maria@exemplo.com");
        mvc.perform(post("/api/agendamentos").header("Authorization", maria)
                        .contentType(MediaType.APPLICATION_JSON).content(corpoAgendamento(p, "19:00")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void prestadorNaoSolicitaAgendamento_retorna403() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        mvc.perform(post("/api/agendamentos").header("Authorization", p.auth())
                        .contentType(MediaType.APPLICATION_JSON).content(corpoAgendamento(p, "09:00")))
                .andExpect(status().isForbidden());
    }

    @Test
    void semToken_retorna401() throws Exception {
        mvc.perform(get("/api/agendamentos")).andExpect(status().isUnauthorized());
    }

    @Test
    void contratanteNaoConfirma_retorna403() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        String maria = contratante("maria@exemplo.com");
        int id = solicitar(maria, p, "09:00");
        mvc.perform(patch("/api/agendamentos/" + id + "/confirmar").header("Authorization", maria))
                .andExpect(status().isForbidden());
    }

    @Test
    void prestadorConfirma_eOHorarioSaiDaLista() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        String maria = contratante("maria@exemplo.com");
        int id = solicitar(maria, p, "09:00");
        mvc.perform(patch("/api/agendamentos/" + id + "/confirmar").header("Authorization", p.auth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CONFIRMADO"));
        mvc.perform(get("/api/prestadores/" + p.perfilId() + "/horarios").param("data", dia))
                .andExpect(jsonPath("$.horarios.length()").value(9));
    }

    @Test
    void duasSolicitacoesNoMesmoHorario_soUmaPodeSerConfirmada() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        String maria = contratante("maria@exemplo.com");
        String pedro = contratante("pedro@exemplo.com");
        int primeiro = solicitar(maria, p, "09:00");
        int segundo = solicitar(pedro, p, "09:00");
        mvc.perform(patch("/api/agendamentos/" + primeiro + "/confirmar").header("Authorization", p.auth()))
                .andExpect(status().isOk());
        mvc.perform(patch("/api/agendamentos/" + segundo + "/confirmar").header("Authorization", p.auth()))
                .andExpect(status().isConflict());
    }

    @Test
    void confirmarDuasVezes_retorna409() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        int id = solicitar(contratante("maria@exemplo.com"), p, "09:00");
        mvc.perform(patch("/api/agendamentos/" + id + "/confirmar").header("Authorization", p.auth()))
                .andExpect(status().isOk());
        mvc.perform(patch("/api/agendamentos/" + id + "/confirmar").header("Authorization", p.auth()))
                .andExpect(status().isConflict());
    }

    @Test
    void cadaUmVeSoOsSeusAgendamentos() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        String maria = contratante("maria@exemplo.com");
        String pedro = contratante("pedro@exemplo.com");
        int id = solicitar(maria, p, "09:00");
        mvc.perform(get("/api/agendamentos").header("Authorization", maria))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/agendamentos").header("Authorization", p.auth()))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].papel").value("PRESTADOR"));
        mvc.perform(get("/api/agendamentos").header("Authorization", pedro))
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/agendamentos/" + id).header("Authorization", pedro))
                .andExpect(status().isNotFound());
    }

    @Test
    void prestadorRecusa_eDepoisNaoConfirma() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        int id = solicitar(contratante("maria@exemplo.com"), p, "09:00");
        mvc.perform(patch("/api/agendamentos/" + id + "/recusar").header("Authorization", p.auth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RECUSADO"));
        mvc.perform(patch("/api/agendamentos/" + id + "/confirmar").header("Authorization", p.auth()))
                .andExpect(status().isConflict());
    }

    @Test
    void prestadorConcluiSoDepoisDeConfirmar() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        int id = solicitar(contratante("maria@exemplo.com"), p, "09:00");
        mvc.perform(patch("/api/agendamentos/" + id + "/concluir").header("Authorization", p.auth()))
                .andExpect(status().isConflict());
        mvc.perform(patch("/api/agendamentos/" + id + "/confirmar").header("Authorization", p.auth()))
                .andExpect(status().isOk());
        mvc.perform(patch("/api/agendamentos/" + id + "/concluir").header("Authorization", p.auth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CONCLUIDO"));
    }

    @Test
    void cancelar_encerraAConversa() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        String maria = contratante("maria@exemplo.com");
        int id = solicitar(maria, p, "09:00");
        mvc.perform(patch("/api/agendamentos/" + id + "/cancelar").header("Authorization", maria))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELADO"));
        mvc.perform(post("/api/agendamentos/" + id + "/mensagens").header("Authorization", maria)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"texto\":\"Oi\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void chat_contratanteEPrestadorConversam() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        String maria = contratante("maria@exemplo.com");
        int id = solicitar(maria, p, "09:00");
        String primeira = mvc.perform(post("/api/agendamentos/" + id + "/mensagens").header("Authorization", maria)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"texto\":\"Posso levar a escada?\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.minha").value(true))
                .andReturn().getResponse().getContentAsString();
        mvc.perform(post("/api/agendamentos/" + id + "/mensagens").header("Authorization", p.auth())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"texto\":\"Pode sim, obrigado.\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/agendamentos/" + id + "/mensagens").header("Authorization", p.auth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].minha").value(false))
                .andExpect(jsonPath("$[1].minha").value(true));
        int idPrimeira = JsonPath.read(primeira, "$.id");
        mvc.perform(get("/api/agendamentos/" + id + "/mensagens").param("depois", String.valueOf(idPrimeira))
                        .header("Authorization", maria))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].texto").value("Pode sim, obrigado."));
    }

    @Test
    void chat_terceiroNaoLeNemEscreve() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        int id = solicitar(contratante("maria@exemplo.com"), p, "09:00");
        String intruso = contratante("intruso@exemplo.com");
        mvc.perform(get("/api/agendamentos/" + id + "/mensagens").header("Authorization", intruso))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/agendamentos/" + id + "/mensagens").header("Authorization", intruso)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"texto\":\"Oi\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void chat_mensagemVazia_retorna400() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        String maria = contratante("maria@exemplo.com");
        int id = solicitar(maria, p, "09:00");
        mvc.perform(post("/api/agendamentos/" + id + "/mensagens").header("Authorization", maria)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"texto\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void disponibilidade_faixasSobrepostasSaoRecusadas() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        String corpo = """
            {"faixas":[{"diaSemana":1,"horaInicio":"08:00","horaFim":"12:00"},
                       {"diaSemana":1,"horaInicio":"11:00","horaFim":"15:00"}]}""";
        mvc.perform(put("/api/prestador/disponibilidade").header("Authorization", p.auth())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest());
    }

    @Test
    void disponibilidade_formatoDeHoraInvalido_retorna400() throws Exception {
        Prestador p = prestador("jose@exemplo.com");
        mvc.perform(put("/api/prestador/disponibilidade").header("Authorization", p.auth())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"faixas\":[{\"diaSemana\":1,\"horaInicio\":\"8h\",\"horaFim\":\"12:00\"}]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void disponibilidade_contratanteNaoAcessa() throws Exception {
        mvc.perform(get("/api/prestador/disponibilidade").header("Authorization", contratante("maria@exemplo.com")))
                .andExpect(status().isForbidden());
    }
}
