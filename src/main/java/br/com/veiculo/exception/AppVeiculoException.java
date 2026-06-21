package br.com.veiculo.exception;

public class AppVeiculoException extends RuntimeException {

	private static final long serialVersionUID = -7742369045546856454L;

	public AppVeiculoException(String mensagem) {
		super(mensagem);
	}

}