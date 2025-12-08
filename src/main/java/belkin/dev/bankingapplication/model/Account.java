package belkin.dev.bankingapplication.model;

import java.util.Objects;

public class Account {
    private final int id;
    private final int userId;
    private int moneyAmount;

    public Account(int id, int userId, int moneyAmount) {
        this.id = id;
        this.userId = userId;
        this.moneyAmount = moneyAmount;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public int getMoneyAmount() {
        return moneyAmount;
    }

    public void setMoneyAmount(int moneyAmount) {
        this.moneyAmount = moneyAmount;
    }

    public void deposit(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма пополнения счета должна быть положительной: " + amount);
        }
        this.moneyAmount += amount;
    }

    public void withdraw(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Недостаточно средств. доступно: " + moneyAmount + ", запрошено: " + amount);
        }
        this.moneyAmount -= amount;
    }

    @Override
    public String toString() {
        return "Account[id=" + id + ", userId=" + userId + ", moneyAmount=" + moneyAmount + "]";
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return id == account.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
