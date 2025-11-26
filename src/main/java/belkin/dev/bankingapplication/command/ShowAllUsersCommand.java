package belkin.dev.bankingapplication.command;

import belkin.dev.bankingapplication.model.User;
import belkin.dev.bankingapplication.service.UserService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ShowAllUsersCommand implements OperationCommand {
    private final UserService userService;

    public ShowAllUsersCommand(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void execute() {
        try {
            List<User> users = userService.getAllUsers();

            if (users.isEmpty()) {
                System.out.println("В системе нет пользователей.");
                return;
            }

            System.out.println("Список всех пользователей:");
            for (User user : users) {
                System.out.println(user);
            }

        } catch (Exception e) {
            System.out.println("Ошибка при показе пользователей: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.SHOW_ALL_USERS;
    }


}
