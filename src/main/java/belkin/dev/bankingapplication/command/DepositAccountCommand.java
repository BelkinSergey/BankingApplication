package belkin.dev.bankingapplication.command;

import belkin.dev.bankingapplication.model.Account;
import belkin.dev.bankingapplication.service.AccountService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class DepositAccountCommand implements OperationCommand {
    private final AccountService accountService;
    private final Scanner scanner;

    public DepositAccountCommand(AccountService accountService) {
        this.accountService = accountService;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void execute() {
        try {
            System.out.println("Введите ID счета:");
            int accountId = Integer.parseInt(scanner.nextLine().trim());

            System.out.println("Введите сумму для пополнения:");
            int amount = Integer.parseInt(scanner.nextLine().trim());

            if (amount <= 0) {
                System.out.println("Ошибка: Сумма пополнения должна быть положительной");
                return;
            }
            Account account = accountService.findAccountById(accountId).orElseThrow(() ->
                    new IllegalArgumentException("Аккаунт с id:" + accountId + "не найден"));
            accountService.deposit(accountId, amount);
            System.out.println("Сумма " + amount + " пополнена на счет ID: " + accountId);

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Введите корректные числовые значения");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка пополнения счета: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Неожиданная ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_DEPOSIT;
    }
}
