package bg.softuni.booknestadvanced.web.admin.transactions;

import bg.softuni.booknestadvanced.client.TransactionServiceClient;
import bg.softuni.booknestadvanced.model.dto.TransactionResponse;
import bg.softuni.booknestadvanced.model.dto.TransactionViewDto;
import bg.softuni.booknestadvanced.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/transactions")
public class TransactionManagementController {

    private final TransactionServiceClient transactionServiceClient;
    private final UserService userService;

    public TransactionManagementController(
            TransactionServiceClient transactionServiceClient,
            UserService userService
    ) {
        this.transactionServiceClient = transactionServiceClient;
        this.userService = userService;
    }

    @GetMapping
    public ModelAndView transactions() {

        List<TransactionResponse> transactionResponses =
                transactionServiceClient.getAllTransactions();

        Set<UUID> userIds = transactionResponses.stream()
                .map(TransactionResponse::getUserId)
                .collect(Collectors.toSet());

        Map<UUID, String> usernamesById =
                userService.getUsernamesByIds(userIds);

        List<TransactionViewDto> transactions = transactionResponses.stream()
                .map(transaction -> new TransactionViewDto()
                        .setId(transaction.getId())
                        .setUsername(
                                usernamesById.getOrDefault(
                                        transaction.getUserId(),
                                        "Unknown user"
                                )
                        )
                        .setReservationId(transaction.getReservationId())
                        .setAmount(transaction.getAmount())
                        .setStatus(transaction.getStatus())
                        .setCreatedOn(transaction.getCreatedOn())
                )
                .toList();

        return new ModelAndView("admin/transactions")
                .addObject("transactions", transactions)
                .addObject("activePage", "transactions");
    }
}