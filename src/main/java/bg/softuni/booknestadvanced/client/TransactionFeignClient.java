package bg.softuni.booknestadvanced.client;

import bg.softuni.booknestadvanced.model.dto.TransactionCreateRequest;
import bg.softuni.booknestadvanced.model.dto.TransactionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@FeignClient(
        name = "transaction-service",
        url = "${booknest.transactions.base-url}",
        configuration = TransactionFeignConfig.class
)
public interface TransactionFeignClient {

    @PostMapping("/api/transactions")
    void createTransaction(
            @RequestBody TransactionCreateRequest request
    );

    @DeleteMapping("/api/transactions/reservation/{reservationId}")
    void deleteTransactionByReservationId(
            @PathVariable UUID reservationId
    );

    @GetMapping("/api/transactions")
    List<TransactionResponse> getAllTransactions();
}