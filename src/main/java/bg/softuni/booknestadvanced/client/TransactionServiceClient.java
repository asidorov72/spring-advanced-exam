package bg.softuni.booknestadvanced.client;

import bg.softuni.booknestadvanced.model.dto.TransactionCreateRequest;
import bg.softuni.booknestadvanced.model.dto.TransactionResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;
import java.util.List;

@Component
public class TransactionServiceClient {

    private final RestClient restClient;

    public TransactionServiceClient(
            RestClient.Builder restClientBuilder,
            @Value("${booknest.transactions.base-url}") String baseUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    public void createTransaction(TransactionCreateRequest request) {
        restClient.post()
                .uri("/api/transactions")
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public void deleteTransactionByReservationId(UUID reservationId) {
        restClient.delete()
                .uri(
                        "/api/transactions/reservation/{reservationId}",
                        reservationId
                )
                .retrieve()
                .toBodilessEntity();
    }

    public List<TransactionResponse> getAllTransactions() {
        return restClient.get()
                .uri("/api/transactions")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}