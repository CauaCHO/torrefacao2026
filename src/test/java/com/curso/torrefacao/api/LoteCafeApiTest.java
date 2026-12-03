package com.curso.torrefacao.api;

import com.curso.torrefacao.domain.PerfilTorra;
import com.curso.torrefacao.domain.ProdutorCafe;
import com.curso.torrefacao.repository.PerfilTorraRepository;
import com.curso.torrefacao.repository.ProdutorCafeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class LoteCafeApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PerfilTorraRepository perfilTorraRepository;

    @Autowired
    private ProdutorCafeRepository produtorCafeRepository;

    @Test
    void deveCadastrarPerfilDeTorraERetornar201() throws Exception {
        mockMvc.perform(post("/api/perfis-torra")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Torra clara API"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Torra clara API"))
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    @Test
    void deveCadastrarProdutorDeCafeERetornar201() throws Exception {
        mockMvc.perform(post("/api/produtores-cafe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Fazenda Pedra Alta",
                                  "cnpj": "22222222000192"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Fazenda Pedra Alta"))
                .andExpect(jsonPath("$.cnpj").value("22222222000192"))
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    @Test
    void deveCadastrarLoteDeCafeERetornar201() throws Exception {
        PerfilTorra perfilTorra = perfilTorraRepository.save(
                new PerfilTorra("Torra média API"));
        ProdutorCafe produtorCafe = produtorCafeRepository.save(
                new ProdutorCafe("Fazenda API", "33333333000193"));

        mockMvc.perform(post("/api/lotes-cafe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonLote(
                                "API-LOTE-001",
                                perfilTorra.getId(),
                                produtorCafe.getId())))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.codigoLote").value("API-LOTE-001"))
                .andExpect(jsonPath("$.perfilTorraNome").value("Torra média API"))
                .andExpect(jsonPath("$.produtorCafeNome").value("Fazenda API"))
                .andExpect(jsonPath("$.dataTorra").exists())
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    @Test
    void deveListarLotesERetornar200() throws Exception {
        mockMvc.perform(get("/api/lotes-cafe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void deveRetornar400ComErrosPorCampo() throws Exception {
        mockMvc.perform(post("/api/lotes-cafe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Um ou mais campos são inválidos"))
                .andExpect(jsonPath("$.fields.codigoLote").exists())
                .andExpect(jsonPath("$.fields.pesoDisponivel").exists())
                .andExpect(jsonPath("$.fields.perfilTorraId").exists());
    }

    @Test
    void deveRetornar400ParaJsonMalformado() throws Exception {
        mockMvc.perform(post("/api/lotes-cafe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("JSON ausente ou inválido"))
                .andExpect(jsonPath("$.path").value("/api/lotes-cafe"));
    }

    @Test
    void deveRetornar404ParaLoteInexistente() throws Exception {
        mockMvc.perform(get("/api/lotes-cafe/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Lote de café não encontrado"))
                .andExpect(jsonPath("$.path")
                        .value("/api/lotes-cafe/" + Long.MAX_VALUE));
    }

    @Test
    void deveRetornar404AoCadastrarComPerfilInexistente() throws Exception {
        mockMvc.perform(post("/api/lotes-cafe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonLote(
                                "API-SEM-PERFIL",
                                Long.MAX_VALUE,
                                null)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Perfil de torra não encontrado"));
    }

    @Test
    void deveRetornar409ParaCodigoDoLoteDuplicado() throws Exception {
        PerfilTorra perfilTorra = perfilTorraRepository.save(
                new PerfilTorra("Perfil API duplicidade"));
        String json = jsonLote("API-LOTE-DUPLICADO", perfilTorra.getId(), null);

        mockMvc.perform(post("/api/lotes-cafe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/lotes-cafe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Código do lote já cadastrado"));
    }

    private String jsonLote(String codigoLote, Long perfilTorraId, Long produtorCafeId) {
        String produtor = produtorCafeId == null ? "null" : produtorCafeId.toString();
        return """
                {
                  "codigoLote": "%s",
                  "descricao": "Café especial criado pela API",
                  "pesoDisponivel": 10.000,
                  "precoPorQuilograma": 62.90,
                  "pesoMinimo": 2.000,
                  "perfilTorraId": %d,
                  "produtorCafeId": %s
                }
                """.formatted(codigoLote, perfilTorraId, produtor);
    }
}
