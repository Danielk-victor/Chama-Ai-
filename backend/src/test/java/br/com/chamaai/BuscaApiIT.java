package br.com.chamaai;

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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BuscaApiIT {

    @Autowired MockMvc mvc;
    @Autowired CidadeRepository cidades;
    @Autowired CategoriaRepository categorias;

    Long cubatiId;
    Long picuiId;
    Long eletricistaId;
    Long babaId;

    private Long cidade(String nome) {
        Cidade c = new Cidade();
        c.setNome(nome);
        c.setUf("PB");
        return cidades.save(c).getId();
    }

    private Long categoria(String nome) {
        Categoria c = new Categoria();
        c.setNome(nome);
        return categorias.save(c).getId();
    }

    @BeforeEach
    void dadosBasicos() throws Exception {
        cubatiId = cidade("Cubati");
        picuiId = cidade("Picuí");
        eletricistaId = categoria("Eletricista");
        babaId = categoria("Babá");
        prestador("joao@exemplo.com", "João Silva", eletricistaId, cubatiId, "Cubati e Picuí");
    }

    private void prestador(String email, String nome, Long categoriaId, Long cidadeId, String regiao) throws Exception {
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"%s","email":"%s","senha":"senha1234","telefoneWhatsapp":"(83) 9 9999-0000",
                 "cidadeId":%d,"tipo":"PRESTADOR"}""".formatted(nome, email, cidadeId)))
                .andExpect(status().isCreated());
        String corpo = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"senha1234\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String auth = "Bearer " + JsonPath.read(corpo, "$.token");
        mvc.perform(put("/api/prestador/perfil").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                {"categoriaId":%d,"cidadeId":%d,"descricao":"Faço de tudo","regiaoAtendida":"%s",
                 "exibirWhatsapp":true}""".formatted(categoriaId, cidadeId, regiao)))
                .andExpect(status().isOk());
        mvc.perform(post("/api/prestador/servicos").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Tomadas\",\"tipoCobranca\":\"HORA\",\"valor\":80.00}"))
                .andExpect(status().isCreated());
    }

    @Test
    void buscaEPublica_listaPrestadorEmRascunho_semSeloDeVerificado() throws Exception {
        mvc.perform(get("/api/prestadores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("João Silva"))
                .andExpect(jsonPath("$[0].categoriaNome").value("Eletricista"))
                .andExpect(jsonPath("$[0].verificado").value(false))
                .andExpect(jsonPath("$[0].servicos.length()").value(1))
                .andExpect(jsonPath("$[0].whatsapp").doesNotExist());
    }

    @Test
    void filtraPorCategoria() throws Exception {
        mvc.perform(get("/api/prestadores").param("categoriaId", String.valueOf(eletricistaId)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/prestadores").param("categoriaId", String.valueOf(babaId)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void filtraPorCidade_baseOuRegiaoAtendida() throws Exception {
        mvc.perform(get("/api/prestadores").param("cidadeId", String.valueOf(cubatiId)))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/prestadores").param("cidadeId", String.valueOf(picuiId)))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/prestadores").param("cidadeId", "999999"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void detalhe_trazWhatsappComDdiEServicos() throws Exception {
        String corpo = mvc.perform(get("/api/prestadores")).andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(corpo, "$[0].id");
        mvc.perform(get("/api/prestadores/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Faço de tudo"))
                .andExpect(jsonPath("$.whatsapp").value("5583999990000"))
                .andExpect(jsonPath("$.servicos[0].nome").value("Tomadas"));
    }

    @Test
    void detalheInexistente_retorna404() throws Exception {
        mvc.perform(get("/api/prestadores/999999")).andExpect(status().isNotFound());
    }
}
