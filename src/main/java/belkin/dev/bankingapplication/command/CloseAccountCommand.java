package belkin.dev.bankingapplication.command;

import belkin.dev.bankingapplication.model.Account;
import belkin.dev.bankingapplication.model.User;
import belkin.dev.bankingapplication.service.AccountService;
import belkin.dev.bankingapplication.service.UserService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class CloseAccountCommand implements OperationCommand {
    private final AccountService accountService;
    private final Scanner scanner;
    private final UserService userService;

    public CloseAccountCommand(AccountService accountService, UserService userService) {
        this.accountService = accountService;
        this.userService = userService;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void execute() {
        try {
            System.out.println("Введите ID счета для закрытия:");
            int accountId = Integer.parseInt(scanner.nextLine().trim());

            Account account = accountService.closeAccount(accountId);
            int userId = account.getUserId();
            User user = userService.findUserById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь с ID " + userId + " не найден"));
            user.getAccountList().remove(account);
            System.out.println("Счет с ID " + accountId + " успешно закрыт");

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Введите корректный числовой ID");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка закрытия счета: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Неожиданная ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_CLOSE;
    }
}

