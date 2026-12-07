package practice.stream;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Stream 终结方法 + collect（2026-12-07 · 模块 E Day 3）
 *
 * 课内范围：黑马 Stream流-04 终结方法、Stream流-05 collect。
 * 只用这两个视频里出现过的 API：count / collect(toList/toSet) / joining / groupingBy / partitioningBy。
 *
 * ======================== 中间方法 vs 终结方法 ========================
 *  中间方法：返回的还是 Stream  → 可以继续链式调用
 *  终结方法：返回的不是 Stream  → 链子断了，流也就用完了
 *
 * 所以：一个流只能终结一次。终结完再用会抛 IllegalStateException。
 *
 * 当前状态：PASS 0 / FAIL 10（所有 TODO 都抛 UnsupportedOperationException，正常）
 * 目标：PASS 10 / FAIL 0
 */
public class StreamTerminalOpsDemo {

    // ==================================================================
    // TODO 1 · count()
    // 统计 list 里长度 >= 3 的字符串有几个。
    // 提示：filter(...).count()  —— count 返回 long，不是 int。
    // ==================================================================
    static long countLongNames(List<String> list) {
       return list.stream()
               .filter(s-> s != null && s.length()>=3)
               .count();
    }

    // ==================================================================
    // TODO 2 · collect(Collectors.toList())
    // 把每个字符串转大写，收集成一个新的 List。
    // 注意：List 里元素的**顺序**必须和原 list 一致。
    // ==================================================================
    static List<String> upperCaseList(List<String> list) {
        return  list.stream()
                .map(String::toUpperCase)
                .collect(Collectors.toList());
    }

    // ==================================================================
    // TODO 3 · collect(Collectors.toSet())
    // 去重，收集成一个 Set。
    // 想一想：为什么这个结果的顺序「不确定」？（写进 notes/08 第 3 问）
    // ==================================================================
    static Set<String> distinctSet(List<String> list) {
        return list.stream().distinct().collect(Collectors.toSet());
    }

    // ==================================================================
    // TODO 4 · Collectors.joining(分隔符, 前缀, 后缀)
    // 把 list 拼成一个字符串，格式：[a, b, c]
    // 空 list 要能得到 "[]"。
    // ==================================================================
    static String joinNames(List<String> list) {
        return list.stream().collect(Collectors.joining(", ","[","]"));
    }

    // ==================================================================
    // TODO 5 · Collectors.groupingBy(分类函数)
    // 按字符串长度分组。key = 长度，value = 该长度的所有字符串（保持原顺序）。
    // 例：[ab, cd, e] → {2=[ab, cd], 1=[e]}
    // ==================================================================
    static Map<Integer, List<String>> groupByLength(List<String> list) {
        return list.stream().collect(Collectors.groupingBy(String::length));
    }

    // ==================================================================
    // TODO 6 · Collectors.partitioningBy(判断函数)
    // 按奇偶分成两组。key 只能是 true / false。
    // 例：[1,2,3,4] → {false=[1, 3], true=[2, 4]}
    //
    // 注意：partitioningBy 即使某一组为空，key 也一定存在（两组都在）。
    // groupingBy 则不会出现空的 key —— 这是它俩最本质的区别。
    // ==================================================================
    static Map<Boolean, List<Integer>> partitionEven(List<Integer> list) {
        return list.stream().collect(Collectors.partitioningBy(x -> (x & 1) == 0));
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

    public static void main(String[] args) {
        System.out.println("=== StreamTerminalOpsDemo 自测 ===");

        check("1. countLongNames([ab,cat,dog]) == 2", () ->
                countLongNames(List.of("ab", "cat", "dog")) == 2L);

        check("2. countLongNames(空) == 0", () ->
                countLongNames(List.of()) == 0L);

        check("3. upperCaseList([ab,cat]) == [AB,CAT]", () ->
                upperCaseList(List.of("ab", "cat")).equals(List.of("AB", "CAT")));

        check("4. upperCaseList 保持原顺序（[b,a] → [B,A]）", () -> {
            List<String> r = upperCaseList(List.of("b", "a"));
            return r.get(0).equals("B") && r.get(1).equals("A");
        });

        check("5. distinctSet([a,b,a]) 大小 == 2", () ->
                distinctSet(List.of("a", "b", "a")).size() == 2);

        check("6. distinctSet([a,a,a]) 大小 == 1", () ->
                distinctSet(List.of("a", "a", "a")).size() == 1);

        check("7. joinNames([a,b,c]) == \"[a, b, c]\"", () ->
                joinNames(List.of("a", "b", "c")).equals("[a, b, c]"));

        check("8. joinNames(空) == \"[]\"", () ->
                joinNames(List.of()).equals("[]"));

        check("9. groupByLength([ab,cd,e]) == {2=[ab,cd], 1=[e]}", () -> {
            Map<Integer, List<String>> r = groupByLength(List.of("ab", "cd", "e"));
            return r.size() == 2
                    && r.get(2).equals(List.of("ab", "cd"))
                    && r.get(1).equals(List.of("e"));
        });

        check("10. partitionEven([1,2,3,4]) == {false=[1,3], true=[2,4]}", () -> {
            Map<Boolean, List<Integer>> r = partitionEven(List.of(1, 2, 3, 4));
            return r.get(false).equals(List.of(1, 3)) && r.get(true).equals(List.of(2, 4));
        });

        System.out.println();
        System.out.println("结果：PASS " + pass + " / FAIL " + fail);
    }
}
