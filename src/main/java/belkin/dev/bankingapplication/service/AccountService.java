package belkin.dev.bankingapplication.service;

import belkin.dev.bankingapplication.model.Account;
import belkin.dev.bankingapplication.properties.AccountProperties;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class AccountService {
    private final AtomicInteger idCounter = new AtomicInteger();
    private final AccountProperties accountProperties;
    private final Map<Integer, Account> accountMap;

    public AccountService(AccountProperties accountProperties) {
        this.accountProperties = accountProperties;
        this.accountMap = new HashMap<>();
    }

    public Account createAccount(int userId) {
        int newAccountId = idCounter.incrementAndGet();
        Account account = new Account(newAccountId, userId, accountProperties.getDefaultAmount());
        accountMap.put(newAccountId, account);
        return account;
    }

    public Optional<Account> findAccountById(int accountID) {
        return Optional.ofNullable(accountMap.get(accountID));
    }

    public void deposit(int accountId, int amount) {
        Account account = findAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Счет с ID " + accountId + " не найден!"));

        account.setMoneyAmount(amount + account.getMoneyAmount());
    }

    public void transfer(int fromAccountId, int toAccountId, int amount) {
        Account fromAccount = findAccountById(fromAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Счет-отправитель с ID " + fromAccountId + " не найден!"));

        Account toAccount = findAccountById(toAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Счет с ID " + toAccountId + " не найден!"));

        if (amount > fromAccount.getMoneyAmount()) {
            throw new IllegalArgumentException(" Недостаточно средств на счете ID " + fromAccountId +
                    ". Доступно: " + fromAccount.getMoneyAmount() + ", запрошено: " + amount);
        }
        int amountToTransfer = amount;
        if (fromAccount.getUserId() != toAccount.getUserId()) {
            double commission = amount * accountProperties.getTransferCommission();
            amountToTransfer = amount - (int) Math.round(commission);

            fromAccount.withdraw(amount);
            toAccount.deposit(amountToTransfer);
        } else {
            fromAccount.withdraw(amount);
            toAccount.deposit(amountToTransfer);
        }
    }

    public List<Account> getAllUsersAccounts(int accountId) {
        Account account1 = accountMap.get(accountId);
        int userId = account1.getUserId();
        return accountMap.values().stream()
                .filter(account -> account.getUserId() == userId)
                .toList();
    }

    public Account closeAccount(int accountId) {
        Account accountToClose = findAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("счет с ID: " + accountId + " не найден!"));

        List<Account> userAccountList = getAllUsersAccounts(accountId);

        if (userAccountList.size() <= 1) {
            throw new IllegalArgumentException("Нельзя закрыть единственный счет пользователя!");
        }

        Account firstAccount = userAccountList.stream()
                .filter(acc -> acc.getId() != accountId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Не найден счет для перевода средств!"));
        int remainingAmount = accountToClose.getMoneyAmount();
        if (remainingAmount > 0) {
            firstAccount.deposit(remainingAmount);
        }

        accountMap.remove(accountId);
        return accountToClose;


    }

    public void withdraw(int accountId, int amount) {
        Account account = findAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Счет с ID " + accountId + " не найден"));
        if (account.getMoneyAmount() < amount) {
            throw new IllegalArgumentException("Сумма списания превышает сумму на счете!");
        }
        account.withdraw(amount);

    }
}


