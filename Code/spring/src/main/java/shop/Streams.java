package shop;

import static java.util.Comparator.*;
import static java.util.stream.Collectors.*;

import java.util.*;
import java.util.function.Function;
import java.util.stream.*;

/** The stream questions that come up most often. */
public class Streams {
    public record Person(String name, String dept, long salary) {}

    // [streams]
    static Map<String, Double> averagePerDept(List<Person> people) {
        return people.stream().collect(groupingBy(Person::dept, averagingLong(Person::salary)));
    }

    static Map<String, Optional<Person>> bestPaid(List<Person> people) {
        return people.stream()
            .collect(groupingBy(Person::dept, maxBy(comparingLong(Person::salary))));
    }

    static OptionalLong secondHighest(List<Person> people) {            // equal salaries count once
        return people.stream().mapToLong(Person::salary).distinct()
            .boxed().sorted(reverseOrder()).skip(1).mapToLong(x -> x).findFirst();
    }

    static Optional<Character> firstWithoutARepeat(String text) {         // linked: keeps the order
        Map<Character, Long> count = text.chars().mapToObj(c -> (char) c)
            .collect(groupingBy(Function.identity(), LinkedHashMap::new, counting()));
        return count.entrySet().stream()
            .filter(e -> e.getValue() == 1).map(Map.Entry::getKey).findFirst();
    }

    static Collection<List<String>> anagrams(List<String> words) {
        return words.stream().collect(groupingBy(
            w -> w.chars().sorted().mapToObj(c -> "" + (char) c).collect(joining()))).values();
    }

    static List<String> mostCommon(List<String> words, int k) {            // then by the alphabet
        return words.stream().collect(groupingBy(w -> w, counting())).entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                .thenComparing(Map.Entry.comparingByKey()))
            .limit(k).map(Map.Entry::getKey).toList();
    }

    static Map<String, Long> salaries(List<Person> people) {  // or a second Asha throws
        return people.stream().collect(toMap(Person::name, Person::salary, Long::sum));
    }

    static Map<Boolean, List<Integer>> evenAndOdd(int n) {
        return IntStream.rangeClosed(1, n).boxed().collect(partitioningBy(i -> i % 2 == 0));
    }
    // [/streams]
}
