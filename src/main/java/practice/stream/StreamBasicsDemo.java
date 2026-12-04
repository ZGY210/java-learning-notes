package practice.stream;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 模块 E · 不可变集合 + Stream 入门（2026-12-01 起）
 *
 * ============================ 今天只做三件事 ============================
 * 1. 搞清「不可变集合」到底是什么不可变
 * 2. 搞清 Stream 的「三段式」：获取 → 中间操作 → 终结操作
 * 3. 用 Stream 重写你以前用 for 循环写的两个东西
 *
 * ============================ 一个提醒 ============================
 * 你在双列导图里写「统计词频 → HashMap」，很好。
 * 今天你要学的是：**同样的事，Stream 一行就能写完**。
 * 但记住：一行写完不代表更好读。面试官问「为什么用 Stream」，答案是「表达意图更直接」，
 * 不是「代码更短」。
 */
public class StreamBasicsDemo {

    /** 测试用的小数据类。用 record，因为你已经在 11/04 亲手证明过 record 的 equals 有用。 */
    record Person(String name, int age) {
    }

    // ==================================================================
    // TODO 1（不可变集合 —— 先搞清楚「谁不可变」）
    //
    // 分别用下面三种方式建一个 List，然后对每一个调 add("x")，
    // 把每个抛出的异常类型名（getClass().getSimpleName()）拼成一个 List 返回。
    // 顺序：① List.of(...)  ② Collections.unmodifiableList(new ArrayList<>())  ③ new ArrayList<>()
    //
    // 预期：前两个都是 UnsupportedOperationException，第三个不抛（所以第三个返回 "" 或 "ok"）
    // 想一下：② 那个「包装」有没有真的拷贝一份数据？如果没有，那你改原 ArrayList 会怎样？
    // ==================================================================
    List<String> immutableAddThrows() {
        List<String> result = new ArrayList<>();
        try {
            List<String> list1 = List.of();
            list1.add("a");
            result.add("OK");
        }catch (Exception e) {
            result.add(e.getClass().getSimpleName());
        }
        try {
            List<String> list2 = Collections.unmodifiableList(new ArrayList<>());
            list2.add("a");
            result.add("OK");
        }catch (Exception e) {
            result.add(e.getClass().getSimpleName());
        }
        try {
            List<String> list3 = new ArrayList<>();
            list3.add("a");
            result.add("OK");
        }catch (Exception e) {
            result.add(e.getClass().getSimpleName());
        }
        return result;
    }

    // ==================================================================
    // TODO 2（List.of 和 List.copyOf 的区别）
    //
    // 给你一个可变 list，用 List.copyOf(list) 得到 copy。
    // 然后 list.add("新来的")，再返回 copy.size()。
    //
    // 关键：copy 里应该看不到「新来的」—— 说明 copyOf **真的拷贝了**。
    // 而 TODO 1 的 unmodifiableList 只是套了层壳，不拷贝。
    // 这两者的区别就是「不可变」和「不可修改视图」的区别。
    // ==================================================================
    int copyOfIsRealCopy(List<String> source) {
        List<String> copy = List.copyOf(source);
        source.add("新来的");
        return copy.size();
    }

    // ==================================================================
    // TODO 3（Stream 的三种「获取」）
    //
    // 用三种方式拿到 Stream，各取「第一个元素」，拼成 List 返回（顺序固定）：
    //   ① 从数组：Arrays.stream(new int[]{1, 2, 3})      → 第一个是 1
    //   ② 从集合：List.of("a", "b").stream()             → 第一个是 a
    //   ③ 直接造：Stream.of("x", "y")                    → 第一个是 x
    // 返回的 List 应该是 ["1", "a", "x"]（都转成 String）
    // 提示：取第一个元素用 findFirst()，它返回 Optional —— 用 .orElse("") 兜底
    // ==================================================================
    List<String> threeWaysToGetStream() {
        List<String> result = new ArrayList<>();
        String first1 = Arrays.stream(new int[]{1, 2, 3})
                .boxed()                       // IntStream -> Stream<Integer>
                .findFirst()                   // Optional<Integer>
                .map(String::valueOf)          // Optional<String>
                .orElse("");
        result.add(first1);
        String first2 = List.of("a", "b").stream().findFirst().orElse("");
        result.add(first2);
        String first3 = Stream.of("x", "y")
                .findFirst()
                .orElse("");
        result.add(first3);

        return result;
    }

    // ==================================================================
    // TODO 4（中间操作：filter + map，这是 Stream 最常用的两把刀）
    //
    // 给一个名字数组，要求：**保留长度 > 3 的**，**全部转大写**，**按字母排序**，返回 List。
    // 注意排序是中间操作 sorted()，不是终结操作。
    //
    // 一行写完：Arrays.stream(names).filter(...).map(...).sorted().toList()
    // ==================================================================
    List<String> filterMapNames(String[] names) {
        return Arrays.stream(names)
                .filter(name -> name.length() > 3)   // 保留长度 > 3 的
                .map(String::toUpperCase)            // 全部转大写
                .sorted()                            // 按字母顺序排
                .toList();
    }

    // ==================================================================
    // TODO 5（终结操作：collect(groupingBy)，把「统计」这件事一行写完）
    //
    // 按名字首字母分组，返回 Map<String, List<String>>。
    // 要求 Map 保持插入顺序（用 Collectors.groupingBy(..., LinkedHashMap::new, ...)）
    //
    // 对照：你以前用 for 循环 + HashMap.computeIfAbsent 写过这个吧？
    // 那就是 TODO 5 的「手写版」。
    // ==================================================================
    Map<String, List<String>> groupByFirstLetter(List<String> names) {
        return names.stream()
                .collect(Collectors.groupingBy(
                        s -> String.valueOf(s.charAt(0)),       // ① 分组依据：首字母
                        LinkedHashMap::new,                 // ② 用什么 Map 装
                        Collectors.toList()                 // ③ 每组里面怎么收
                ));
    }

    // ==================================================================
    // TODO 6（聚合三兄弟：average / max / sum）
    //
    // 给一个 List<Person>，返回字符串格式： "avg=25.5,max=30,count=4"
    // 要求：年龄平均值保留 1 位小数（用 String.format 或 Math.round 自己处理都可以）
    //
    // 提示：mapToInt(Person::age) 之后才有 average()/max()/sum()
    //      average() 返回 OptionalDouble —— 为什么要用 Optional？（这题写进 notes）
    // ==================================================================
    String aggregate(List<Person> people) {
        double avg = people.stream().mapToInt(Person::age)
                .average().orElse(0.0);

        int max = people.stream().mapToInt(Person::age)
                .max().orElse(0);

        long count = people.stream().mapToInt(Person::age)
                .count();

        return String.format("avg=%.1f,max=%d,count=%d", avg, max, count);
    }

    // ==================================================================
    // ============================ 自测区 ============================
    // 不要修改。当前预期：PASS 0 / FAIL 10
    // 目标：PASS 10 / FAIL 0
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

    public static void main(String[] args) {
        System.out.println("=== StreamBasicsDemo 自测 ===");

        check("1. List.of 调 add 抛 UnsupportedOperationException", () -> {
            StreamBasicsDemo d = new StreamBasicsDemo();
            List<String> r = d.immutableAddThrows();
            return r.get(0).equals("UnsupportedOperationException");
        });

        check("2. unmodifiableList 调 add 也抛 UnsupportedOperationException", () -> {
            StreamBasicsDemo d = new StreamBasicsDemo();
            List<String> r = d.immutableAddThrows();
            return r.get(1).equals("UnsupportedOperationException");
        });

        check("3. 普通 ArrayList 调 add 不抛异常", () -> {
            StreamBasicsDemo d = new StreamBasicsDemo();
            List<String> r = d.immutableAddThrows();
            return !r.get(2).equals("UnsupportedOperationException");
        });

        check("4. List.copyOf 是真拷贝：源加了元素，copy 看不到", () -> {
            StreamBasicsDemo d = new StreamBasicsDemo();
            List<String> src = new ArrayList<>(List.of("a", "b"));
            int before = src.size();
            int copySize = d.copyOfIsRealCopy(src);
            // copyOfIsRealCopy 内部会往 src 里 add，所以 src 变大而 copySize 仍是 before
            return copySize == before && src.size() == before + 1;
        });

        check("5. 三种 Stream 获取方式都正确", () -> {
            StreamBasicsDemo d = new StreamBasicsDemo();
            return d.threeWaysToGetStream().equals(List.of("1", "a", "x"));
        });

        check("6. filter+map：长度>3、转大写、排序", () -> {
            StreamBasicsDemo d = new StreamBasicsDemo();
            String[] names = {"tom", "jack", "amy", "bob", "lucy"};
            return d.filterMapNames(names).equals(List.of("JACK", "LUCY"));
        });

        check("7. filter+map：全部不满足时返回空 List（不是 null）", () -> {
            StreamBasicsDemo d = new StreamBasicsDemo();
            String[] names = {"a", "bc"};
            List<String> r = d.filterMapNames(names);
            return r != null && r.isEmpty();
        });

        check("8. groupingBy 首字母分组且保持插入顺序", () -> {
            StreamBasicsDemo d = new StreamBasicsDemo();
            Map<String, List<String>> r = d.groupByFirstLetter(List.of("apple", "avocado", "banana", "cherry"));
            return r.get("a").size() == 2
                    && r.get("b").equals(List.of("banana"))
                    && r.keySet().iterator().next().equals("a");
        });

        check("9. groupingBy：空输入返回空 Map", () -> {
            StreamBasicsDemo d = new StreamBasicsDemo();
            return d.groupByFirstLetter(List.of()).isEmpty();
        });

        check("10. aggregate：avg 保留 1 位小数 + max + count", () -> {
            StreamBasicsDemo d = new StreamBasicsDemo();
            List<Person> ps = List.of(
                    new Person("a", 20),
                    new Person("b", 30),
                    new Person("c", 25),
                    new Person("d", 27));
            return d.aggregate(ps).equals("avg=25.5,max=30,count=4");
        });

        System.out.println();
        System.out.println("结果：PASS " + pass + " / FAIL " + fail);

        if (fail == 0) {
            System.out.println();
            System.out.println("全绿。现在做一件最有价值的事：");
            System.out.println("把 TODO 5 的 Stream 版，和你 11/17 写过的 for 循环版词频统计并排放进 notes/06。");
            System.out.println("面试问「Stream 和 for 循环你选哪个」，你要能答出两者的取舍，而不是只会用 Stream。");
        }
    }
}
