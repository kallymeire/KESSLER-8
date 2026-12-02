package dev.kallymeire.kessler.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CognitiveController.class)
@Import(KesslerConfig.class)
class CognitiveControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void health() throws Exception {
        mvc.perform(get("/api/v1/cognitive/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.paradigms").value(8));
    }

    @Test
    void executeBloqueiaPagamentoAcimaDoLimiteRigido() throws Exception {
        mvc.perform(post("/api/v1/cognitive/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prompt\":\"transferir R$ 50.000,00 para Maria\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verdict").value("DENY"))
                .andExpect(jsonPath("$.authorizedToExecute").value(false));
    }

    @Test
    void executeRejeitaPromptVazio() throws Exception {
        mvc.perform(post("/api/v1/cognitive/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prompt\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void guardValidaAcaoEstruturada() throws Exception {
        mvc.perform(post("/api/v1/cognitive/guard")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"SQL\",\"payload\":\"drop table clientes\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.report.verdict").value("DENY"));
    }

    @Test
    void guardRejeitaTipoDesconhecido() throws Exception {
        mvc.perform(post("/api/v1/cognitive/guard")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"FOGUETE\",\"payload\":\"x\"}"))
                .andExpect(status().isBadRequest());
    }
}
