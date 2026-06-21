package br.com.veiculo.dto.request;

import java.math.BigDecimal;

import br.com.veiculo.enums.CorEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para criação ou atualização completa de veículo")
public record VeiculoRequestDTO(

        @NotBlank(message = "A placa é obrigatória")
        @Pattern(regexp = "^[A-Z0-9]{7}$", message = "A placa deve conter 7 caracteres alfanuméricos")
        String placa,

        @NotBlank(message = "A marca é obrigatória")
        @Size(max = 100, message = "A marca deve ter no máximo 100 caracteres")
        String marca,

        @NotBlank(message = "O modelo é obrigatório")
        @Size(max = 100, message = "O modelo deve ter no máximo 100 caracteres")
        String modelo,

        @NotNull(message = "O ano é obrigatório")
        @Min(value = 1900, message = "O ano deve ser maior ou igual a 1900")
        @Max(value = 2100, message = "O ano deve ser menor ou igual a 2100")
        Integer ano,

        @NotNull(message = "A cor é obrigatória")
        @Size(max = 30, message = "A cor deve ter no máximo 30 caracteres")
        String cor,

        @NotNull(message = "O preço é obrigatório")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
        @Schema(description = "Preço informado em reais (BRL); será convertido e armazenado em USD")
        BigDecimal preco
) {}
