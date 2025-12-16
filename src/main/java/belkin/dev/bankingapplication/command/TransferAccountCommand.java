package belkin.dev.bankingapplication.command;

import belkin.dev.bankingapplication.service.AccountService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class TransferAccountCommand implements OperationCommand {
    private final AccountService accountService;
    private final Scanner scanner;

    public TransferAccountCommand(AccountService accountService) {
        this.accountService = accountService;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void execute() {
        try {
            System.out.println("Введите ID счета-отправителя:");
            int fromAccountId = Integer.parseInt(scanner.nextLine().trim());

            System.out.println("Введите ID счета-получателя:");
            int toAccountId = Integer.parseInt(scanner.nextLine().trim());

            System.out.println("Введите сумму для перевода:");
            Double amount = Double.parseDouble(scanner.nextLine().trim());

            if (amount <= 0) {
                System.out.println("Ошибка: Сумма перевода должна быть положительной");
                return;
            }

            accountService.transfer(fromAccountId, toAccountId, amount);
            System.out.println("Сумма " + amount + " переведена с счета ID " + fromAccountId + " на счет ID " + toAccountId);

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Введите корректные числовые значения");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка перевода средств: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Неожиданная ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_TRANSFER;
    }
}

