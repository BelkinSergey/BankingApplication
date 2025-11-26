package belkin.dev.bankingapplication.command;

import belkin.dev.bankingapplication.model.Account;
import belkin.dev.bankingapplication.model.User;
import belkin.dev.bankingapplication.service.AccountService;
import belkin.dev.bankingapplication.service.UserService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class CreateAccountCommand implements OperationCommand {
    private final AccountService accountService;
    private final UserService userService;
    private final Scanner scanner;

    public CreateAccountCommand(AccountService accountService, UserService userService) {
        this.accountService = accountService;
        this.userService = userService;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void execute() {
        try {
            System.out.println("Введите ID пользователя для создания счета:");
            int userId = Integer.parseInt(scanner.nextLine().trim());

            User user = userService.findUserById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь с ID " + userId + " не найден"));

            Account account = accountService.createAccount(userId);
            user.addAccount(account);
            System.out.println("Новый счет создан с ID: " + account.getId() + " для пользователя: " + user.getLogin());

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Введите корректный числовой ID");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка создания счета: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Неожиданная ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_CREATE;
    }

}
