package practice.stream;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 模块 E · Day 2：Stream 中间方法（2026-12-05）
 *
 * ======================== 本文件只考课程讲过的东西 ========================
 * 对应黑马：Stream流-03-中间方法（26:05）
 *
 * 课内六把刀，一个不多一个不少：
 *   1. filter  过滤
 *   2. map     映射
 *   3. distinct 去重
 *   4. limit   取前 n 个
 *   5. skip    跳过前 n 个
 *   6. concat  合并两个流
 *
 * 没有 flatMap、没有 sorted、没有无限流、没有惰性证明 ——
 * 那些课里没讲，今天不做。（昨天给你超纲了，这次不犯第二次）
 *
 * 当前预期：PASS 0 / FAIL 10
 * 目标：PASS 10 / FAIL 0
 */
public class StreamMiddleOpsDemo {

    // ==================================================================
    // TODO 1（filter + map：最常用的两把刀）
    // 给一组名字，要求：留下长度 >= 3 的，转成大写，收集成 List。
    // 例：["ab","cat","dog","xy","bird"] → ["CAT","DOG","BIRD"]
    //
    // 写法：list.stream().filter(...).map(...).collect(Collectors.toList())
    // ==================================================================
    List<String> filterAndMapBasic(List<String> list) {
        return list.stream()
                .filter(s -> s.length() >= 3)
                .map(String::toUpperCase)
                .collect(Collectors.toList());
    }

    // ==================================================================
    // TODO 2（distinct：去重）
    // 给一组数字，去重，收集成 List。
    // 例：[3,1,3,2,1] → [3,1,2]
    //
    // 关键：去重后**顺序还是原顺序**，因为 distinct 内部用 LinkedHashSet。
    // 注意：List.of(...).stream().distinct() 能不能直接得到 length 对的结果？
    // ==================================================================
    List<Integer> distinctKeepOrder(List<Integer> list) {
        return list.stream()
                .distinct()
                .collect(Collectors.toList());
    }

    // ==================================================================
    // TODO 3（limit：取前 n 个）
    // 给一组数字，只取前 3 个，收集成 List。
    // 例：[5,6,7,8,9] → [5,6,7]
    // ==================================================================
    List<Integer> limitThree(List<Integer> list) {
        return  list.stream()
                .limit(3)
                .collect(Collectors.toList());
    }

    // ==================================================================
    // TODO 4（skip：跳过前 n 个）
    // 给一组数字，跳过前 2 个，剩下的收集成 List。
    // 例：[5,6,7,8,9] → [7,8,9]
    // 注意：如果 list 只有 2 个元素，结果是空 List，不是报错。
    // ==================================================================
    List<Integer> skipTwo(List<Integer> list) {
        return  list.stream()
                .skip(2)
                .collect(Collectors.toList());
    }

    // ==================================================================
    // TODO 5（concat：合并两个流）
    // 把两个 List 合成一个 List。
    // 例：[1,2] + [3,4] → [1,2,3,4]
    //
    // 写法：Stream.concat(a.stream(), b.stream()).collect(Collectors.toList())
    // 想一想：merge 两个 list 除了 Stream.concat 还有什么写法？（addAll）
    // ==================================================================
    List<Integer> concatTwo(List<Integer> a, List<Integer> b) {
        return Stream.concat(a.stream(), b.stream())
                .collect(Collectors.toList());
    }

    // ==================================================================
    // TODO 6（串联：filter → map → distinct → limit 四步串起来）
    // 输入 ["ab","cd","ab","e","fg"]，要求：
    //   ① 过滤长度 >= 2 的
    //   ② 转大写
    //   ③ 去重
    //   ④ 只取前 2 个
    // 预期：["AB", "CD"]
    //
    // 这题考「链式调用的顺序」—— 顺序换了结果就变。
    // ==================================================================
    List<String> chainedPipeline(List<String> list) {
        return list.stream()
                .filter(s -> s.length() >= 2)
                .map(String::toUpperCase)
                .distinct()
                .limit(2)
                .collect(Collectors.toList());
    }

    // ==================================================================
    // ============================ 自测区 ============================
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
        System.out.println("=== StreamMiddleOpsDemo 自测（课内范围）===");

        check("1. filter+map：只留长度>=3，转大写", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.filterAndMapBasic(List.of("ab", "cat", "dog", "xy", "bird"))
                    .equals(List.of("CAT", "DOG", "BIRD"));
        });

        check("2. filter+map：全部不满足时返回空 List", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.filterAndMapBasic(List.of("a", "b")).isEmpty();
        });

        check("3. distinct：去重且保持原顺序", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.distinctKeepOrder(List.of(3, 1, 3, 2, 1)).equals(List.of(3, 1, 2));
        });

        check("4. distinct：全不重复时原样返回", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.distinctKeepOrder(List.of(9, 8, 7)).equals(List.of(9, 8, 7));
        });

        check("5. limit：取前 3 个", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.limitThree(List.of(5, 6, 7, 8, 9)).equals(List.of(5, 6, 7));
        });

        check("6. limit：元素不足 3 个时不报错", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.limitThree(List.of(1, 2)).equals(List.of(1, 2));
        });

        check("7. skip：跳过前 2 个", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.skipTwo(List.of(5, 6, 7, 8, 9)).equals(List.of(7, 8, 9));
        });

        check("8. skip：只剩 2 个元素时返回空 List", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.skipTwo(List.of(1, 2)).isEmpty();
        });

        check("9. concat：合并两个 List", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.concatTwo(List.of(1, 2), List.of(3, 4)).equals(List.of(1, 2, 3, 4));
        });

        check("10. 串联：filter→map→distinct→limit 得 [AB, CD]", () -> {
            StreamMiddleOpsDemo d = new StreamMiddleOpsDemo();
            return d.chainedPipeline(List.of("ab", "cd", "ab", "e", "fg"))
                    .equals(List.of("AB", "CD"));
        });

        System.out.println();
        System.out.println("结果：PASS " + pass + " / FAIL " + fail);

        if (fail == 0) {
            System.out.println();
            System.out.println("全绿。最后一件事：把 TODO 6 的四个操作换个顺序试试，");
            System.out.println("比如 limit(2) 提到 filter 前面，结果还一样吗？写进 notes/07 第 8 问。");
        }
    }
}
