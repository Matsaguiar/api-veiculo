package br.com.veiculo.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.veiculo.dto.MarcaPorQtdDTO;
import br.com.veiculo.dto.VeiculosJasperDTO;
import br.com.veiculo.dto.request.VeiculoPatchDTO;
import br.com.veiculo.dto.request.VeiculoRequestDTO;
import br.com.veiculo.dto.response.RelatorioPorMarcaDTO;
import br.com.veiculo.dto.response.VeiculoResponseDTO;
import br.com.veiculo.entity.Veiculo;
import br.com.veiculo.exception.AppVeiculoException;
import br.com.veiculo.repository.VeiculoRepository;
import br.com.veiculo.repository.spec.VeiculoSpecification;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VeiculoService {

	private final VeiculoRepository veiculoRepository;
	private final CambioService cambioService;
	private final JasperReportService jasperReportService;

	@Transactional(readOnly = true)
	public Page<VeiculoResponseDTO> listar(String marca, Integer ano, String cor, BigDecimal minPreco,
			BigDecimal maxPreco, Pageable pageable) {

		validarFaixaPreco(minPreco, maxPreco);

		var specification = VeiculoSpecification.comFiltros(marca, ano, cor, minPreco, maxPreco);
		return veiculoRepository.findAll(specification, pageable).map(this::toResponse);
	}

	@Transactional(readOnly = true)
	public VeiculoResponseDTO buscarPorId(UUID id) {
		return toResponse(buscarEntidade(id));
	}

	@Transactional(readOnly = true)
	public List<RelatorioPorMarcaDTO> relatorioPorMarca() {
		return veiculoRepository.countAtivosPorMarca().stream()
				.map(row -> new RelatorioPorMarcaDTO((String) row[0], (Long) row[1])).toList();
	}

	@Transactional
	public VeiculoResponseDTO criar(VeiculoRequestDTO request) {
		validarPlacaUnica(request.placa(), null);

		Veiculo veiculo = new Veiculo();
		aplicarDados(veiculo, request);
		return toResponse(veiculoRepository.save(veiculo));
	}

	@Transactional
	public VeiculoResponseDTO atualizar(UUID id, VeiculoRequestDTO request) {
		Veiculo veiculo = buscarEntidade(id);
		validarPlacaUnica(request.placa(), id);
		aplicarDados(veiculo, request);
		return toResponse(veiculoRepository.save(veiculo));
	}

	@Transactional
	public VeiculoResponseDTO atualizarParcial(UUID id, VeiculoPatchDTO request) {
		if (request.placa() == null && request.marca() == null && request.modelo() == null && request.ano() == null
				&& request.cor() == null && request.preco() == null) {
			throw new IllegalArgumentException("Informe ao menos um campo para atualização");
		}

		Veiculo veiculo = buscarEntidade(id);

		if (request.placa() != null) {
			validarPlacaUnica(request.placa(), id);
			veiculo.setPlaca(request.placa().toUpperCase());
		}
		if (request.marca() != null) {
			veiculo.setMarca(request.marca());
		}
		if (request.modelo() != null) {
			veiculo.setModelo(request.modelo());
		}
		if (request.ano() != null) {
			veiculo.setAno(request.ano());
		}
		if (request.cor() != null) {
			veiculo.setCor(request.cor());
		}
		if (request.preco() != null) {
			veiculo.setPreco(cambioService.converterBrlParaUsd(request.preco()));
		}

		return toResponse(veiculoRepository.save(veiculo));
	}

	@Transactional
	public void remover(UUID id) {
		Veiculo veiculo = buscarEntidade(id);
		veiculo.setAtivo(false);
		veiculoRepository.save(veiculo);
	}
	
	@Transactional(readOnly = true)
	public byte[] relatorioPDF() {
		List<Veiculo> veiculos = veiculoRepository.findAllByOrderByMarcaAscAnoAsc();
		List<MarcaPorQtdDTO> qtdPorMarca = veiculoRepository.countAtivosPorMarca().stream()
				.map(row -> new MarcaPorQtdDTO((String) row[0], (Long) row[1])).toList();
		
		VeiculosJasperDTO veiculosJasperDTO = new VeiculosJasperDTO(veiculos, qtdPorMarca);
		
		return jasperReportService.gerarRelatorioVeiculos(veiculosJasperDTO);
	}

	private Veiculo buscarEntidade(UUID id) {
		return veiculoRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Veículo não encontrado"));
	}

	private void aplicarDados(Veiculo veiculo, VeiculoRequestDTO request) {
		veiculo.setPlaca(request.placa().toUpperCase());
		veiculo.setMarca(request.marca());
		veiculo.setModelo(request.modelo());
		veiculo.setAno(request.ano());
		veiculo.setCor(request.cor());
		veiculo.setPreco(cambioService.converterBrlParaUsd(request.preco()));
	}

	private void validarPlacaUnica(String placa, UUID id) {
		String placaNormalizada = placa.toUpperCase();
		boolean duplicada = id == null ? veiculoRepository.existsByPlacaIgnoreCase(placaNormalizada)
				: veiculoRepository.existsByPlacaIgnoreCaseAndIdNot(placaNormalizada, id);

		if (duplicada) {
			throw new AppVeiculoException("Já existe um veículo cadastrado com a placa informada");
		}
	}

	private void validarFaixaPreco(BigDecimal minPreco, BigDecimal maxPreco) {
		if (minPreco != null && maxPreco != null && minPreco.compareTo(maxPreco) > 0) {
			throw new IllegalArgumentException("O preço mínimo não pode ser maior que o preço máximo");
		}
	}

	private VeiculoResponseDTO toResponse(Veiculo veiculo) {
		BigDecimal cotacao = cambioService.obterCotacaoUsdBrl();
		return new VeiculoResponseDTO(veiculo.getId(), veiculo.getPlaca(), veiculo.getMarca(), veiculo.getModelo(),
				veiculo.getAno(), veiculo.getCor(), veiculo.getPreco(),
				cambioService.converterUsdParaBrl(veiculo.getPreco()), cotacao, veiculo.getAtivo(),
				veiculo.getDataInclusao(), veiculo.getDataAlteracao());
	}
}
