package belkin.dev.bankingapplication.command;

public interface OperationCommand {
    void execute();

    ConsoleOperationType getOperationType();
}
