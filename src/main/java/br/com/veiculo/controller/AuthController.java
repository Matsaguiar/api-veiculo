package br.com.veiculo.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.veiculo.dto.request.LoginRequestDTO;
import br.com.veiculo.dto.response.LoginResponseDTO;
import br.com.veiculo.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação")
public class AuthController {

	private final AuthService authService;

	@PostMapping("/login")
	@Operation(summary = "Autenticar usuário e obter token JWT")
	public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {

		return authService.login(request);
	}
	
}