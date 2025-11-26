package belkin.dev.bankingapplication.service;

import belkin.dev.bankingapplication.model.Account;
import belkin.dev.bankingapplication.model.User;
import belkin.dev.bankingapplication.properties.AccountProperties;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class UserService {
    private final Map<Integer, User> users = new HashMap<>();
    private final AtomicInteger idCounter = new AtomicInteger();
    private final AccountProperties accountProperties;
    private final AccountService accountService;

    public UserService(AccountProperties accountProperties, AccountService accountService) {
        this.accountProperties = accountProperties;
        this.accountService = accountService;
    }

    public User createUser(String login) {
        if (findUserByLogin(login).isPresent()) {
            throw new IllegalArgumentException("Пользователь с логином: " + login + " уже существует!");
        }
        int newUserId = idCounter.incrementAndGet();
        User user = new User(newUserId, login, new ArrayList<>());

        Account firstAccount = accountService.createAccount(newUserId);

        user.addAccount(firstAccount);

        users.put(newUserId, user);

        return user;
    }

    public Optional<User> findUserById(int id) {
        return Optional.ofNullable(users.get(id));
    }

    public Optional<User> findUserByLogin(String login) {
        return users.values().stream()
                .filter(user -> user.getLogin().equals(login))
                .findFirst();
    }

    public List<User> getAllUsers() {
        return users.values().stream().toList();
    }

    public int getUserCount() {
        return users.size();
    }

}
