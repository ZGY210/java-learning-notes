package practice.stream;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 模块 E · Day 2：Stream 中间操作（2026-12-05）
 *
 * ============================ 昨天的账 ============================
 * 昨天 StreamBasicsDemo 你一把过了 10/10，说明「获取 + filter/map + groupingBy」你已经会了。
 * 今天的六个 TODO 全是**边界和陷阱**，不是新语法。
 *
 * 一个提醒：Stream 的坑几乎全在「惰性」和「副作用」这两件事上。
 * 今天的 TODO 5 会让你亲手撞一次「我以为它执行了，其实没执行」。
 */
public class StreamMiddleOpsDemo {

    record Person(String name, int age) {
    }

    // ==================================================================
    // TODO 1（flatMap —— 唯一能把「嵌套」拍平的方法）
    //
    // 给 List<List<Integer>>，要求：全部拍平成 List<Integer>，**去重**，**升序**。
    //
    // 关键：map 做不到这件事。你试试 map(List::stream) 会得到 Stream<Stream<Integer>>，
    // 再用 flatMap 才能变成 Stream<Integer>。
    // 想清楚：flatMap 的入参函数，返回值必须是什么类型？（提示：必须是 Stream）
    // ==================================================================
    List<Integer> flatMapFlatten(List<List<Integer>> nested) {
        throw new UnsupportedOperationException("TODO 1");
    }

    // ==================================================================
    // TODO 2（sorted + Comparator 链 —— 面试最常手写的一句）
    //
    // 给一组名字，要求：**按长度升序**排；长度相同按**字典序**排。
    //
    // 一行：.sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
    // 注意 thenComparing 传的可以是「方法引用」也可以是一个 Comparator，两者签名不同。
    // ==================================================================
    List<String> sortByLengthThenAlpha(List<String> names) {
        throw new UnsupportedOperationException("TODO 2");
    }

    // ==================================================================
    // TODO 3（distinct 靠什么判重）
    //
    // 给 List<Person>（record，equals/hashCode 已由编译器生成），用 distinct() 去重，
    // 返回去重后的 **人数**。
    //
    // 然后想一想：如果 Person 是普通 class 且**没重写 equals/hashCode**，
    // distinct() 还能去重吗？为什么？
    // （这题和你 11/17 手打 equals/hashCode 31 条规则是同一件事）
    // ==================================================================
    int distinctCount(List<Person> people) {
        throw new UnsupportedOperationException("TODO 3");
    }

    // ==================================================================
    // TODO 4（limit / skip 的顺序问题）
    //
    // 拿 1..10 的流，要求先 skip(2) 再 limit(3)，返回 List。
    // 预期 [3, 4, 5]
    //
    // 然后**改成先 limit 再 skip**，结果是什么？
    // 把这个对比写进 notes/07 的第 4 问 —— 顺序不同结果完全不同，这是面试爱挖的点。
    // ==================================================================
    List<Integer> skipThenLimit() {
        throw new UnsupportedOperationException("TODO 4");
    }

    // ==================================================================
    // TODO 5（惰性求值 —— 今天最重要的一题）
    //
    // 用一个 int[] 计数器数组（因为 lambda 里不能改局部变量，用 cnt[0]++）：
    //   int[] cnt = {0};
    //   Stream<String> s = list.stream().peek(x -> cnt[0]++);
    //   int before = cnt[0];          // 还没调终结操作
    //   long n = s.count();           // 现在才真正执行
    //   int after = cnt[0];
    //
    // 返回字符串： "before=" + before + ",after=" + after + ",count=" + n
    //
    // 预期（list 有 3 个元素）： "before=0,after=3,count=3"
    //
    // 这就是「惰性」的铁证：不调终结操作，中间操作一个都不执行。
    // 想清楚：为什么 Stream 要这么设计？（提示：短路 + 只遍历一次 + 减少中间集合）
    // ==================================================================
    String lazyProof(List<String> list) {
        throw new UnsupportedOperationException("TODO 5");
    }

    // ==================================================================
    // TODO 6（短路 + 无限流）
    //
    // 用 Stream.iterate 造一个**无限**流：从 1 开始，每次 *2 → 1, 2, 4, 8, ...
    // 取前 5 个，返回 List。
    // 预期 [1, 2, 4, 8, 16]
    //
    // 关键：如果没有 limit，这个程序会**永远跑下去**。
    // 这就是「终结操作 + 短路中间操作」配合的意义。
    // 想一想：Stream.iterate 在 Java 9 之后多了一个三参版本（带 Predicate），
    // 那个版本和 limit 有什么区别？
    // ==================================================================
    List<Integer> infiniteStream() {
        throw new UnsupportedOperationException("TODO 6");
    }

    // ==================================================================
    // ============================ 自测区 ============================
    // 当前预期：PASS 0 / FAIL 10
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
        System.out.println("=== StreamMiddleOpsDemo 自测 ===");

        check("1. flatMap 拍平 + 去重 + 升序", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            List<List<Integer>> nested = List.of(List.of(3, 1), List.of(2, 1), List.of(4, 3));
            return d.flatMapFlatten(nested).equals(List.of(1, 2, 3, 4));
        });

        check("2. flatMap：空嵌套返回空 List", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.flatMapFlatten(List.of()).isEmpty();
        });

        check("3. sorted：按长度升序，同长度按字典序", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            List<String> ns = List.of("bb", "a", "ccc", "aa", "b");
            return d.sortByLengthThenAlpha(ns).equals(List.of("a", "b", "aa", "bb", "ccc"));
        });

        check("4. distinct：record 自动 equals，能去重", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            List<Person> ps = List.of(
                    new Person("tom", 20),
                    new Person("tom", 20),
                    new Person("amy", 22));
            return d.distinctCount(ps) == 2;
        });

        check("5. distinct：只改年龄就是不同的人", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            List<Person> ps = List.of(
                    new Person("tom", 20),
                    new Person("tom", 21));
            return d.distinctCount(ps) == 2;
        });

        check("6. skip(2).limit(3) == [3, 4, 5]", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.skipThenLimit().equals(List.of(3, 4, 5));
        });

        check("7. 惰性证明：before=0（没调终结操作，peek 一次都没跑）", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            String r = d.lazyProof(List.of("a", "b", "c"));
            return r.startsWith("before=0");
        });

        check("8. 惰性证明：after=3, count=3（调了 count 才全跑）", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.lazyProof(List.of("a", "b", "c")).equals("before=0,after=3,count=3");
        });

        check("9. 无限流 + limit 能正常结束并返回 [1, 2, 4, 8, 16]", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.infiniteStream().equals(List.of(1, 2, 4, 8, 16));
        });

        check("10. 无限流不会死循环（能走到这一行）", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            long start = System.currentTimeMillis();
            d.infiniteStream();
            return System.currentTimeMillis() - start < 1000;
        });

        System.out.println();
        System.out.println("结果：PASS " + pass + " / FAIL " + fail);

        if (fail == 0) {
            System.out.println();
            System.out.println("全绿。现在把 TODO 4 的对比做掉，写进 notes/07 第 4 问：");
            System.out.println("  skip(2).limit(3)  → ?");
            System.out.println("  limit(3).skip(2)  → ?");
            System.out.println("两个答案不一样，想清楚为什么。面试问「stream 中间操作有顺序影响吗」，这就是答案。");
        }
    }
}
