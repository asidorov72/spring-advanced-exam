package bg.softuni.booknestadvanced.model.dto;

import bg.softuni.booknestadvanced.model.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class TransactionResponse {

    private UUID id;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private BigDecimal amount;
    private TransactionStatus status;
    private UUID userId;
    private UUID reservationId;
    private String username;

    public UUID getId() {
        return id;
    }

    public TransactionResponse setId(UUID id) {
        this.id = id;
        return this;
    }

    public LocalDateTime getCreatedOn() {
        return createdOn;
    }

    public TransactionResponse setCreatedOn(LocalDateTime createdOn) {
        this.createdOn = createdOn;
        return this;
    }

    public LocalDateTime getUpdatedOn() {
        return updatedOn;
    }

    public TransactionResponse setUpdatedOn(LocalDateTime updatedOn) {
        this.updatedOn = updatedOn;
        return this;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionResponse setAmount(BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public TransactionResponse setStatus(TransactionStatus status) {
        this.status = status;
        return this;
    }

    public UUID getUserId() {
        return userId;
    }

    public TransactionResponse setUserId(UUID userId) {
        this.userId = userId;
        return this;
    }

    public UUID getReservationId() {
        return reservationId;
    }

    public TransactionResponse setReservationId(UUID reservationId) {
        this.reservationId = reservationId;
        return this;
    }
}