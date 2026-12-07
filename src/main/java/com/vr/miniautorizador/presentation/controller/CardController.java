package com.vr.miniautorizador.presentation.controller;

import com.vr.miniautorizador.application.usecase.CreateCardUseCase;
import com.vr.miniautorizador.application.usecase.GetBalanceUseCase;
import com.vr.miniautorizador.presentation.dto.CardRequest;
import com.vr.miniautorizador.presentation.dto.CardResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/cartoes")
@Tag(name = "Cartões", description = "Operações de criação e consulta de cartões")
public class CardController {

    private final CreateCardUseCase createCardUseCase;
    private final GetBalanceUseCase getBalanceUseCase;

    public CardController(CreateCardUseCase createCardUseCase, GetBalanceUseCase getBalanceUseCase) {
        this.createCardUseCase = createCardUseCase;
        this.getBalanceUseCase = getBalanceUseCase;
    }

    @Operation(
            summary = "Criar novo cartão",
            description = "Cria um novo cartão com saldo inicial de R$ 500,00"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Cartão criado com sucesso",
                    content = @Content(schema = @Schema(implementation = CardResponse.class))
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = "Cartão já existe",
                    content = @Content(schema = @Schema(implementation = CardResponse.class))
            )
    })
    @PostMapping
    public ResponseEntity<CardResponse> createCard(@RequestBody CardRequest request) {
        CreateCardUseCase.CreationResult result = createCardUseCase.execute(
                request.numeroCartao(),
                request.senha()
        );

        CardResponse response = CardResponse.fromDomain(result.card());
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.UNPROCESSABLE_ENTITY;

        return ResponseEntity.status(status).body(response);
    }

    @Operation(
            summary = "Consultar saldo",
            description = "Retorna o saldo atual do cartão"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Saldo retornado com sucesso",
                    content = @Content(schema = @Schema(implementation = BigDecimal.class, example = "500.00"))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cartão não encontrado",
                    content = @Content
            )
    })
    @GetMapping("/{numeroCartao}")
    public ResponseEntity<BigDecimal> getBalance(
            @Parameter(description = "Número do cartão (16 dígitos)", example = "6549873025634501")
            @PathVariable String numeroCartao) {
        return getBalanceUseCase.execute(numeroCartao)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
