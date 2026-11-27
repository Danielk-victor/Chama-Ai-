package br.com.chamaai;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.chamaai.catalogo.Categoria;
import br.com.chamaai.catalogo.CategoriaRepository;
import br.com.chamaai.catalogo.Cidade;
import br.com.chamaai.catalogo.CidadeRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Testes de integração: sobem o Spring completo (com H2) e chamam os endpoints reais.
 * Cada teste roda numa transação que é desfeita no fim, então os dados não se misturam.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FluxoApiIT {

    @Autowired MockMvc mvc;
    @Autowired CidadeRepository cidades;
    @Autowired CategoriaRepository categorias;

    Long cidadeId;
    Long categoriaId;

    @BeforeEach
    void dadosBasicos() {
        Cidade cidade = new Cidade();
        cidade.setNome("São Vicente do Seridó");
        cidade.setUf("PB");
        cidadeId = cidades.save(cidade).getId();
        Categoria categoria = new Categoria();
        categoria.setNome("Eletricista");
        categoriaId = categorias.save(categoria).getId();
    }

    // ---------- auxiliares ----------

    private String json(String email, String senha, String tipo) {
        return """
            {"nome":"Joao Silva","email":"%s","senha":"%s","telefoneWhatsapp":"(83) 9 9999-0000",
             "cidadeId":%d,"tipo":"%s"}""".formatted(email, senha, cidadeId, tipo);
    }

    private void cadastrar(String email, String tipo) throws Exception {
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                .content(json(email, "senha1234", tipo))).andExpect(status().isCreated());
    }

    private String tokenDe(String email) throws Exception {
        String corpo = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"senha1234\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.token");
    }

    // ---------- Etapa 2: cadastro ----------

    @Test
    void cadastroValido_retorna201_semExporSenha() throws Exception {
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                        .content(json("joao@exemplo.com", "senha1234", "PRESTADOR")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value("joao@exemplo.com"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void cadastroComEmailRepetido_retorna409() throws Exception {
        cadastrar("joao@exemplo.com", "CONTRATANTE");
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                        .content(json("JOAO@exemplo.com", "senha1234", "CONTRATANTE")))
                .andExpect(status().isConflict());
    }

    @Test
    void cadastroComSenhaCurta_retorna400() throws Exception {
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                        .content(json("joao@exemplo.com", "123", "CONTRATANTE")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.senha").exists());
    }

    @Test
    void cadastroComoAdmin_retorna400() throws Exception {
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                        .content(json("joao@exemplo.com", "senha1234", "ADMIN")))
                .andExpect(status().isBadRequest());
    }

    // ---------- Etapa 3: login e segurança ----------

    @Test
    void loginComSenhaErrada_retorna401() throws Exception {
        cadastrar("joao@exemplo.com", "CONTRATANTE");
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"joao@exemplo.com\",\"senha\":\"errada1234\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meSemToken_retorna401() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void meComTokenValido_retornaOUsuario() throws Exception {
        cadastrar("joao@exemplo.com", "CONTRATANTE");
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + tokenDe("joao@exemplo.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("joao@exemplo.com"));
    }

    @Test
    void meComTokenInvalido_retorna401() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer token-falso"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void contratanteNaoAcessaAreaDoPrestador_retorna403() throws Exception {
        cadastrar("cliente@exemplo.com", "CONTRATANTE");
        mvc.perform(get("/api/prestador/servicos")
                        .header("Authorization", "Bearer " + tokenDe("cliente@exemplo.com")))
                .andExpect(status().isForbidden());
    }

    @Test
    void areaDoPrestadorSemToken_retorna401() throws Exception {
        mvc.perform(get("/api/prestador/perfil")).andExpect(status().isUnauthorized());
    }

    @Test
    void listasPublicasNaoExigemLogin() throws Exception {
        mvc.perform(get("/api/categorias")).andExpect(status().isOk());
        mvc.perform(get("/api/cidades")).andExpect(status().isOk());
    }

    // ---------- Etapa 4: perfil e serviços ----------

    private String perfilJson() {
        return """
            {"categoriaId":%d,"cidadeId":%d,"descricao":"Instalações elétricas residenciais",
             "regiaoAtendida":"Cidade e sítios próximos","exibirWhatsapp":true}""".formatted(categoriaId, cidadeId);
    }

    @Test
    void prestadorCriaPerfil_ficaEmRascunho() throws Exception {
        cadastrar("eletricista@exemplo.com", "PRESTADOR");
        String auth = "Bearer " + tokenDe("eletricista@exemplo.com");
        mvc.perform(put("/api/prestador/perfil").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content(perfilJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RASCUNHO"))
                .andExpect(jsonPath("$.categoriaNome").value("Eletricista"));
        mvc.perform(get("/api/prestador/perfil").header("Authorization", auth))
                .andExpect(status().isOk());
    }

    @Test
    void servicoSemPerfilCriado_retorna400() throws Exception {
        cadastrar("eletricista@exemplo.com", "PRESTADOR");
        mvc.perform(post("/api/prestador/servicos")
                        .header("Authorization", "Bearer " + tokenDe("eletricista@exemplo.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Tomadas\",\"tipoCobranca\":\"HORA\",\"valor\":80}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void prestadorGerenciaServicos() throws Exception {
        cadastrar("eletricista@exemplo.com", "PRESTADOR");
        String auth = "Bearer " + tokenDe("eletricista@exemplo.com");
        mvc.perform(put("/api/prestador/perfil").header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON).content(perfilJson())).andExpect(status().isOk());

        // cria
        String corpo = mvc.perform(post("/api/prestador/servicos").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Instalação de tomadas\",\"tipoCobranca\":\"HORA\",\"valor\":80.00}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valor").value(80.00))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(corpo, "$.id");

        // valor ausente em serviço por hora é recusado
        mvc.perform(post("/api/prestador/servicos").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Reparo\",\"tipoCobranca\":\"HORA\"}"))
                .andExpect(status().isBadRequest());

        // lista
        mvc.perform(get("/api/prestador/servicos").header("Authorization", auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));

        // remove (exclusão lógica) e a lista fica vazia
        mvc.perform(delete("/api/prestador/servicos/" + id).header("Authorization", auth))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/prestador/servicos").header("Authorization", auth))
                .andExpect(jsonPath("$.length()").value(0));
    }
}
