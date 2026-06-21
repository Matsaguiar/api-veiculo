package br.com.veiculo.security.handler;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import br.com.veiculo.dto.response.AppRespostaErroDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException {

        AppRespostaErroDTO erro = AppRespostaErroDTO.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .mensagem("Não autorizado")
                .detalhe("Você precisa estar autenticado para acessar este recurso.")
                .caminho(request.getRequestURI())
                .dataHora(LocalDateTime.now())
                .build();

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");
        response.getWriter().write(objectMapper.writeValueAsString(erro));
    }
}