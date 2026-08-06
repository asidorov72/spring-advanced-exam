package bg.softuni.booknestadvanced.client;

import bg.softuni.booknestadvanced.model.dto.TransactionCreateRequest;
import bg.softuni.booknestadvanced.model.dto.TransactionResponse;
import bg.softuni.booknestadvanced.model.enums.TransactionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TransactionServiceClientTest {

    private static final String BASE_URL = "http://localhost:8099";
    private static final String API_KEY_HEADER = "X-API-KEY";
    private static final String API_KEY = "test-api-key";

    private MockRestServiceServer mockServer;
    private TransactionServiceClient transactionServiceClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder restClientBuilder = RestClient.builder();

        mockServer = MockRestServiceServer
                .bindTo(restClientBuilder)
                .build();

        transactionServiceClient = new TransactionServiceClient(
                restClientBuilder,
                BASE_URL,
                API_KEY
        );
    }

    @Test
    void getAllTransactionsShouldSendApiKeyAndReturnTransactions() {
        UUID transactionId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID reservationId = UUID.randomUUID();

        String responseBody = """
                [
                  {
                    "id": "%s",
                    "amount": 6.99,
                    "status": "SUCCESSFUL",
                    "userId": "%s",
                    "reservationId": "%s"
                  }
                ]
                """.formatted(transactionId, userId, reservationId);

        mockServer.expect(requestTo(BASE_URL + "/api/transactions"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(API_KEY_HEADER, API_KEY))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        List<TransactionResponse> transactions =
                transactionServiceClient.getAllTransactions();

        assertEquals(1, transactions.size());
        assertEquals(transactionId, transactions.get(0).getId());
        assertEquals(userId, transactions.get(0).getUserId());
        assertEquals(reservationId, transactions.get(0).getReservationId());
        assertEquals(BigDecimal.valueOf(6.99), transactions.get(0).getAmount());
        assertEquals(TransactionStatus.SUCCESSFUL, transactions.get(0).getStatus());

        mockServer.verify();
    }

    @Test
    void createTransactionShouldSendApiKeyAndRequestBody() {
        UUID userId = UUID.randomUUID();
        UUID reservationId = UUID.randomUUID();

        TransactionCreateRequest request = new TransactionCreateRequest()
                .setUserId(userId)
                .setReservationId(reservationId)
                .setAmount(BigDecimal.valueOf(6.99));

        mockServer.expect(requestTo(BASE_URL + "/api/transactions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(API_KEY_HEADER, API_KEY))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                          "userId": "%s",
                          "reservationId": "%s",
                          "amount": 6.99
                        }
                        """.formatted(userId, reservationId)))
                .andRespond(withSuccess());

        transactionServiceClient.createTransaction(request);

        mockServer.verify();
    }

    @Test
    void deleteTransactionShouldSendApiKeyAndReservationId() {
        UUID reservationId = UUID.randomUUID();

        mockServer.expect(requestTo(
                        BASE_URL
                                + "/api/transactions/reservation/"
                                + reservationId
                ))
                .andExpect(method(HttpMethod.DELETE))
                .andExpect(header(API_KEY_HEADER, API_KEY))
                .andRespond(withNoContent());

        transactionServiceClient
                .deleteTransactionByReservationId(reservationId);

        mockServer.verify();
    }
}