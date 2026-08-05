package bg.softuni.booknestadvanced.model.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class TransactionCreateRequest {

    private UUID userId;
    private UUID reservationId;
    private BigDecimal amount;

    public UUID getUserId() {
        return userId;
    }

    public TransactionCreateRequest setUserId(UUID userId) {
        this.userId = userId;
        return this;
    }

    public UUID getReservationId() {
        return reservationId;
    }

    public TransactionCreateRequest setReservationId(UUID reservationId) {
        this.reservationId = reservationId;
        return this;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionCreateRequest setAmount(BigDecimal amount) {
        this.amount = amount;
        return this;
    }
}