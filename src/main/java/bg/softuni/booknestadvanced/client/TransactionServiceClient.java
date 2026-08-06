package bg.softuni.booknestadvanced.client;

import bg.softuni.booknestadvanced.exception.TransactionServiceException;
import bg.softuni.booknestadvanced.model.dto.TransactionCreateRequest;
import bg.softuni.booknestadvanced.model.dto.TransactionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.UUID;

@Component
public class TransactionServiceClient {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(TransactionServiceClient.class);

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

        LOGGER.info(
                "Sending transaction creation request for reservation {}.",
                request.getReservationId()
        );

        try {
            restClient.post()
                    .uri("/api/transactions")
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();

            LOGGER.info(
                    "Transaction creation request for reservation {} completed successfully.",
                    request.getReservationId()
            );

        } catch (RestClientException ex) {

            LOGGER.error(
                    "Failed to create transaction for reservation {}.",
                    request.getReservationId(),
                    ex
            );

            throw new TransactionServiceException(
                    "Transaction Service failed to create a transaction for reservation '%s'."
                            .formatted(request.getReservationId())
            );
        }
    }

    public void deleteTransactionByReservationId(UUID reservationId) {

        LOGGER.info(
                "Sending transaction deletion request for reservation {}.",
                reservationId
        );

        try {
            restClient.delete()
                    .uri(
                            "/api/transactions/reservation/{reservationId}",
                            reservationId
                    )
                    .retrieve()
                    .toBodilessEntity();

            LOGGER.info(
                    "Transaction deletion request for reservation {} completed successfully.",
                    reservationId
            );

        } catch (RestClientException ex) {

            LOGGER.error(
                    "Failed to delete transaction for reservation {}.",
                    reservationId,
                    ex
            );

            throw new TransactionServiceException(
                    "Transaction Service failed to delete the transaction for reservation '%s'."
                            .formatted(reservationId)
            );
        }
    }

    public List<TransactionResponse> getAllTransactions() {

        LOGGER.info("Retrieving all transactions from Transaction Service.");

        try {
            List<TransactionResponse> transactions = restClient.get()
                    .uri("/api/transactions")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });

            LOGGER.info(
                    "Retrieved {} transactions from Transaction Service.",
                    transactions == null ? 0 : transactions.size()
            );

            return transactions;

        } catch (RestClientException ex) {

            LOGGER.error(
                    "Failed to retrieve transactions from Transaction Service.",
                    ex
            );

            throw new TransactionServiceException(
                    "Transaction Service is currently unavailable."
            );
        }
    }
}