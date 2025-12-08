package belkin.dev.bankingapplication.listener;

import belkin.dev.bankingapplication.command.ConsoleOperationType;
import belkin.dev.bankingapplication.command.OperationCommand;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

@Component
public class OperationsConsoleListener implements Runnable {
    private final Map<ConsoleOperationType, OperationCommand> commandMap;
    private final Scanner scanner;
    private volatile boolean running = true;

    public OperationsConsoleListener(List<OperationCommand> commands) {
        // Проверяем, что команды не null
        if (commands == null || commands.isEmpty()) {
            throw new IllegalStateException("No OperationCommand beans found");
        }

        // Создаем карту команд
        this.commandMap = commands.stream()
                .collect(Collectors.toMap(
                        OperationCommand::getOperationType,
                        command -> command
                ));
        this.scanner = new Scanner(System.in);

        System.out.println("Initialized with " + commands.size() + " commands: " + commandMap.keySet());
    }

    @Override
    public void run() {
        System.out.println("=== Банковское приложение запущено ===");

        while (running) {
            try {
                showAvailableOperations();
                String input = scanner.nextLine().trim();

                if ("exit".equalsIgnoreCase(input) || "quit".equalsIgnoreCase(input)) {
                    stop();
                    continue;
                }

                // Обрабатываем команду
                processCommand(input);

            } catch (Exception e) {
                System.out.println("Ошибка в главном цикле: " + e.getMessage());
                e.printStackTrace();
            }
        }

        System.out.println("Приложение завершено. До свидания!");
    }

    private void showAvailableOperations() {
        System.out.println("\nВыберите тип операции:");
        for (ConsoleOperationType operationType : ConsoleOperationType.values()) {
            System.out.println("- " + operationType.name());
        }
        System.out.println("- exit (для выхода)");
        System.out.print("Ваш выбор: ");
    }

    private void processCommand(String input) {
        try {
            ConsoleOperationType operationType = ConsoleOperationType.valueOf(input.toUpperCase());

            OperationCommand command = commandMap.get(operationType);

            if (command == null) {
                System.out.println("Ошибка: Команда для операции " + operationType + " не найдена");
                return;
            }

            // Выполняем команду
            System.out.println("Выполняется операция: " + operationType);
            command.execute();

        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: Неизвестная операция '" + input + "'");
            System.out.println("Используйте команды из списка выше");
        } catch (Exception e) {
            System.out.println("Ошибка выполнения команды: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void endListen() {
        System.out.println("Завершаем слушать поток...");
    }

    public void start() {
        System.out.println("Начинаем слушать поток...");
    }

    public void stop() {
        this.running = false;
        System.out.println("Завершение работы...");
    }

    public void close() {
        if (scanner != null) {
            scanner.close();
        }
    }
}

