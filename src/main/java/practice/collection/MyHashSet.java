package practice.collection;

import java.util.HashMap;
import java.util.Objects;
import java.util.Set;

/**
 * 手写 HashSet（2026-11-28）
 *
 * ============================ 一句话原理 ============================
 * HashSet 就是一个「只用 key、不用 value」的 HashMap。
 *
 *   HashMap<E, Object> map;
 *   add(e)      →  map.put(e, PRESENT) == null
 *   remove(e)   →  map.remove(e) == PRESENT
 *   contains(e) →  map.containsKey(e)
 *
 * 所以你昨天背的那些校验、树化、扩容，HashSet 一个都没自己写，全都白嫖 HashMap。
 *
 * ============================ 今天要证明的三件事 ============================
 * 1. add 一个已存在的元素返回 false —— 因为 put 返回旧的 value，而 value 永远是 PRESENT
 * 2. HashSet 允许 null —— 因为 HashMap 允许一个 null key
 * 3. 只重写 equals 不重写 hashCode，去重会失效 —— 这就是第 9 题「谁先谁后」的实证
 *    （第 10 条断言就是干这个的，跑不绿说明你还没真懂）
 */
public class MyHashSet<E> {

    // 哑值：所有 key 都映射到它。用 Object 而不是 E，是为了不用管泛型。
    private static final Object PRESENT = new Object();

    private final HashMap<E, Object> map = new HashMap<>();

    /** 方便自测用，暴露内部的 map。 */
    HashMap<E, Object> innerMap() {
        return map;
    }

    // ==================================================================
    // TODO 1
    // 加入元素。新增成功返回 true，已存在返回 false。
    //
    // 提示：map.put() 返回「这个 key 原来对应的 value」。
    //      - 如果是新增，原来没有 → 返回 null
    //      - 如果已存在，返回 PRESENT（那个哑对象）
    // 所以一行就能写完。想清楚为什么不能直接 return true。
    // ==================================================================
    public boolean add(E e) {
        throw new UnsupportedOperationException("TODO 1");
    }

    // ==================================================================
    // TODO 2
    // 删除元素。删掉了返回 true，本来就没有返回 false。
    //
    // 同样的思路：map.remove() 返回被删掉的 value，没有就是 null。
    // ==================================================================
    public boolean remove(Object o) {
        throw new UnsupportedOperationException("TODO 2");
    }

    // ==================================================================
    // TODO 3
    // 是否包含。
    // ==================================================================
    public boolean contains(Object o) {
        throw new UnsupportedOperationException("TODO 3");
    }

    // ==================================================================
    // TODO 4
    // 元素个数。
    //
    // 想一想：为什么这里「直接返回 map.size()」是对的？
    // 如果 value 有多个不同的值，还能直接返回 map.size() 吗？
    // ==================================================================
    public int size() {
        throw new UnsupportedOperationException("TODO 4");
    }

    // ==================================================================
    // TODO 5
    // 返回一个「活视图」：map.keySet()。
    //
    // 这题是让你亲手验证「HashSet 就是一个 HashMap 的 key 集合」。
    // 写完之后，第 9 条断言会检查：keysView().size() == size()
    //
    // 进阶思考（不做也行，写进 notes）：JDK 的 HashSet 内部真的是这样吗？
    // 去翻一下 JDK 源码 HashSet 类的第一个字段 —— 你会发现一模一样。
    // ==================================================================
    public Set<E> keysView() {
        throw new UnsupportedOperationException("TODO 5");
    }

    // ==================================================================
    // ============================ 自测区 ============================
    // 一共 10 条。**不要修改**，写完 TODO 直接跑。
    // 当前预期：PASS 0 / FAIL 10
    // 目标：PASS 10 / FAIL 0
    // ==================================================================

    /** 只重写 equals，故意不重写 hashCode —— 用来做第 10 条断言。 */
    static class OnlyEquals {
        String name;

        OnlyEquals(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof OnlyEquals)) {
                return false;
            }
            return Objects.equals(name, ((OnlyEquals) o).name);
        }
        // 注意：这里【故意】没有 hashCode()
    }

    /** equals 和 hashCode 都重写 —— 正确的写法。 */
    static class Good {
        String name;

        Good(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Good)) {
                return false;
            }
            return Objects.equals(name, ((Good) o).name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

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
        System.out.println("=== MyHashSet 自测 ===");

        check("1. add(\"a\") == true，size == 1", () -> {
            MyHashSet<String> s = new MyHashSet<>();
            return s.add("a") && s.size() == 1;
        });

        check("2. 再 add(\"a\") == false，size 仍为 1", () -> {
            MyHashSet<String> s = new MyHashSet<>();
            s.add("a");
            return !s.add("a") && s.size() == 1;
        });

        check("3. contains(\"a\") == true", () -> {
            MyHashSet<String> s = new MyHashSet<>();
            s.add("a");
            return s.contains("a");
        });

        check("4. contains(\"b\") == false", () -> {
            MyHashSet<String> s = new MyHashSet<>();
            s.add("a");
            return !s.contains("b");
        });

        check("5. remove(\"a\") == true，size == 0", () -> {
            MyHashSet<String> s = new MyHashSet<>();
            s.add("a");
            return s.remove("a") && s.size() == 0;
        });

        check("6. 再 remove(\"a\") == false", () -> {
            MyHashSet<String> s = new MyHashSet<>();
            s.add("a");
            s.remove("a");
            return !s.remove("a");
        });

        check("7. 允许加入 null（因为 HashMap 允许一个 null key）", () -> {
            MyHashSet<String> s = new MyHashSet<>();
            return s.add(null) && s.contains(null) && s.size() == 1;
        });

        check("8. 加 100 个不同元素后 size == 100", () -> {
            MyHashSet<Integer> s = new MyHashSet<>();
            for (int i = 0; i < 100; i++) {
                s.add(i);
            }
            return s.size() == 100;
        });

        check("9. keysView().size() == size()（Set 就是 Map 的 key）", () -> {
            MyHashSet<String> s = new MyHashSet<>();
            s.add("a");
            s.add("b");
            return s.keysView().size() == s.size() && s.keysView().size() == 2;
        });

        check("10. 【核心】只重写 equals 不重写 hashCode → 同一个名字加两次，size 变成 2（去重失效）", () -> {
            MyHashSet<OnlyEquals> s = new MyHashSet<>();
            s.add(new OnlyEquals("张三"));
            s.add(new OnlyEquals("张三"));
            boolean broken = s.size() == 2;   // 去重失效：两个「相等」的对象都进来了

            MyHashSet<Good> ok = new MyHashSet<>();
            ok.add(new Good("张三"));
            ok.add(new Good("张三"));
            boolean fixed = ok.size() == 1;   // 正确重写：去重生效

            return broken && fixed;
        });

        System.out.println();
        System.out.println("结果：PASS " + pass + " / FAIL " + fail);

        if (fail == 0) {
            System.out.println();
            System.out.println("全绿。第 10 条就是你昨天第 9 题的实证：");
            System.out.println("  equals 只决定「桶里怎么比」，hashCode 决定「落在哪个桶」。");
            System.out.println("  只重写 equals → 两个相等对象 hash 不同 → 落在不同桶 → 永远比不到一起 → 去重失效。");
        }
    }
}
