package belkin.dev.bankingapplication.service;

import belkin.dev.bankingapplication.TransactionHelper;
import belkin.dev.bankingapplication.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final SessionFactory sessionFactory;
    private final TransactionHelper transactionHelper;

    public UserService(SessionFactory sessionFactory, TransactionHelper transactionHelper) {
        this.sessionFactory = sessionFactory;
        this.transactionHelper = transactionHelper;
    }

    public User createUser(String login) {
        User user = new User(login);
        return transactionHelper.executionTransaction(session -> {
            session.persist(user);
            return user;
        });
    }

    public Optional<User> findUserById(Integer id) {
        return transactionHelper.executionTransaction(session -> {
            return Optional.ofNullable(session.get(User.class, id));
        });
    }

    public List<User> getAllUsers() {

        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM User", User.class).list();
        }
    }
}