package bg.softuni.booknestadvanced.web.admin.transactions;

import bg.softuni.booknestadvanced.client.TransactionServiceClient;
import bg.softuni.booknestadvanced.model.dto.TransactionResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/admin/transactions")
public class TransactionManagementController {

    private final TransactionServiceClient transactionServiceClient;

    public TransactionManagementController(
            TransactionServiceClient transactionServiceClient
    ) {
        this.transactionServiceClient = transactionServiceClient;
    }

    @GetMapping
    public ModelAndView transactions() {

        List<TransactionResponse> transactions =
                transactionServiceClient.getAllTransactions();

        return new ModelAndView("admin/transactions")
                .addObject("transactions", transactions)
                .addObject("activePage", "transactions");
    }
}