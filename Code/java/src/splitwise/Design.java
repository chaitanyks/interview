/* LLD guide, section 5.4: Splitwise */
package splitwise;

import java.math.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

record Share(String user, long cents) {}

interface SplitRule {
    List<Share> split(long total);
}

record Equally(List<String> users) implements SplitRule {
    public List<Share> split(long total) {
        long each = total / users.size(), extra = total % users.size();
        List<Share> shares = new ArrayList<>();
        for (int i = 0; i < users.size(); i++)              // the first few pay one cent more
            shares.add(new Share(users.get(i), each + (i < extra ? 1 : 0)));
        return shares;
    }
}

record ByPercent(Map<String, Integer> percent) implements SplitRule {
    public List<Share> split(long total) {
        List<Share> shares = new ArrayList<>();
        long given = 0;
        int sum = 0;
        for (var entry : percent.entrySet()) {
            sum += entry.getValue();
            long upToHere = total * sum / 100;              // round the running total only
            shares.add(new Share(entry.getKey(), upToHere - given));
            given = upToHere;
        }
        return shares;                                      // adds up exactly when sum is 100
    }
}


class Ledger {
    record Payment(String from, String to, long cents) {}

    private final Map<String, Long> balance = new HashMap<>();      // above zero: you are owed

    synchronized void addExpense(String payer, long total, SplitRule rule) {
        List<Share> shares = rule.split(total);
        long sum = shares.stream().mapToLong(Share::cents).sum();
        boolean negative = shares.stream().anyMatch(s -> s.cents() < 0);
        if (total <= 0 || sum != total || negative)         // one check protects every rule
            throw new IllegalArgumentException("shares add up to " + sum + ", not " + total);
        balance.merge(payer, total, Long::sum);
        for (Share s : shares) balance.merge(s.user(), -s.cents(), Long::sum);
    }

    synchronized List<Payment> settleUp() {                 // n people: at most n - 1 payments
        var largest = Comparator.comparingLong(Share::cents).reversed();
        var owed = new PriorityQueue<Share>(largest);
        var owes = new PriorityQueue<Share>(largest);
        balance.forEach((user, cents) -> {
            if (cents > 0) owed.add(new Share(user, cents));
            if (cents < 0) owes.add(new Share(user, -cents));
        });
        List<Payment> payments = new ArrayList<>();
        while (!owes.isEmpty()) {                           // largest debt pays largest credit
            Share from = owes.poll(), to = owed.poll();
            long cents = Math.min(from.cents(), to.cents());
            payments.add(new Payment(from.user(), to.user(), cents));
            if (from.cents() > cents) owes.add(new Share(from.user(), from.cents() - cents));
            if (to.cents() > cents) owed.add(new Share(to.user(), to.cents() - cents));
        }
        return payments;
    }
}
