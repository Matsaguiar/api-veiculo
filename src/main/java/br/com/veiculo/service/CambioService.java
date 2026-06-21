package br.com.veiculo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Optional;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import br.com.veiculo.config.CambioProperties;
import br.com.veiculo.exception.AppVeiculoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CambioService {

	private final RestClient restClient;
	private final CambioProperties properties;

	@Cacheable(value = "cotacao-usd-brl", key = "'USD_BRL'")
	public BigDecimal obterCotacaoUsdBrl() {

		log.info("Consultando API de cambio");

		return buscarAwesomeApi()
				.or(this::buscarFrankfurter)
				.orElseThrow(() -> new AppVeiculoException("Não foi possível obter a cotação do dólar"));
	}

	public BigDecimal converterBrlParaUsd(BigDecimal valorBrl) {
		return valorBrl.divide(obterCotacaoUsdBrl(), 2, RoundingMode.HALF_UP);
	}

	public BigDecimal converterUsdParaBrl(BigDecimal valorUsd) {
		return valorUsd.multiply(obterCotacaoUsdBrl()).setScale(2, RoundingMode.HALF_UP);
	}

	private Optional<BigDecimal> buscarAwesomeApi() {

		try {

			Map<String, Map<String, Object>> response = restClient.get()
					.uri(properties.awesomeApiUrl()).retrieve()
					.body(Map.class);

			if (response == null || !response.containsKey("USDBRL")) {
				return Optional.empty();
			}

			Object bid = response.get("USDBRL").get("bid");

			return Optional.of(new BigDecimal(bid.toString()));

		} catch (RestClientException | NumberFormatException ex) {

			log.warn("Erro Awesome API: {}", ex.getMessage());

			return Optional.empty();
		}
	}

	private Optional<BigDecimal> buscarFrankfurter() {

		try {

			Map<String, Object> response = restClient.get().uri(properties.frankfurterApiUrl()).retrieve()
					.body(Map.class);

			if (response == null || !response.containsKey("rates")) {
				return Optional.empty();
			}

			Map<String, Object> rates = (Map<String, Object>) response.get("rates");

			Object brl = rates.get("BRL");

			return Optional.of(new BigDecimal(brl.toString()));

		} catch (RestClientException | NumberFormatException ex) {

			log.warn("Erro Frankfurter: {}", ex.getMessage());

			return Optional.empty();
		}
	}
}