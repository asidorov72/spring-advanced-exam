package bg.softuni.booknestadvanced.model.dto;

import bg.softuni.booknestadvanced.model.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class TransactionViewDto {

    private UUID id;
    private String username;
    private UUID reservationId;
    private BigDecimal amount;
    private TransactionStatus status;
    private LocalDateTime createdOn;

    public UUID getId() {
        return id;
    }

    public TransactionViewDto setId(UUID id) {
        this.id = id;
        return this;
    }

    public String getUsername() {
        return username;
    }

    public TransactionViewDto setUsername(String username) {
        this.username = username;
        return this;
    }

    public UUID getReservationId() {
        return reservationId;
    }

    public TransactionViewDto setReservationId(UUID reservationId) {
        this.reservationId = reservationId;
        return this;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionViewDto setAmount(BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public TransactionViewDto setStatus(TransactionStatus status) {
        this.status = status;
        return this;
    }

    public LocalDateTime getCreatedOn() {
        return createdOn;
    }

    public TransactionViewDto setCreatedOn(LocalDateTime createdOn) {
        this.createdOn = createdOn;
        return this;
    }
}