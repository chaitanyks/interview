package run;

/** Runs the tests of all designs, or only one: java -cp out run.Main snake */
public class Main {
    interface Test { void run() throws Exception; }

    public static volatile long count;
    private static int failed;
    private static String only = "";

    public static void main(String[] args) {
        if (args.length > 0) only = args[0];
        run("patterns", patterns.DesignTest::test);
        run("races", races.DesignTest::test);
        run("parkinglot", parkinglot.DesignTest::test);
        run("ratelimiter", ratelimiter.DesignTest::test);
        run("seatbooking", seatbooking.DesignTest::test);
        run("splitwise", splitwise.DesignTest::test);
        run("jobscheduler", jobscheduler.DesignTest::test);
        run("loadingcache", loadingcache.DesignTest::test);
        run("elevator", elevator.DesignTest::test);
        run("keyvaluestore", keyvaluestore.DesignTest::test);
        run("pubsub", pubsub.DesignTest::test);
        run("filesearch", filesearch.DesignTest::test);
        run("fooddelivery", fooddelivery.DesignTest::test);
        run("sharetrading", sharetrading.DesignTest::test);
        run("logger", logger.DesignTest::test);
        run("vendingmachine", vendingmachine.DesignTest::test);
        run("snake", snake.DesignTest::test);
        run("pizzaprices", pizzaprices.DesignTest::test);
        run("filesystem", filesystem.DesignTest::test);
        run("threads", threads.DesignTest::test);
        run("debugging", debugging.DesignTest::test);
        System.out.println(failed == 0 ? "All tests passed: " + count + " checks" : failed + " of the designs failed");
        System.exit(failed);                                // also ends threads that a test left behind
    }

    private static void run(String name, Test test) {
        if (!only.isEmpty() && !only.equals(name)) return;
        try {
            test.run();
            System.out.println(name + ": fine");
        } catch (Throwable e) {
            failed++;
            String where = "";
            for (var step : e.getStackTrace())
                if (step.getClassName().startsWith(name) && !step.getMethodName().equals("ok") && where.isEmpty())
                    where = step.getFileName() + ", line " + step.getLineNumber();
            System.out.println(name + ": FAILED in " + where + ". " + e);
        }
    }
}
