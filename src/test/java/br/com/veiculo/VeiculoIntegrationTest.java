package br.com.veiculo;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import br.com.veiculo.service.CambioService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VeiculoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CambioService cambioService;

    @BeforeEach
    void configurarCambio() {
        when(cambioService.obterCotacaoUsdBrl()).thenReturn(new BigDecimal("5.00"));
        when(cambioService.converterBrlParaUsd(any())).thenAnswer(invocation ->
                invocation.getArgument(0, BigDecimal.class)
                        .divide(new BigDecimal("5.00"), 2, RoundingMode.HALF_UP));
        when(cambioService.converterUsdParaBrl(any())).thenAnswer(invocation ->
                invocation.getArgument(0, BigDecimal.class)
                        .multiply(new BigDecimal("5.00"))
                        .setScale(2, RoundingMode.HALF_UP));
    }

    @Test
    void deveRetornar401SemToken() throws Exception {
        mockMvc.perform(get("/veiculos"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void userNaoPodeCriarVeiculo() throws Exception {
        String token = obterToken("user", "user123");

        mockMvc.perform(post("/veiculos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "placa": "ZZZ9Z99",
                                  "marca": "Fiat",
                                  "modelo": "Mobi",
                                  "ano": 2024,
                                  "cor": "BRANCO",
                                  "preco": 50000
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void fluxoCompletoAdmin() throws Exception {
        String token = obterTokenAdmin();

        mockMvc.perform(post("/veiculos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "placa": "INT1G01",
                                  "marca": "Toyota",
                                  "modelo": "Corolla",
                                  "ano": 2024,
                                  "cor": "PRATA",
                                  "preco": 75000
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.precoUsd").value(15000.00))
                .andExpect(jsonPath("$.precoBrl").value(75000.00));

        mockMvc.perform(get("/veiculos?marca=Toyota")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].marca").value("Toyota"));

        mockMvc.perform(get("/veiculos/relatorios/por-marca")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.marca == 'Toyota')].quantidade").value(1));
    }

    private String obterTokenAdmin() throws Exception {
        return obterToken("admin", "admin123");
    }

    private String obterToken(String login, String senha) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "login": "%s",
                                  "senha": "%s"
                                }
                                """.formatted(login, senha)))
                .andExpect(status().isOk())
                .andReturn();

        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }
}
