package com.vr.miniautorizador.presentation.controller;

import com.vr.miniautorizador.application.usecase.CreateCardUseCase;
import com.vr.miniautorizador.application.usecase.GetBalanceUseCase;
import com.vr.miniautorizador.presentation.dto.CardRequest;
import com.vr.miniautorizador.presentation.dto.CardResponse;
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
public class CardController {

    private final CreateCardUseCase createCardUseCase;
    private final GetBalanceUseCase getBalanceUseCase;

    public CardController(CreateCardUseCase createCardUseCase, GetBalanceUseCase getBalanceUseCase) {
        this.createCardUseCase = createCardUseCase;
        this.getBalanceUseCase = getBalanceUseCase;
    }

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

    @GetMapping("/{numeroCartao}")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable String numeroCartao) {
        return getBalanceUseCase.execute(numeroCartao)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
