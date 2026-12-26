class Checkout {
    private final Bank bank;
    Checkout(Bank bank) { this.bank = bank; }

    String pay(String orderId, long cents) {
        for (int attempt = 1; ; attempt++) {
            try {
                return bank.charge(orderId, cents);         // the order id is the key: safe to repeat
            } catch (BankTimeout e) {
                if (attempt == 3) throw e;
            }
        }
    }
}
