package bg.softuni.booknestadvanced.client;

import bg.softuni.booknestadvanced.exception.TransactionServiceException;
import bg.softuni.booknestadvanced.model.dto.TransactionCreateRequest;
import bg.softuni.booknestadvanced.model.dto.TransactionResponse;
import bg.softuni.booknestadvanced.model.enums.TransactionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceClientTest {

    @Mock
    private TransactionFeignClient transactionFeignClient;

    private TransactionServiceClient transactionServiceClient;

    @BeforeEach
    void setUp() {
        transactionServiceClient =
                new TransactionServiceClient(transactionFeignClient);
    }

    @Test
    void getAllTransactionsShouldReturnTransactions() {

        TransactionResponse response = new TransactionResponse()
                .setId(UUID.randomUUID())
                .setUserId(UUID.randomUUID())
                .setReservationId(UUID.randomUUID())
                .setAmount(BigDecimal.valueOf(6.99))
                .setStatus(TransactionStatus.SUCCESSFUL);

        when(transactionFeignClient.getAllTransactions())
                .thenReturn(List.of(response));

        List<TransactionResponse> result =
                transactionServiceClient.getAllTransactions();

        assertEquals(1, result.size());
        assertEquals(response.getId(), result.get(0).getId());

        verify(transactionFeignClient).getAllTransactions();
    }

    @Test
    void createTransactionShouldCallFeignClient() {

        TransactionCreateRequest request = new TransactionCreateRequest()
                .setUserId(UUID.randomUUID())
                .setReservationId(UUID.randomUUID())
                .setAmount(BigDecimal.TEN);

        transactionServiceClient.createTransaction(request);

        verify(transactionFeignClient).createTransaction(request);
    }

    @Test
    void deleteTransactionShouldCallFeignClient() {

        UUID reservationId = UUID.randomUUID();

        transactionServiceClient.deleteTransactionByReservationId(reservationId);

        verify(transactionFeignClient)
                .deleteTransactionByReservationId(reservationId);
    }

    @Test
    void getAllTransactionsShouldThrowTransactionServiceException() {

        when(transactionFeignClient.getAllTransactions())
                .thenThrow(new RuntimeException("Service unavailable"));

        assertThrows(
                TransactionServiceException.class,
                () -> transactionServiceClient.getAllTransactions()
        );
    }

    @Test
    void createTransactionShouldThrowTransactionServiceException() {

        TransactionCreateRequest request = new TransactionCreateRequest()
                .setUserId(UUID.randomUUID())
                .setReservationId(UUID.randomUUID())
                .setAmount(BigDecimal.ONE);

        doThrow(new RuntimeException("Service unavailable"))
                .when(transactionFeignClient)
                .createTransaction(request);

        assertThrows(
                TransactionServiceException.class,
                () -> transactionServiceClient.createTransaction(request)
        );
    }

    @Test
    void deleteTransactionShouldThrowTransactionServiceException() {

        UUID reservationId = UUID.randomUUID();

        doThrow(new RuntimeException("Service unavailable"))
                .when(transactionFeignClient)
                .deleteTransactionByReservationId(reservationId);

        assertThrows(
                TransactionServiceException.class,
                () -> transactionServiceClient.deleteTransactionByReservationId(reservationId)
        );
    }
}