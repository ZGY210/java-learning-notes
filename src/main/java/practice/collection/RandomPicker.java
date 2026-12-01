package practice.collection;

import java.util.*;

/**
 * 集合综合练习 · 随机点名器（2026-11-29 · 黑马 219 集配套）
 *
 * ============================ 为什么做这个 ============================
 * 219 集讲的就是「用集合做一个随机点名器」。这题之所以值得写，
 * 是因为它只用到你这两周学的五个东西：
 *
 *   ArrayList      —— 存名单
 *   Iterator       —— 点名点到不重复（边点边删）
 *   TreeMap        —— 加权点名（累积权重区间）
 *   Collections    —— shuffle 洗牌
 *   Random         —— 取随机数
 *
 * 而且它是**唯一一类「结果不确定但可以验证」**的代码 ——
 * 你不能靠"看着像对"来验收，必须靠断言。这就是今天练的东西。
 */
public class RandomPicker {

    private static final Random RANDOM = new Random();

    // ==================================================================
    // TODO 1（最简单，2 行）
    // 从名单里随机抽一个人。
    //   参数 names 一定非空（断言里保证了），不用判空。
    //   提示：Random 有 nextInt(int bound)。
    // ==================================================================
    public static String pickOne(List<String> names) {
        int index = RANDOM.nextInt(names.size());
        return names.get(index);
    }

    // ==================================================================
    // TODO 2（考你「不重复」怎么保证）
    // 从名单里随机抽 n 个**不重复**的人。
    //   如果 n > names.size()，抛 IllegalArgumentException（信息自己写）。
    //   如果 n == 0，返回空 list。
    //
    // 两种做法都能过，你自己挑一种，然后把另一种写进 notes 里对比：
    //   做法 A：复制一份名单 → shuffle → 取前 n 个
    //   做法 B：边抽边从副本里 remove（注意用的下标是副本的下标）
    //
    // 想一想：做法 A 的复杂度是多少？做法 B 呢？
    // ==================================================================
    public static List<String> pickDistinct(List<String> names, int n) {
        if (n > names.size()) {
            throw new IllegalArgumentException("n 不能大于名单人数");
        }
        if (n <= 0) {
            return new ArrayList<>();
        }
        List<String> copy = new ArrayList<>(names);
        Collections.shuffle(copy);
        return new ArrayList<>(copy.subList(0, n));
    }

    // ==================================================================
    // TODO 3（今天最有价值的一题 —— 用 TreeMap 做加权随机）
    // 按权重抽一个人：权重越大越容易被抽中。
    //   weights 例如 {"A": 1, "B": 99} → 抽中 B 的概率应该是 99%。
    //
    // 思路（照这个走，别自己发明）：
    //   ① 总和 total = 所有权重相加
    //   ② 用 TreeMap<Integer, String> 做「累积区间」：
    //        遍历 weights，维护一个 running 和，
    //        把 running 作为 key、name 作为 value 放进去
    //        {"A":1,"B":99} → TreeMap{ 1:"A", 100:"B" }
    //   ③ 取 r = RANDOM.nextInt(total) + 1   ← 注意 +1，因为 nextInt 从 0 开始
    //   ④ 用 treeMap.ceilingKey(r) 找到第一个 >= r 的 key，取它的 value
    //
    // 为什么用 TreeMap 而不是 HashMap？—— 因为要 ceilingKey。
    // 这题答出来，你昨天导图里「需要按 key 排序 / 范围查询 → TreeMap」就落地了。
    // ==================================================================
    public static String weightedPick(Map<String, Integer> weights) {
        TreeMap<Integer,String> sortedMap = new TreeMap<>();
        int total=0;
        for (Map.Entry<String, Integer> entry : weights.entrySet()) {
            total+=entry.getValue();
            sortedMap.put(total, entry.getKey());
        }
        int r=  RANDOM.nextInt(total)+1;
        return sortedMap.get(sortedMap.ceilingKey(r));
    }

    // ==================================================================
    // TODO 4（考 Iterator.remove）
    // 点名，直到名单被点完为止，返回点名的顺序（一个打乱的全排列）。
    //   **必须真的把元素删掉**（用 Iterator.remove），
    //   不能只是 shuffle 一下返回 —— 断言会检查你传进来的那个 list 最后是不是空了。
    //
    // 这是你 10/27 学「Iterator 的 remove 和集合的 remove 不能混用」的实战。
    // 警告：在 for-each 里调 list.remove() 会抛 ConcurrentModificationException。
    // ==================================================================
    public static List<String> pickAllNoRepeat(List<String> names) {
        Collections.shuffle(names);
        Iterator<String> iterator = names.iterator();
        List<String> result = new ArrayList<>();
        while (iterator.hasNext()) {
            String next = iterator.next();
            result.add(next);
            iterator.remove();
        }
        return result;
    }

    // ==================================================================
    // TODO 5（斗地主发牌 —— 综合题，最难，最后写）
    // 生成一副 54 张牌（4 种花色 × 13 种点数 + 大鬼 + 小鬼），洗牌，
    // 然后发 4 组：三手各 17 张，剩下 3 张当底牌。
    //   返回 List，长度固定是 4，前三个各 17 张，第 4 个 3 张。
    //
    // 提示：
    //   花色 {"♠","♥","♣","♦"}，点数 {"3","4","5","6","7","8","9","10","J","Q","K","A","2"}
    //   一张牌 = 花色 + 点数，例如 "♠A"
    //   大小王单独加，叫 "大王" "小王"
    //   洗牌用 Collections.shuffle(deck, RANDOM)
    //   发牌用 subList 或循环取
    // ==================================================================
    public static List<List<String>> shuffleAndDeal() {
        String[] suits = {"♠", "♥", "♣", "♦"};
        String[] ranks = {"3","4","5","6","7","8","9","10","J","Q","K","A","2"};
        List<String> deck = new ArrayList<>();
        deck.add("大王");
        deck.add("小王");
        for(String suit : suits) {
            for(String rank : ranks) {
                deck.add(suit + rank);
            }
        }
        Collections.shuffle(deck, RANDOM);
        List<List<String>> result = new ArrayList<>();
        int i = 0;
        while (i < deck.size()) {
            int end = Math.min(i + 17, deck.size());
            result.add(new ArrayList<>(deck.subList(i, end)));
            i = end;
        }
        return result;
    }

    // ==================================================================
    // ============================ 自测区 ============================
    // 10 条。**不要修改**。当前预期：PASS 0 / FAIL 10。目标：PASS 10 / FAIL 0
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
        System.out.println("=== RandomPicker 自测 ===");

        check("1. pickOne 单元素名单必中它", () -> "只有我".equals(pickOne(List.of("只有我"))));

        check("2. pickOne 跑 1000 次，结果都在名单内", () -> {
            List<String> names = List.of("A", "B", "C");
            for (int i = 0; i < 1000; i++) {
                if (!names.contains(pickOne(names))) {
                    return false;
                }
            }
            return true;
        });

        check("3. pickDistinct(5) 长度 5、元素不重复、都在原名单里", () -> {
            List<String> names = List.of("A", "B", "C", "D", "E", "F", "G", "H");
            List<String> got = pickDistinct(names, 5);
            return got.size() == 5
                   && new LinkedHashSet<>(got).size() == 5
                   && names.containsAll(got);
        });

        check("4. pickDistinct(全部) 结果是原名单的一个全排列", () -> {
            List<String> names = List.of("A", "B", "C", "D");
            List<String> got = pickDistinct(names, 4);
            return got.size() == 4 && new LinkedHashSet<>(got).equals(new LinkedHashSet<>(names));
        });

        check("5. pickDistinct 要 10 个但只有 3 个 → 抛 IllegalArgumentException", () -> {
            try {
                pickDistinct(List.of("A", "B", "C"), 10);
                return false;
            } catch (IllegalArgumentException e) {
                return true;
            }
        });

        check("6. weightedPick 单元素 map 必中它", () -> {
            Map<String, Integer> w = new HashMap<>();
            w.put("独苗", 5);
            return "独苗".equals(weightedPick(w));
        });

        check("7. weightedPick {A:1, B:99} 抽 1 万次，B 占比 > 95%", () -> {
            Map<String, Integer> w = new HashMap<>();
            w.put("A", 1);
            w.put("B", 99);
            int bCount = 0;
            for (int i = 0; i < 10000; i++) {
                if ("B".equals(weightedPick(w))) {
                    bCount++;
                }
            }
            System.out.println("      → B 出现 " + bCount + " / 10000（期望约 9900）");
            return bCount > 9500;
        });

        check("8. pickAllNoRepeat 返回全排列，且**原 list 被清空**", () -> {
            List<String> names = new ArrayList<>(List.of("A", "B", "C", "D", "E"));
            List<String> order = pickAllNoRepeat(names);
            return order.size() == 5
                   && new LinkedHashSet<>(order).size() == 5
                   && new LinkedHashSet<>(order).equals(new LinkedHashSet<>(List.of("A", "B", "C", "D", "E")))
                   && names.isEmpty();
        });

        check("9. shuffleAndDeal 总共 54 张且无重复", () -> {
            List<List<String>> deal = shuffleAndDeal();
            List<String> all = new ArrayList<>();
            deal.forEach(all::addAll);
            return all.size() == 54 && new LinkedHashSet<>(all).size() == 54;
        });

        check("10. shuffleAndDeal 三手各 17 张 + 底牌 3 张", () -> {
            List<List<String>> deal = shuffleAndDeal();
            return deal.size() == 4
                   && deal.get(0).size() == 17
                   && deal.get(1).size() == 17
                   && deal.get(2).size() == 17
                   && deal.get(3).size() == 3;
        });

        System.out.println();
        System.out.println("结果：PASS " + pass + " / FAIL " + fail);

        if (fail == 0) {
            System.out.println();
            System.out.println("全绿。今天你练到的是「结果不确定的代码怎么验收」：");
            System.out.println("  不能靠肉眼，只能靠断言（长度 / 唯一性 / 概率 / 副作用）。");
            System.out.println("  这也是 UI、并发、随机算法这类代码唯一可靠的测试方式。");
        }
    }
}
