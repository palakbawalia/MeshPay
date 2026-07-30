package com.meshPay.service;
import com.meshPay.exception.AccountNotFoundException;
import com.meshPay.dto.AccountResponse;
import com.meshPay.dto.CreateAccountRequest;
import com.meshPay.model.Account;
import com.meshPay.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    // constructor injection -- preferred over @Autowired on fields,
    // makes dependencies explicit and easy to mock in tests
    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public AccountResponse createAccount(CreateAccountRequest request) {
        Account account = new Account();
        account.setOwnerName(request.getOwnerName());
        account.setBalance(request.getInitialBalance());

        Account saved = accountRepository.save(account);
        return toResponse(saved);
    }

    public AccountResponse getAccount(UUID id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        return toResponse(account);
    }

    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(account.getId(), account.getOwnerName(), account.getBalance());
    }
}