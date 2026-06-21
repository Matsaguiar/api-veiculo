package br.com.veiculo.exception;

import java.time.LocalDateTime;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import br.com.veiculo.dto.response.AppRespostaErroDTO;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<AppRespostaErroDTO> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        String parametro = ex.getName();

        String tipoEsperado =
                ex.getRequiredType() != null
                        ? ex.getRequiredType().getSimpleName()
                        : "tipo válido";

        return ResponseEntity.badRequest()
                .body(
                        criarErro(
                                HttpStatus.BAD_REQUEST,
                                "Parâmetro inválido",
                                "O parâmetro '" + parametro
                                        + "' deve ser do tipo "
                                        + tipoEsperado,
                                request
                        )
                );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<AppRespostaErroDTO> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        String detalhe = ex.getConstraintViolations()
                .stream()
                .map(v -> v.getMessage())
                .findFirst()
                .orElse("Parâmetro inválido");

        return ResponseEntity.badRequest()
                .body(
                        criarErro(
                                HttpStatus.BAD_REQUEST,
                                "Erro de validação",
                                detalhe,
                                request
                        )
                );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<AppRespostaErroDTO> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        String detalhe = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("Erro de validação");

        return ResponseEntity.badRequest()
                .body(
                        criarErro(
                                HttpStatus.BAD_REQUEST,
                                "Erro de validação",
                                detalhe,
                                request
                        )
                );
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<AppRespostaErroDTO> handleEntityNotFound(
            EntityNotFoundException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(
                        criarErro(
                                HttpStatus.NOT_FOUND,
                                "Registro não encontrado",
                                ex.getMessage(),
                                request
                        )
                );
    }

    @ExceptionHandler(AppVeiculoException.class)
    public ResponseEntity<AppRespostaErroDTO> handleAppVeiculo(
            AppVeiculoException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(
                        criarErro(
                                HttpStatus.CONFLICT,
                                "Conflito de dados",
                                ex.getMessage(),
                                request
                        )
                );
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<AppRespostaErroDTO> handleBadCredentials(
            BadCredentialsException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(
                        criarErro(
                                HttpStatus.UNAUTHORIZED,
                                "Credenciais inválidas",
                                "Login ou senha incorretos.",
                                request
                        )
                );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<AppRespostaErroDTO> handleDataIntegrity(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(
                        criarErro(
                                HttpStatus.CONFLICT,
                                "Conflito de dados",
                                "Operação viola uma restrição do banco de dados.",
                                request
                        )
                );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<AppRespostaErroDTO> handleMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return ResponseEntity.badRequest()
                .body(
                        criarErro(
                                HttpStatus.BAD_REQUEST,
                                "Requisição inválida",
                                "Corpo da requisição malformado ou inválido.",
                                request
                        )
                );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<AppRespostaErroDTO> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        return ResponseEntity.badRequest()
                .body(
                        criarErro(
                                HttpStatus.BAD_REQUEST,
                                "Parâmetro inválido",
                                ex.getMessage(),
                                request
                        )
                );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<AppRespostaErroDTO> handleGeneric(
            Exception ex,
            HttpServletRequest request) {

        log.error(
                "Erro não tratado na URL {}",
                request.getRequestURI(),
                ex
        );

        AppRespostaErroDTO erro = AppRespostaErroDTO.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .mensagem("Erro interno")
                .detalhe(ex.getMessage())
                .caminho(request.getRequestURI())
                .dataHora(LocalDateTime.now())
                .build();

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(erro);
    }

    private AppRespostaErroDTO criarErro(HttpStatus status, String mensagem, String detalhe, HttpServletRequest request) {

        return AppRespostaErroDTO.builder()
                .status(status.value())
                .mensagem(mensagem)
                .detalhe(detalhe)
                .caminho(request.getRequestURI())
                .dataHora(LocalDateTime.now())
                .build();
    }
    
}