package belkin.dev.bankingapplication.properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AccountProperties {
    private final Double defaultAmount;
    private final double transferCommission;

    public AccountProperties(@Value("${account.default-amount:100}") Double defaultAmount,
                             @Value("${account.transfer-commission:0.02}") double transferCommission) {
        this.defaultAmount = defaultAmount;
        this.transferCommission = transferCommission;
    }

    public Double getDefaultAmount() {
        return defaultAmount;
    }

    public double getTransferCommission() {
        return transferCommission;
    }
}
