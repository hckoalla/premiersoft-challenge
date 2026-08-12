package com.serasa.desafio.cadastros;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class CadastroExceptionHandler {

    @ExceptionHandler(CodigoDuplicadoException.class)
    public ResponseEntity<Map<String, String>> tratarCodigoDuplicado(CodigoDuplicadoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(ReferenciaFilialInvalidaException.class)
    public ResponseEntity<Map<String, String>> tratarReferenciaFilialInvalida(ReferenciaFilialInvalidaException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(FilialNaoEncontradaException.class)
    public ResponseEntity<Map<String, String>> tratarFilialNaoEncontrada(FilialNaoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(BalancaNaoEncontradaException.class)
    public ResponseEntity<Map<String, String>> tratarBalancaNaoEncontrada(BalancaNaoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(FilialEmUsoException.class)
    public ResponseEntity<Map<String, String>> tratarFilialEmUso(FilialEmUsoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(CaminhaoNaoEncontradoException.class)
    public ResponseEntity<Map<String, String>> tratarCaminhaoNaoEncontrado(CaminhaoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(TipoGraoNaoEncontradoException.class)
    public ResponseEntity<Map<String, String>> tratarTipoGraoNaoEncontrado(TipoGraoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(ReferenciaInvalidaException.class)
    public ResponseEntity<Map<String, String>> tratarReferenciaInvalida(ReferenciaInvalidaException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(TransacaoTransporteNaoEncontradaException.class)
    public ResponseEntity<Map<String, String>> tratarTransacaoNaoEncontrada(TransacaoTransporteNaoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(TransacaoJaAbertaException.class)
    public ResponseEntity<Map<String, String>> tratarTransacaoJaAberta(TransacaoJaAbertaException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(TransacaoFechadaException.class)
    public ResponseEntity<Map<String, String>> tratarTransacaoFechada(TransacaoFechadaException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", ex.getMessage()));
    }
}
