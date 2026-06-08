package bg.fibank.transfers.account;

import bg.fibank.transfers.common.CurrencyCode;

import java.math.BigDecimal;

public record AccountResponse(String iban, String ownerName, CurrencyCode currency, BigDecimal balance) {
    static AccountResponse from(Account a) {
        return new AccountResponse(a.getIban(), a.getOwnerName(), a.getCurrency(), a.getBalance());
    }
}
