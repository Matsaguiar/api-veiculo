package br.com.veiculo.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;

import br.com.veiculo.entity.Veiculo;
import br.com.veiculo.repository.spec.VeiculoSpecification;

@DataJpaTest(properties = {
        "spring.liquibase.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class VeiculoRepositoryTest {

    @Autowired
    private VeiculoRepository repository;

    @BeforeEach
    void setUp() {
        repository.save(criarVeiculo("AAA1A11", "Fiat", 2020, "Branco", new BigDecimal("10000")));
        repository.save(criarVeiculo("BBB2B22", "Hyundai", 2021, "Preto", new BigDecimal("15000")));
        repository.save(criarVeiculo("CCC3C33", "Fiat", 2022, "Azul", new BigDecimal("20000")));
    }

    @Test
    void deveFiltrarPorMarcaAnoCorEPreco() {
        var spec = VeiculoSpecification.comFiltros("Fiat", 2022, "Azul", new BigDecimal("15000"), new BigDecimal("25000"));
        var resultado = repository.findAll(spec, PageRequest.of(0, 10));

        assertThat(resultado.getTotalElements()).isEqualTo(1);
        assertThat(resultado.getContent().get(0).getPlaca()).isEqualTo("CCC3C33");
    }

    @Test
    void deveImpedirPlacaDuplicada() {
        var duplicado = criarVeiculo("AAA1A11", "Renault", 2019, "Cinza", new BigDecimal("9000"));

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> repository.saveAndFlush(duplicado))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deveIgnorarVeiculosInativosNaConsulta() {
        Veiculo inativo = criarVeiculo("DDD4D44", "Volvo", 2023, "Cinza", new BigDecimal("30000"));
        inativo.setAtivo(false);
        repository.save(inativo);

        assertThat(repository.findAll()).hasSize(3);
        assertThat(repository.existsByPlacaIgnoreCase("DDD4D44")).isFalse();
    }

    private Veiculo criarVeiculo(String placa, String marca, int ano, String cor, BigDecimal preco) {
        Veiculo veiculo = new Veiculo();
        veiculo.setPlaca(placa);
        veiculo.setMarca(marca);
        veiculo.setModelo("Modelo");
        veiculo.setAno(ano);
        veiculo.setCor(cor);
        veiculo.setPreco(preco);
        veiculo.setAtivo(true);
        return veiculo;
    }
}
