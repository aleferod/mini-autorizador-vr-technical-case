package com.vr.miniautorizador.presentation.controller;

import com.vr.miniautorizador.application.usecase.AuthorizeTransactionUseCase;
import com.vr.miniautorizador.domain.transaction.TransactionResult;
import com.vr.miniautorizador.presentation.dto.TransactionRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transacoes")
@Tag(name = "Transações", description = "Autorização de transações")
public class TransactionController {

    private final AuthorizeTransactionUseCase authorizeTransactionUseCase;

    public TransactionController(AuthorizeTransactionUseCase authorizeTransactionUseCase) {
        this.authorizeTransactionUseCase = authorizeTransactionUseCase;
    }

    @Operation(
            summary = "Autorizar transação",
            description = """
                    Autoriza uma transação de débito no cartão.

                    Validações realizadas:
                    - Cartão deve existir
                    - Senha deve estar correta
                    - Saldo deve ser suficiente

                    A operação é idempotente através do campo idempotencyKey.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Transação autorizada (OK)",
                    content = @Content(schema = @Schema(type = "string", example = "OK"))
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = "Transação não autorizada",
                    content = @Content(schema = @Schema(
                            type = "string",
                            allowableValues = {"SALDO_INSUFICIENTE", "SENHA_INVALIDA", "CARTAO_INEXISTENTE"}
                    ))
            )
    })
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
