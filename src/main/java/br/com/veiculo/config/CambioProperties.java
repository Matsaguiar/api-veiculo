package br.com.veiculo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cambio")
public record CambioProperties(
        long cacheTtlMinutes,
        String awesomeApiUrl,
        String frankfurterApiUrl
) {}
