package br.com.veiculo.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import br.com.veiculo.dto.request.LoginRequestDTO;
import br.com.veiculo.dto.response.LoginResponseDTO;
import br.com.veiculo.security.UsuarioDetailsService;
import br.com.veiculo.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final AuthenticationManager authenticationManager;
	
	private final JwtService jwtService;
	
	private final UsuarioDetailsService usuarioDetailsService;

	public LoginResponseDTO login(LoginRequestDTO request) {

		authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.login(), request.senha()));

		UserDetails user = usuarioDetailsService.loadUserByUsername(request.login());

		return new LoginResponseDTO(jwtService.generateToken(user));
	}
	
//	  Metodo para gerar senha usuarios iniciais liquibase
//    public static void main(String[] args) {
//
//        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
//
//        System.out.println(encoder.encode("admin123"));
//
//        System.out.println(encoder.encode("user123"));
//        
//        System.out.println(
//                encoder.matches(
//                        "user123",
//                        "$2a$10$wXHaPfC4nthLcfM3EQyE6OKyvLTUAwL/m/SbEdbTjakheEQLsfDvm"
//                )
//        );
//    }
	
}