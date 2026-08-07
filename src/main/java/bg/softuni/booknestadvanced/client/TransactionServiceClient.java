package bg.softuni.booknestadvanced.client;

import bg.softuni.booknestadvanced.exception.TransactionServiceException;
import bg.softuni.booknestadvanced.model.dto.TransactionCreateRequest;
import bg.softuni.booknestadvanced.model.dto.TransactionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import feign.FeignException;

import java.util.List;
import java.util.UUID;

@Component
public class TransactionServiceClient {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(TransactionServiceClient.class);

    private final TransactionFeignClient transactionFeignClient;

    public TransactionServiceClient(
            TransactionFeignClient transactionFeignClient
    ) {
        this.transactionFeignClient = transactionFeignClient;
    }

    public void createTransaction(TransactionCreateRequest request) {

        LOGGER.info(
                "Sending transaction creation request for reservation {}.",
                request.getReservationId()
        );

        try {

            transactionFeignClient.createTransaction(request);

            LOGGER.info(
                    "Transaction creation request for reservation {} completed successfully.",
                    request.getReservationId()
            );

        } catch (Exception ex) {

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

            transactionFeignClient.deleteTransactionByReservationId(
                    reservationId
            );

            LOGGER.info(
                    "Transaction deletion request for reservation {} completed successfully.",
                    reservationId
            );

        } catch (FeignException.NotFound ex) {

            LOGGER.warn(
                    "No transaction found for reservation {}. Reservation deletion will continue.",
                    reservationId
            );

        } catch (Exception ex) {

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

        LOGGER.info(
                "Retrieving all transactions from Transaction Service."
        );

        try {

            List<TransactionResponse> transactions =
                    transactionFeignClient.getAllTransactions();

            LOGGER.info(
                    "Retrieved {} transactions from Transaction Service.",
                    transactions == null ? 0 : transactions.size()
            );

            return transactions;

        } catch (Exception ex) {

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