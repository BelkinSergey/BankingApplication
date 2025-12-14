package belkin.dev.bankingapplication.service;

import belkin.dev.bankingapplication.TransactionHelper;
import belkin.dev.bankingapplication.model.Account;
import belkin.dev.bankingapplication.model.User;
import belkin.dev.bankingapplication.properties.AccountProperties;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AccountService {
    private final SessionFactory sessionFactory;
    private final AccountProperties accountProperties;
    private final TransactionHelper transactionHelper;

    public AccountService(SessionFactory sessionFactory, AccountProperties accountProperties, TransactionHelper transactionHelper) {
        this.sessionFactory = sessionFactory;
        this.accountProperties = accountProperties;
        this.transactionHelper = transactionHelper;
    }

    public Account createAccount(User user) {
        return transactionHelper.executionTransaction(session -> {
            Account account = new Account(user, accountProperties.getDefaultAmount());
            session.persist(account);
            user.getAccountList().add(account);
            return account;
        });

    }

    public Optional<Account> findAccountById(int accountId) {
        return transactionHelper.executionTransaction(session -> {
            return Optional.ofNullable(session.get(Account.class, accountId));
        });
    }

    public void deposit(int accountId, int amount) {
        transactionHelper.executionTransaction(session -> {
            Account account1 = session.get(Account.class, accountId);
            if (account1 == null) {
                throw new IllegalArgumentException("Аккаунт с id " + accountId + " не найден");
            }
            account1.setMoneyAmount(account1.getMoneyAmount() + amount);
        });
    }

    public void transfer(int fromAccountId, int toAccountId, Double amount) {

        transactionHelper.executionTransaction(session -> {
            Account accountFrom = session.get(Account.class, fromAccountId);
            if (accountFrom == null) {
                throw new IllegalArgumentException("Аккаунт с id " + fromAccountId + " не найден");
            }
            Account accountTo = session.get(Account.class, toAccountId);
            if (accountTo == null) {
                throw new IllegalArgumentException("Аккаунт с id " + toAccountId + " не найден");
            }
            if (accountFrom.getMoneyAmount() < amount) {
                throw new IllegalArgumentException("Недостаточно средств на аккаунте c id " + fromAccountId);
            }
            Double totalAmount = accountFrom.getUser() == accountTo.getUser() ? amount : amount +
                    (amount * accountProperties.getTransferCommission());
            accountFrom.setMoneyAmount(accountFrom.getMoneyAmount() - totalAmount);
            accountTo.setMoneyAmount(accountTo.getMoneyAmount() + amount);
        });
    }

    public List<Account> getAllUsersAccounts(int userId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM Account WHERE user.id = :userId", Account.class)
                    .setParameter("userId", userId).getResultList();
        }
    }

    public Account closeAccount(int accountId) {
        return transactionHelper.executionTransaction(session -> {
            Account account = session.get(Account.class, accountId);
            if (account == null) {
                throw new IllegalArgumentException("Аккаунта с id: " + accountId + " не существует");
            }
            List<Account> accounts = account.getUser().getAccountList();
            if (accounts.size() <= 1) {
                throw new IllegalArgumentException("Нельзя удалить единственныф аккаунт!");
            }
            Account acc = accounts.stream()
                    .filter(account1 -> account1.getId() != accountId)
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Аккаунт не найден!"));

            acc.setMoneyAmount(account.getMoneyAmount() + acc.getMoneyAmount());

            accounts.remove(account);
            session.remove(account);
            return account;
        });
    }

    public void withdraw(int accountId, Double amount) {
        transactionHelper.executionTransaction(session -> {
            Account account = session.get(Account.class, accountId);
            if (account == null) {
                throw new IllegalArgumentException("Аккаунта с id: " + accountId + " не существует");
            }
            if (account.getMoneyAmount() < amount) {
                throw new IllegalArgumentException("На аккаунте  с id: " + accountId + " недостсточно средств");
            }
            account.setMoneyAmount(account.getMoneyAmount() - amount);
        });
    }
}