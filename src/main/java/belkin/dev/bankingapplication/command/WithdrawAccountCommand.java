package belkin.dev.bankingapplication.command;

import belkin.dev.bankingapplication.service.AccountService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class WithdrawAccountCommand implements OperationCommand {
    private final AccountService accountService;
    private final Scanner scanner;

    public WithdrawAccountCommand(AccountService accountService) {
        this.accountService = accountService;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void execute() {
        try {
            System.out.println("Введите ID счета для снятия:");
            int accountId = Integer.parseInt(scanner.nextLine().trim());

            System.out.println("Введите сумму для снятия:");
            Double amount = Double.parseDouble(scanner.nextLine().trim());

            if (amount <= 0) {
                System.out.println("Ошибка: Сумма снятия должна быть положительной");
                return;
            }
            accountService.withdraw(accountId, amount);
            System.out.println("Сумма " + amount + " снята со счета ID: " + accountId);

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Введите корректные числовые значения");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка снятия средств: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Неожиданная ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_WITHDRAW;
    }
}

