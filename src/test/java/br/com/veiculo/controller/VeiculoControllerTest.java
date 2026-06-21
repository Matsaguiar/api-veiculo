package br.com.veiculo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.com.veiculo.dto.response.VeiculoResponseDTO;
import br.com.veiculo.exception.AppVeiculoException;
import br.com.veiculo.exception.GlobalExceptionHandler;
import br.com.veiculo.service.VeiculoService;

@ExtendWith(MockitoExtension.class)
class VeiculoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private VeiculoService veiculoService;

    @InjectMocks
    private VeiculoController veiculoController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(veiculoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void deveRetornar409ComPayloadPadronizado() throws Exception {
        when(veiculoService.criar(any())).thenThrow(new AppVeiculoException("Já existe um veículo cadastrado com a placa informada"));

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "placa": "ABC1D23",
                                  "marca": "Fiat",
                                  "modelo": "Argo",
                                  "ano": 2022,
                                  "cor": "BRANCO",
                                  "preco": 75000
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensagem").value("Conflito de dados"))
                .andExpect(jsonPath("$.detalhe").value("Já existe um veículo cadastrado com a placa informada"))
                .andExpect(jsonPath("$.caminho").value("/veiculos"));
    }

    @Test
    void deveRetornar400QuandoPayloadInvalido() throws Exception {
        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "placa": "ABC",
                                  "marca": "",
                                  "modelo": "Argo",
                                  "ano": 1800,
                                  "cor": "Branco",
                                  "preco": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("Erro de validação"));
    }

    @Test
    void deveRetornarVeiculoPorId() throws Exception {
        UUID id = UUID.randomUUID();
        when(veiculoService.buscarPorId(id)).thenReturn(new VeiculoResponseDTO(
                id, "ABC1D23", "Fiat", "Argo", 2022, "Branco",
                new BigDecimal("15000"), new BigDecimal("75000"), new BigDecimal("5.00"),
                true, LocalDateTime.now(), null));

        mockMvc.perform(get("/veiculos/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.placa").value("ABC1D23"));
    }
}
