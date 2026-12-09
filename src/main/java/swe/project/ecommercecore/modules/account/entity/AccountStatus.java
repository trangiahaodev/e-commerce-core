package swe.project.ecommercecore.modules.account.entity;

public enum AccountStatus {
    ACTIVE("Active"),
    BANNED("Banned");

    private final String accountStatus;

    AccountStatus(String status) {
        this.accountStatus = status;
    }

    public String getAccountStatus() {
        return accountStatus;
    }
}
