package br.com.veiculo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import br.com.veiculo.dto.request.VeiculoPatchDTO;
import br.com.veiculo.dto.request.VeiculoRequestDTO;
import br.com.veiculo.entity.Veiculo;
import br.com.veiculo.exception.AppVeiculoException;
import br.com.veiculo.repository.VeiculoRepository;

@ExtendWith(MockitoExtension.class)
class VeiculoServiceTest {

    @Mock
    private VeiculoRepository repository;

    @Mock
    private CambioService cambioService;

    @InjectMocks
    private VeiculoService service;

    private Veiculo veiculo;
    private UUID id;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        veiculo = new Veiculo();
        veiculo.setId(id);
        veiculo.setPlaca("ABC1D23");
        veiculo.setMarca("Fiat");
        veiculo.setModelo("Argo");
        veiculo.setAno(2022);
        veiculo.setCor("Branco");
        veiculo.setPreco(new BigDecimal("15000.00"));
        veiculo.setAtivo(true);
    }

    @Test
    void deveFalharAoCadastrarPlacaDuplicada() {
        when(repository.existsByPlacaIgnoreCase("ABC1D23")).thenReturn(true);

        var request = new VeiculoRequestDTO("ABC1D23", "Fiat", "Argo", 2022, "Branco", new BigDecimal("75000"));

        assertThatThrownBy(() -> service.criar(request))
                .isInstanceOf(AppVeiculoException.class)
                .hasMessageContaining("placa");

        verify(repository, never()).save(any());
    }

    @Test
    void deveAplicarFiltrosCombinados() {
        when(cambioService.obterCotacaoUsdBrl()).thenReturn(new BigDecimal("5.00"));
        when(cambioService.converterUsdParaBrl(any())).thenReturn(new BigDecimal("75000.00"));
        when(repository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(java.util.List.of(veiculo)));

        var page = service.listar("Fiat", 2022, "Branco", new BigDecimal("10000"), new BigDecimal("20000"), PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        verify(repository).findAll(any(Specification.class), any(PageRequest.class));
    }

    @Test
    void patchSemCamposDeveFalhar() {
        assertThatThrownBy(() -> service.atualizarParcial(id, new VeiculoPatchDTO(null, null, null, null, null, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void putComPlacaDuplicadaDeveFalhar() {
        when(repository.findById(id)).thenReturn(Optional.of(veiculo));
        when(repository.existsByPlacaIgnoreCaseAndIdNot("XYZ9Z99", id)).thenReturn(true);

        var request = new VeiculoRequestDTO("XYZ9Z99", "Fiat", "Argo", 2022, "Branco", new BigDecimal("75000"));

        assertThatThrownBy(() -> service.atualizar(id, request))
                .isInstanceOf(AppVeiculoException.class);
    }

    @Test
    void deveConverterPrecoBrlParaUsdAoCriar() {
        when(repository.existsByPlacaIgnoreCase("ABC1D23")).thenReturn(false);
        when(cambioService.converterBrlParaUsd(new BigDecimal("55000"))).thenReturn(new BigDecimal("10000.00"));
        when(cambioService.obterCotacaoUsdBrl()).thenReturn(new BigDecimal("5.50"));
        when(cambioService.converterUsdParaBrl(new BigDecimal("10000.00"))).thenReturn(new BigDecimal("55000.00"));
        when(repository.save(any(Veiculo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var request = new VeiculoRequestDTO("ABC1D23", "Fiat", "Argo", 2022, "Branco", new BigDecimal("55000"));
        var response = service.criar(request);

        assertThat(response.precoUsd()).isEqualByComparingTo("10000.00");
        verify(cambioService).converterBrlParaUsd(new BigDecimal("55000"));
    }
}
