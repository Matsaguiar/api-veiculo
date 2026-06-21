package br.com.veiculo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import br.com.veiculo.service.CambioService;

@SpringBootTest
@ActiveProfiles("test")
class VeiculoApplicationTests {

    @MockitoBean
    private CambioService cambioService;

    @Test
    void contextLoads() {
    }
}
