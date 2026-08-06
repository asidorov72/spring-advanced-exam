package bg.softuni.booknestadvanced.client;

import bg.softuni.booknestadvanced.model.dto.TransactionCreateRequest;
import bg.softuni.booknestadvanced.model.dto.TransactionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

@Component
public class TransactionServiceClient {

    private static final String API_KEY_HEADER = "X-API-KEY";

    private final RestClient restClient;

    public TransactionServiceClient(
            RestClient.Builder restClientBuilder,
            @Value("${booknest.transactions.base-url}") String baseUrl,
            @Value("${booknest.transactions.api-key}") String apiKey
    ) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader(API_KEY_HEADER, apiKey)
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
                .body(new ParameterizedTypeReference<>() {
                });
    }
}