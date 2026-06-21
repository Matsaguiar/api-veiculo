package br.com.veiculo.repository.spec;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import br.com.veiculo.entity.Veiculo;
import jakarta.persistence.criteria.Predicate;

public final class VeiculoSpecification {

	private VeiculoSpecification() {
	}

	public static Specification<Veiculo> comFiltros(String marca, Integer ano, String cor, BigDecimal minPreco,
			BigDecimal maxPreco) {

		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (marca != null && !marca.isBlank()) {
				predicates.add(cb.equal(cb.lower(root.get("marca")), marca.toLowerCase().trim()));
			}
			if (ano != null) {
				predicates.add(cb.equal(root.get("ano"), ano));
			}
			if (cor != null) {
				predicates.add(cb.equal(cb.lower(root.get("cor")), cor.toLowerCase().trim()));
			}
			if (minPreco != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("preco"), minPreco));
			}
			if (maxPreco != null) {
				predicates.add(cb.lessThanOrEqualTo(root.get("preco"), maxPreco));
			}

			return cb.and(predicates.toArray(new Predicate[0]));
		};
	}
}
