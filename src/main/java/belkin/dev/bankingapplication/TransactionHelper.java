package belkin.dev.bankingapplication;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;
import java.util.function.Function;

@Component
public class TransactionHelper {

    private final SessionFactory sessionFactory;

    public TransactionHelper(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void executionTransaction(Consumer<Session> action) {

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.getTransaction();
            transaction.begin();
            try {
                action.accept(session);
                transaction.commit();
            } catch (Exception e) {
                if (transaction.getStatus().canRollback()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public <T> T executionTransaction(Function<Session, T> action) {

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.getTransaction();
            transaction.begin();
            try {
                var result = action.apply(session);
                transaction.commit();
                return result;
            } catch (Exception e) {
                if (transaction.getStatus().canRollback()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }
}
