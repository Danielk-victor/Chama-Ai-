package br.com.chamaai;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.chamaai.catalogo.Categoria;
import br.com.chamaai.catalogo.CategoriaRepository;
import br.com.chamaai.catalogo.Cidade;
import br.com.chamaai.catalogo.CidadeRepository;
import br.com.chamaai.usuario.TipoUsuario;
import br.com.chamaai.usuario.Usuario;
import br.com.chamaai.usuario.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "app.busca.incluir-rascunhos=false",
        "spring.datasource.url=jdbc:h2:mem:chamaai_verificacao;MODE=PostgreSQL;DB_CLOSE_DELAY=-1"})
@Transactional
class VerificacaoDocumentoApiIT {

    static final byte[] PNG_FICTICIO = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3, 4};

    @Autowired MockMvc mvc;
    @Autowired CidadeRepository cidades;
    @Autowired CategoriaRepository categorias;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    Cidade cidade;
    Long categoriaId;

    @BeforeEach
    void dadosBasicos() {
        cidade = new Cidade();
        cidade.setNome("Cubati");
        cidade.setUf("PB");
        cidade = cidades.save(cidade);
        Categoria categoria = new Categoria();
        categoria.setNome("Eletricista");
        categoriaId = categorias.save(categoria).getId();
    }

    private void cadastrar(String email, String tipo) throws Exception {
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"Usuario Teste","email":"%s","senha":"senha1234","telefoneWhatsapp":"(83) 9 9999-0000",
                 "cidadeId":%d,"tipo":"%s"}""".formatted(email, cidade.getId(), tipo)))
                .andExpect(status().isCreated());
    }

    private String logar(String email, String senha) throws Exception {
        String corpo = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(corpo, "$.token");
    }

    private String admin() throws Exception {
        Usuario u = new Usuario();
        u.setNome("Admin Teste");
        u.setEmail("admin@exemplo.com");
        u.setSenhaHash(encoder.encode("senhaAdmin123"));
        u.setTelefoneWhatsapp("83999990000");
        u.setTipo(TipoUsuario.ADMIN);
        u.setCidade(cidade);
        usuarios.save(u);
        return logar("admin@exemplo.com", "senhaAdmin123");
    }

    private int perfilDe(String auth, boolean comServico) throws Exception {
        String perfil = mvc.perform(put("/api/prestador/perfil").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                {"categoriaId":%d,"cidadeId":%d,"descricao":"Eletricista de teste","exibirWhatsapp":true}"""
                                .formatted(categoriaId, cidade.getId())))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        if (comServico) {
            mvc.perform(post("/api/prestador/servicos").header("Authorization", auth)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\":\"Tomadas\",\"tipoCobranca\":\"A_COMBINAR\"}"))
                    .andExpect(status().isCreated());
        }
        return JsonPath.read(perfil, "$.id");
    }

    private String prestador(String email, boolean comServico) throws Exception {
        cadastrar(email, "PRESTADOR");
        String auth = logar(email, "senha1234");
        perfilDe(auth, comServico);
        return auth;
    }

    private int enviarDocumento(String auth) throws Exception {
        String corpo = mvc.perform(multipart("/api/prestador/documento")
                        .file(new MockMultipartFile("arquivo", "doc-ficticio.png", "image/png", PNG_FICTICIO))
                        .param("tipo", "CPF").param("consentimento", "true")
                        .header("Authorization", auth))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("EM_ANALISE"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.id");
    }

    @Test
    void cicloCompleto_perfilNovoSoApareceNaBuscaDepoisDaAprovacao() throws Exception {
        String auth = prestador("novo@exemplo.com", true);
        String perfil = mvc.perform(get("/api/prestador/perfil").header("Authorization", auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RASCUNHO"))
                .andReturn().getResponse().getContentAsString();
        int perfilId = JsonPath.read(perfil, "$.id");

        mvc.perform(get("/api/prestadores")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/prestadores/" + perfilId)).andExpect(status().isNotFound());

        int docId = enviarDocumento(auth);
        mvc.perform(get("/api/prestador/documento").header("Authorization", auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("EM_ANALISE"));

        String adminAuth = admin();
        mvc.perform(get("/api/admin/documentos").header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].prestadorNome").value("Usuario Teste"))
                .andExpect(jsonPath("$[0].categoriaNome").value("Eletricista"));

        byte[] baixado = mvc.perform(get("/api/admin/documentos/" + docId + "/arquivo")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andReturn().getResponse().getContentAsByteArray();
        assertArrayEquals(PNG_FICTICIO, baixado);

        mvc.perform(patch("/api/admin/documentos/" + docId + "/aprovar").header("Authorization", adminAuth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APROVADO"));

        mvc.perform(get("/api/prestador/perfil").header("Authorization", auth))
                .andExpect(jsonPath("$.status").value("PUBLICADO"));
        mvc.perform(get("/api/prestadores")).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].verificado").value(true));
        mvc.perform(get("/api/prestadores/" + perfilId)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/documentos").header("Authorization", adminAuth))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void perfilAprovadoSemServico_naoApareceNaBusca() throws Exception {
        String auth = prestador("semservico@exemplo.com", false);
        int docId = enviarDocumento(auth);
        mvc.perform(patch("/api/admin/documentos/" + docId + "/aprovar").header("Authorization", admin()))
                .andExpect(status().isOk());
        mvc.perform(get("/api/prestadores")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void rejeicaoExigeMotivo_eOPrestadorPodeReenviar() throws Exception {
        String auth = prestador("rejeitado@exemplo.com", true);
        int docId = enviarDocumento(auth);
        String adminAuth = admin();

        mvc.perform(patch("/api/admin/documentos/" + docId + "/rejeitar").header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motivo\":\"  \"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(patch("/api/admin/documentos/" + docId + "/rejeitar").header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motivo\":\"Imagem ilegível\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("REJEITADO"));

        mvc.perform(get("/api/prestador/documento").header("Authorization", auth))
                .andExpect(jsonPath("$.status").value("REJEITADO"))
                .andExpect(jsonPath("$.motivoRejeicao").value("Imagem ilegível"));
        mvc.perform(get("/api/prestador/perfil").header("Authorization", auth))
                .andExpect(jsonPath("$.status").value("RASCUNHO"));

        enviarDocumento(auth);
        mvc.perform(get("/api/prestador/documento").header("Authorization", auth))
                .andExpect(jsonPath("$.status").value("EM_ANALISE"));
    }

    @Test
    void documentoJaAnalisado_naoPodeSerAnalisadoDeNovo() throws Exception {
        String auth = prestador("duplo@exemplo.com", true);
        int docId = enviarDocumento(auth);
        String adminAuth = admin();
        mvc.perform(patch("/api/admin/documentos/" + docId + "/aprovar").header("Authorization", adminAuth))
                .andExpect(status().isOk());
        mvc.perform(patch("/api/admin/documentos/" + docId + "/aprovar").header("Authorization", adminAuth))
                .andExpect(status().isConflict());
    }

    @Test
    void envioExigeConsentimento_eFormatoValido() throws Exception {
        String auth = prestador("regras@exemplo.com", true);
        mvc.perform(multipart("/api/prestador/documento")
                        .file(new MockMultipartFile("arquivo", "rg.png", "image/png", PNG_FICTICIO))
                        .param("tipo", "RG").param("consentimento", "false")
                        .header("Authorization", auth))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart("/api/prestador/documento")
                        .file(new MockMultipartFile("arquivo", "texto.txt", "text/plain", "ola".getBytes()))
                        .param("tipo", "RG").param("consentimento", "true")
                        .header("Authorization", auth))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart("/api/prestador/documento")
                        .param("tipo", "RG").param("consentimento", "true")
                        .header("Authorization", auth))
                .andExpect(status().isBadRequest());
    }

    @Test
    void semDocumentoEnviado_statusRetorna404() throws Exception {
        String auth = prestador("semdoc@exemplo.com", true);
        mvc.perform(get("/api/prestador/documento").header("Authorization", auth))
                .andExpect(status().isNotFound());
    }

    @Test
    void permissoes_contratanteEPrestadorNaoAcessamAreaAdmin() throws Exception {
        cadastrar("cliente@exemplo.com", "CONTRATANTE");
        String cliente = logar("cliente@exemplo.com", "senha1234");
        String prest = prestador("prest@exemplo.com", true);

        mvc.perform(multipart("/api/prestador/documento")
                        .file(new MockMultipartFile("arquivo", "rg.png", "image/png", PNG_FICTICIO))
                        .param("tipo", "RG").param("consentimento", "true")
                        .header("Authorization", cliente))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/documentos").header("Authorization", prest)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/documentos").header("Authorization", cliente)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/documentos")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/documentos/1/arquivo")).andExpect(status().isUnauthorized());
    }

    @Test
    void disponibilidadePublica_mostraAsFaixasDoPrestador() throws Exception {
        String auth = prestador("agenda@exemplo.com", true);
        String perfil = mvc.perform(get("/api/prestador/perfil").header("Authorization", auth))
                .andReturn().getResponse().getContentAsString();
        int perfilId = JsonPath.read(perfil, "$.id");
        mvc.perform(put("/api/prestador/disponibilidade").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"faixas\":[{\"diaSemana\":1,\"horaInicio\":\"08:00\",\"horaFim\":\"12:00\"}]}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/prestadores/" + perfilId + "/disponibilidade"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.faixas.length()").value(1))
                .andExpect(jsonPath("$.faixas[0].diaSemana").value(1))
                .andExpect(jsonPath("$.faixas[0].horaInicio").value("08:00"));
        mvc.perform(get("/api/prestadores/999999/disponibilidade")).andExpect(status().isNotFound());
    }
}
