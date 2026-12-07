package com.vr.miniautorizador.infrastructure.persistence.entity;

import com.vr.miniautorizador.domain.card.Card;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@NoArgsConstructor
@Entity
@Table(name = "cartoes")
public class CardEntity {

    @Id
    @Column(name = "numero_cartao", length = 16)
    private String cardNumber;

    @Setter
    @Getter
    @Column(name = "senha", nullable = false)
    private String password;

    @Column(name = "saldo", nullable = false, precision = 10, scale = 2)
    private BigDecimal balance;

    @Version
    @Column(name = "version")
    private Long version;

    public CardEntity(String cardNumber, String password, BigDecimal balance, Long version) {
        this.cardNumber = cardNumber;
        this.password = password;
        this.balance = balance;
        this.version = version;
    }

    public static CardEntity fromDomain(Card card) {
        return new CardEntity(
                card.getCardNumber(),
                card.getPassword(),
                card.getBalance(),
                card.getVersion()
        );
    }

    public Card toDomain() {
        return Card.reconstitute(cardNumber, password, balance, version);
    }

}
