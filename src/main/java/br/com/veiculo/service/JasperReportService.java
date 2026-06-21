package br.com.veiculo.service;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import br.com.veiculo.dto.VeiculosJasperDTO;
import br.com.veiculo.security.SecurityUtils;
import br.com.veiculo.util.VeiculoUtil;
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
@RequiredArgsConstructor
public class JasperReportService {

	public byte[] gerarRelatorioVeiculos(VeiculosJasperDTO dto) {

		try {

			InputStream report = new ClassPathResource("reports/relatorioJasperReports.jasper").getInputStream();

			Map<String, Object> parametros = new HashMap<>();

			InputStream subreportVeiculoList = new ClassPathResource("reports/subreportVeiculo.jasper").getInputStream();
			InputStream subreportMarcaQtd = new ClassPathResource("reports/subreportMarcaQtd.jasper").getInputStream();
			
			String autor = SecurityUtils.getLoginUsuarioLogado();
			String dataHora = VeiculoUtil.localDateTimeParaString(LocalDateTime.now());

			parametros.put("SUBREPORT_VEICULO", subreportVeiculoList);
			parametros.put("SUBREPORT_MARCA_QTD", subreportMarcaQtd);
			parametros.put("autorRelatorio", autor);
			parametros.put("dataExtracao", dataHora);

			JasperPrint jasperPrint = JasperFillManager.fillReport(report, parametros,
					new JRBeanCollectionDataSource(Collections.singletonList(dto)));

			return JasperExportManager.exportReportToPdf(jasperPrint);

		} catch (Exception ex) {
			throw new RuntimeException("Erro ao gerar relatório PDF", ex);
		}
	}

}