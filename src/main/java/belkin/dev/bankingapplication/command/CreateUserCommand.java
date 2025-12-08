package belkin.dev.bankingapplication.command;

import belkin.dev.bankingapplication.model.User;
import belkin.dev.bankingapplication.service.UserService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class CreateUserCommand implements OperationCommand {
    private final UserService userService;
    private final Scanner scanner;

    public CreateUserCommand(UserService userService) {
        this.userService = userService;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void execute() {
        try {
            System.out.println("Введите логин для нового пользователя");
            String login = scanner.nextLine().trim();

            if (login.isEmpty()) {
                System.out.println("Ошибка: логин не может быть пустым!");
                return;
            }
            User user = userService.createUser(login);
            System.out.println(" Пользователь создан! " + user);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка создания пользователя: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.USER_CREATE;
    }

}
