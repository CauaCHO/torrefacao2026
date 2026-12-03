package com.curso.torrefacao.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AutenticacaoApiTest {
    @Autowired MockMvc api;
    @Autowired JdbcClient banco;
    @Autowired BCryptPasswordEncoder senhas;
    @Autowired ObjectMapper json;

    @Test
    void operadorAutenticaMasNaoPodeVerAuditoriaESessaoRevogadaPerdeAcesso() throws Exception {
        banco.sql("insert into conta_acesso (login, senha_hash, perfil) values (:login, :hash, 'OPERADOR')")
                .param("login", "operador-teste").param("hash", senhas.encode("senha-de-teste-123")).update();
        api.perform(get("/api/lotes-cafe")).andExpect(status().isUnauthorized());

        var resposta = api.perform(post("/api/auth/login").contentType("application/json")
                        .content("""
                                {"login":"operador-teste","senha":"senha-de-teste-123"}
                                """))
                .andExpect(status().isOk()).andReturn().getResponse();
        var tokens = json.readTree(resposta.getContentAsString());
        String bearer = "Bearer " + tokens.get("accessToken").asText();
        String refresh = json.writeValueAsString(java.util.Map.of("refreshToken", tokens.get("refreshToken").asText()));

        api.perform(get("/api/lotes-cafe").header("Authorization", bearer)).andExpect(status().isOk());
        api.perform(get("/api/admin/auditoria").header("Authorization", bearer)).andExpect(status().isForbidden());
        api.perform(post("/api/auth/refresh").contentType("application/json").content(refresh))
                .andExpect(status().isOk());
        api.perform(post("/api/auth/refresh").contentType("application/json").content(refresh))
                .andExpect(status().isUnauthorized());
        api.perform(get("/api/lotes-cafe").header("Authorization", bearer)).andExpect(status().isUnauthorized());
    }
}
