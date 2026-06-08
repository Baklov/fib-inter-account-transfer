package bg.fibank.transfers.account;

import bg.fibank.transfers.common.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountRepository repo;

    public AccountController(AccountRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<AccountResponse> all() {
        return repo.findAll().stream().map(AccountResponse::from).toList();
    }

    @GetMapping("/{iban}")
    public AccountResponse one(@PathVariable String iban) {
        return repo.findByIban(iban).map(AccountResponse::from).orElseThrow(() -> new BusinessException("Account not found", HttpStatus.NOT_FOUND));
    }
}
