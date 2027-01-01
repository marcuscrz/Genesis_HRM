package com.genesis.hrm.client.employee.data;

/**
 * Where salary is paid.
 *
 * @param payrollSync whether payroll has received the latest version of these details
 */
public record BankDetails(String bank, String accountHolder, String accountNumber, PayrollSync payrollSync) {

    public static final BankDetails EMPTY = new BankDetails("", "", "", PayrollSync.PENDING);

    public boolean isComplete() {
        return !bank.isBlank() && !accountHolder.isBlank() && !accountNumber.isBlank();
    }

    /** Whether the details payroll pays into are the same, ignoring the sync status. */
    public boolean sameAccount(BankDetails other) {
        return bank.equals(other.bank) && accountHolder.equals(other.accountHolder)
                && accountNumber.equals(other.accountNumber);
    }

    /** The account number with all but the first and last four digits hidden, e.g. "5141 •••• 4417". */
    public String maskedAccountNumber() {
        if (accountNumber.length() <= 8) {
            return accountNumber;
        }
        return accountNumber.substring(0, 4) + " •••• " + accountNumber.substring(accountNumber.length() - 4);
    }
}
