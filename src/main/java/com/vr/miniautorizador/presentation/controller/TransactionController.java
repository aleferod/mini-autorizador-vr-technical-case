package com.vr.miniautorizador.presentation.controller;

import com.vr.miniautorizador.application.usecase.AuthorizeTransactionUseCase;
import com.vr.miniautorizador.domain.transaction.TransactionResult;
import com.vr.miniautorizador.presentation.dto.TransactionRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transacoes")
public class TransactionController {

    private final AuthorizeTransactionUseCase authorizeTransactionUseCase;

    public TransactionController(AuthorizeTransactionUseCase authorizeTransactionUseCase) {
        this.authorizeTransactionUseCase = authorizeTransactionUseCase;
    }

    @PostMapping
    public ResponseEntity<String> authorizeTransaction(@RequestBody TransactionRequest request) {
        TransactionResult result = authorizeTransactionUseCase.execute(
                request.idempotencyKey(),
                request.numeroCartao(),
                request.senhaCartao(),
                request.valor()
        );

        return mapResponse(result);
    }

    private ResponseEntity<String> mapResponse(TransactionResult result) {
        return switch (result) {
            case OK -> ResponseEntity.status(HttpStatus.CREATED).body(result.name());
            case SALDO_INSUFICIENTE, SENHA_INVALIDA, CARTAO_INEXISTENTE ->
                    ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(result.name());
        };
    }
}
