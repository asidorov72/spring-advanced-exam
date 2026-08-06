package bg.softuni.booknestadvanced.web.admin.transactions;

import bg.softuni.booknestadvanced.client.TransactionServiceClient;
import bg.softuni.booknestadvanced.model.dto.TransactionResponse;
import bg.softuni.booknestadvanced.model.enums.TransactionStatus;
import bg.softuni.booknestadvanced.service.ReservationService;
import bg.softuni.booknestadvanced.service.UserService;
import bg.softuni.booknestadvanced.config.SecurityConfig;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Test;

import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ActiveProfiles("test")
@WebMvcTest(TransactionManagementController.class)
@Import(SecurityConfig.class)
class TransactionManagementControllerTest {

    @MockitoBean
    private ReservationService reservationService;

    @MockitoBean
    private TransactionServiceClient transactionServiceClient;

    @MockitoBean
    private UserService userService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void transactionsWhenUserIsAdminShouldReturnTransactionsView() throws Exception {
        UUID transactionId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID reservationId = UUID.randomUUID();
        LocalDateTime createdOn = LocalDateTime.now();

        TransactionResponse transactionResponse = new TransactionResponse()
                .setId(transactionId)
                .setUserId(userId)
                .setReservationId(reservationId)
                .setAmount(BigDecimal.valueOf(6.99))
                .setStatus(TransactionStatus.SUCCESSFUL)
                .setCreatedOn(createdOn);

        when(transactionServiceClient.getAllTransactions())
                .thenReturn(List.of(transactionResponse));

        when(userService.getUsernamesByIds(anyCollection()))
                .thenReturn(Map.of(userId, "admin"));

        mockMvc.perform(get("/admin/transactions"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/transactions"))
                .andExpect(model().attribute("activePage", "transactions"))
                .andExpect(model().attribute("transactions", hasSize(1)))
                .andExpect(model().attribute(
                        "transactions",
                        hasItem(allOf(
                                hasProperty("id", is(transactionId)),
                                hasProperty("username", is("admin")),
                                hasProperty("reservationId", is(reservationId)),
                                hasProperty("amount", is(BigDecimal.valueOf(6.99))),
                                hasProperty("status", is(TransactionStatus.SUCCESSFUL)),
                                hasProperty("createdOn", is(createdOn))
                        ))
                ));
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void transactionsWhenUserIsNotAdminShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/admin/transactions"))
                .andExpect(status().isForbidden());
    }

    @Test
    void transactionsWhenUserIsAnonymousShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/admin/transactions"))
                .andExpect(status().is3xxRedirection());
    }
}