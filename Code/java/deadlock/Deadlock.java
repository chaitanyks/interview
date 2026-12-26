/** Two transfers lock two accounts in opposite order. While it hangs, find the deadlock with: jcmd Deadlock Thread.print */
class Account {
    long cents = 1000;
}

public class Deadlock {
    static void transfer(Account from, Account to, long cents) {
        synchronized (from) {
            pause(300);                                     // makes the bad moment certain
            synchronized (to) {                             // repair: always lock the account with the smaller id first
                from.cents -= cents;
                to.cents += cents;
            }
        }
    }

    static void pause(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    public static void main(String[] args) {
        Account a = new Account(), b = new Account();
        new Thread(() -> transfer(a, b, 5), "transfer-1").start();
        new Thread(() -> transfer(b, a, 7), "transfer-2").start();
        System.out.println("process " + ProcessHandle.current().pid() + " hangs now, and ends by itself after a while");
        pause(args.length > 0 ? Long.parseLong(args[0]) : 60_000);
        System.exit(1);
    }
}
