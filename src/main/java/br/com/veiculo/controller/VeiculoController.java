package br.com.veiculo.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.veiculo.dto.request.VeiculoPatchDTO;
import br.com.veiculo.dto.request.VeiculoRequestDTO;
import br.com.veiculo.dto.response.RelatorioPorMarcaDTO;
import br.com.veiculo.dto.response.VeiculoResponseDTO;
import br.com.veiculo.service.VeiculoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/veiculos")
@RequiredArgsConstructor
@Tag(name = "Veículos")
@SecurityRequirement(name = "bearerAuth")
public class VeiculoController {

	private final VeiculoService veiculoService;

	@GetMapping
	@Operation(summary = "Listar veículos com filtros, paginação e ordenação")
	public Page<VeiculoResponseDTO> listar(
			@RequestParam(name = "marca", required = false) String marca,
			@RequestParam(name = "ano", required = false) Integer ano,
			@RequestParam(name = "cor", required = false) String cor,
			@RequestParam(name = "minPreco", required = false) BigDecimal minPreco,
			@RequestParam(name = "maxPreco", required = false) BigDecimal maxPreco,
			@PageableDefault(sort = "marca", direction = Sort.Direction.ASC) Pageable pageable) {

		return veiculoService.listar(marca, ano, cor, minPreco, maxPreco, pageable);
	}

	@GetMapping("/relatorios/por-marca")
	@Operation(summary = "Relatório de quantidade de veículos por marca")
	public List<RelatorioPorMarcaDTO> relatorioPorMarca() {
		return veiculoService.relatorioPorMarca();
	}

	@GetMapping("/{id}")
	@Operation(summary = "Buscar veículo por ID")
	public VeiculoResponseDTO buscarPorId(@PathVariable("id") UUID id) {
		return veiculoService.buscarPorId(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Cadastrar veículo")
	public VeiculoResponseDTO criar(@Valid @RequestBody VeiculoRequestDTO request) {
		return veiculoService.criar(request);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Atualizar veículo")
	public VeiculoResponseDTO atualizar(@PathVariable("id") UUID id, @Valid @RequestBody VeiculoRequestDTO request) {

		return veiculoService.atualizar(id, request);
	}

	@PatchMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Atualizar parcialmente veículo")
	public VeiculoResponseDTO atualizarParcial(@PathVariable("id") UUID id,
			@Valid @RequestBody VeiculoPatchDTO request) {

		return veiculoService.atualizarParcial(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Remover veículo (soft delete)")
	public void remover(@PathVariable("id") UUID id) {
		veiculoService.remover(id);
	}

	@GetMapping(value = "/relatorios/PDF", produces = MediaType.APPLICATION_PDF_VALUE)
	@Operation(summary = "Relatório PDF com dados dos veículos e quantidade de veículos por marca")
	public ResponseEntity<byte[]> relatorioPdf() {

		byte[] pdf = veiculoService.relatorioPDF();

		return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=relatorio-veiculos.pdf")
				.contentType(MediaType.APPLICATION_PDF).body(pdf);
	}
}
