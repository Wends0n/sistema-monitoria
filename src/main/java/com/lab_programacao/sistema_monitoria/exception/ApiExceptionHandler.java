package com.lab_programacao.sistema_monitoria.exception;

import com.lab_programacao.sistema_monitoria.dto.ErroResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ErroResponse> autenticacao(AuthenticationException e, HttpServletRequest r) {
        return resposta(HttpStatus.UNAUTHORIZED.value(), "Credenciais inválidas", r, Map.of());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ResponseEntity<ErroResponse> ausente(RecursoNaoEncontradoException e, HttpServletRequest r) {
        return resposta(404, e.getMessage(), r, Map.of());
    }
    @ExceptionHandler({AcessoNegadoException.class, AccessDeniedException.class})
    ResponseEntity<ErroResponse> acesso(Exception e, HttpServletRequest r) {
        return resposta(403, "Acesso negado", r, Map.of());
    }
    @ExceptionHandler(ConflitoException.class)
    ResponseEntity<ErroResponse> conflito(ConflitoException e, HttpServletRequest r) {
        return resposta(409, e.getMessage(), r, Map.of());
    }
    @ExceptionHandler(org.springframework.dao.OptimisticLockingFailureException.class)
    ResponseEntity<ErroResponse> concorrencia(Exception e, HttpServletRequest r) {
        return resposta(409, "Registro alterado. Tente novamente", r, Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErroResponse> integridade(DataIntegrityViolationException e, HttpServletRequest r) {
        return resposta(409, "Operação conflita com registros existentes", r, Map.of());
    }
    @ExceptionHandler(RegraNegocioException.class)
    ResponseEntity<ErroResponse> regra(RegraNegocioException e, HttpServletRequest r) {
        return resposta(400, e.getMessage(), r, Map.of());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException e, HttpServletRequest r) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(erro -> campos.putIfAbsent(erro.getField(), erro.getDefaultMessage()));
        return resposta(400, "Campos inválidos", r, campos);
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            HandlerMethodValidationException.class, ConstraintViolationException.class})
    ResponseEntity<ErroResponse> entrada(Exception e, HttpServletRequest r) {
        return resposta(400, "Requisição inválida", r, Map.of());
    }
    private ResponseEntity<ErroResponse> resposta(int status, String mensagem, HttpServletRequest r, Map<String, String> campos) {
        return ResponseEntity.status(status).body(new ErroResponse(Instant.now(), status, mensagem, r.getRequestURI(), campos));
    }
}
