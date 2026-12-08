package practice.stream;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Stream 综合练习（2026-12-08 · 模块 E Day 4）
 *
 * 课内范围：黑马 Stream流-06 综合练习。
 * 只用前五集出现过的 API：filter / map / sorted / limit / collect / joining /
 * groupingBy / mapToInt / average / anyMatch。
 *
 * 这题组的意义：把「中间方法」和「终结方法」串成一条完整流水线。
 * 你要习惯的是「先想清楚数据从哪来、经过什么形变、最后收成什么」。
 *
 * 当前状态：PASS 0 / FAIL 10。目标：PASS 10 / FAIL 0。
 */
public class StreamPractice {

    /** 用 record 表示一个人，字段直接可用：p.name() / p.age() / p.score() */
    record Person(String name, int age, int score) {
    }

    // ==================================================================
    // TODO 1 · filter + map + collect
    // 取出所有成年人（age >= 18）的姓名，按原顺序收集成 List。
    // ==================================================================
    static List<String> namesOfAdults(List<Person> people) {
        return people.stream()
                .filter(s-> s.age() >= 18)
                .map(s ->  s.name)
                .collect(Collectors.toList());
    }

    // ==================================================================
    // TODO 2 · 同 TODO 1，但用 joining(", ") 拼成一个字符串
    // 注意：空结果要返回 ""，不是 null。
    // ==================================================================
    static String joinNamesOfAdults(List<Person> people) {
        return people.stream()
                .filter(s-> s.age() >= 18)
                .map(s ->  s.name)
                .collect(Collectors.joining(", "));
    }

    // ==================================================================
    // TODO 3 · groupingBy
    // 按姓名首字母分组。key 是首字母，value 是同首字母的姓名 List（保持原顺序）。
    // 例：[Alice, Bob, Amy] → {A=[Alice, Amy], B=[Bob]}
    // 提示：s.charAt(0) 得到 char；如果 key 想要 String，用 s.substring(0, 1)。
    // ==================================================================
    static Map<String, List<String>> groupNamesByFirstLetter(List<String> names) {
        return names.stream().collect(Collectors.groupingBy(s->s.substring(0, 1)));
    }

    // ==================================================================
    // TODO 4 · sorted + limit + map
    // 按 score 从高到低取前 3 名的姓名。
    // 提示：sorted(Comparator.comparingInt(Person::score).reversed())
    //   或者 sorted((a, b) -> b.score() - a.score())
    // 如果人数不足 3 人，有几个给几个。
    // ==================================================================
    static List<String> top3Names(List<Person> people) {
        return people.stream()
                .sorted((a, b) -> b.score() - a.score())
                .map(Person::name)
                .limit(3)
                .collect(Collectors.toList());
    }

    // ==================================================================
    // TODO 5 · mapToInt + average
    // 算所有人 score 的平均值。
    // average() 返回 OptionalDouble，用 orElse(0.0) 兜住空集合。
    // ==================================================================
    static double averageScore(List<Person> people) {
        return people.stream()
                .mapToInt(Person::score)   // 把对象转成 int 流
                .average()                 // 返回 OptionalDouble
                .orElse(0.0);
    }

    // ==================================================================
    // TODO 6 · anyMatch
    // 只要有人 score < 60 就返回 true。
    // 想一想：anyMatch 和 filter(...).count() > 0 有什么区别？
    //   （提示：短路。写进 notes/09 的第 8 问）
    // ==================================================================
    static boolean hasAnyFail(List<Person> people) {
        return people.stream()
                .anyMatch(s -> s.score < 60);
    }

    // ==================================================================
    // ============================ 自测区 ============================
    // 不要修改下面任何一行。
    // ==================================================================
    static int pass = 0;
    static int fail = 0;

    static void check(String name, java.util.function.BooleanSupplier body) {
        boolean ok;
        try {
            ok = body.getAsBoolean();
        } catch (Throwable t) {
            fail++;
            System.out.println("  FAIL  " + name + "   → " + t.getClass().getSimpleName() + ": " + t.getMessage());
            return;
        }
        if (ok) {
            pass++;
            System.out.println("  PASS  " + name);
        } else {
            fail++;
            System.out.println("  FAIL  " + name);
        }
    }

    static List<Person> sample() {
        return List.of(
                new Person("Alice", 22, 88),
                new Person("Bob", 17, 55),
                new Person("Amy", 25, 92),
                new Person("Carl", 19, 74),
                new Person("Diana", 30, 96)
        );
    }

    public static void main(String[] args) {
        System.out.println("=== StreamPractice 综合练习 自测 ===");

        check("1. namesOfAdults == [Alice, Amy, Carl, Diana]（排除 17 岁的 Bob）", () ->
                namesOfAdults(sample()).equals(List.of("Alice", "Amy", "Carl", "Diana")));

        check("2. joinNamesOfAdults == \"Alice, Amy, Carl, Diana\"", () ->
                joinNamesOfAdults(sample()).equals("Alice, Amy, Carl, Diana"));

        check("3. joinNamesOfAdults(全未成年) == \"\"", () ->
                joinNamesOfAdults(List.of(new Person("Kid", 10, 50))).equals(""));

        check("4. groupNamesByFirstLetter([Alice,Bob,Amy]) == {A=[Alice,Amy], B=[Bob]}", () -> {
            Map<String, List<String>> r = groupNamesByFirstLetter(List.of("Alice", "Bob", "Amy"));
            return r.size() == 2
                    && r.get("A").equals(List.of("Alice", "Amy"))
                    && r.get("B").equals(List.of("Bob"));
        });

        check("5. top3Names == [Diana, Amy, Alice]（96 > 92 > 88）", () ->
                top3Names(sample()).equals(List.of("Diana", "Amy", "Alice")));

        check("6. top3Names(只有 2 人) 返回 2 个，不报错", () ->
                top3Names(List.of(new Person("X", 20, 70), new Person("Y", 20, 80))).size() == 2);

        check("7. averageScore == (88+55+92+74+96)/5.0 = 81.0", () ->
                Math.abs(averageScore(sample()) - 81.0) < 1e-9);

        check("8. averageScore(空) == 0.0（不抛异常）", () ->
                Math.abs(averageScore(List.of())) < 1e-9);

        check("9. hasAnyFail == true（Bob 55 分）", () ->
                hasAnyFail(sample()));

        check("10. hasAnyFail(全及格) == false", () ->
                !hasAnyFail(List.of(new Person("A", 20, 60), new Person("B", 20, 99))));

        System.out.println();
        System.out.println("结果：PASS " + pass + " / FAIL " + fail);
    }
}
