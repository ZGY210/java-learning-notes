package practice.exception;

/**
 * 异常入门靶场（2026-12-09 · 模块 G Day 1）
 *
 * 课内范围：黑马 异常-01 到 异常-07。
 * 只考这些集里讲过的：异常体系、编译时 vs 运行时、JVM 默认处理、
 * try...catch、灵魂四问、finally。
 *
 * 当前状态：PASS 0 / FAIL 10。目标：PASS 10 / FAIL 0。
 */
public class ExceptionBasicsDemo {

    // ==================================================================
    // TODO 1 · try...catch 基本形态
    // 把字符串转成 int；转不了（比如 "abc"）就捕获 NumberFormatException 返回 -1。
    // "123" → 123；"abc" → -1
    // ==================================================================
    static int parseIntSafe(String s) {
        throw new UnsupportedOperationException("TODO 1");
    }

    // ==================================================================
    // TODO 2 · 捕获运行时异常
    // 对参数调 length()。如果参数是 null 会抛 NullPointerException，捕获它返回 "空引用"。
    // "ab" → "ab"；null → "空引用"
    // ==================================================================
    static String nullPointerSafe(String s) {
        throw new UnsupportedOperationException("TODO 2");
    }

    // ==================================================================
    // TODO 3 · finally 一定执行
    // 用 StringBuilder 按顺序记下执行轨迹，最后返回它。
    // 期望：try 抛异常 → catch 执行 → finally 执行 → 返回 "catch,finally"
    // 注意：return 写在 try 里，finally 也会先跑。这题就是让你亲眼看到这一点。
    // ==================================================================
    static String finallyRuns() {
        throw new UnsupportedOperationException("TODO 3");
    }

    // ==================================================================
    // TODO 4 · 一个 try 多种异常
    // a / b 都是字符串：先转 int 再相除，返回「异常类的简单类名」。
    //   ("10","2") → "无异常"
    //   ("1","0")  → "ArithmeticException"      （整除零）
    //   ("x","1")  → "NumberFormatException"    （转不了）
    // 用多个 catch 或 | 多捕获都行。
    // ==================================================================
    static String whichException(String a, String b) {
        throw new UnsupportedOperationException("TODO 4");
    }

    // ==================================================================
    // TODO 5 · 自己抛，自己接
    // 主动 throw new IllegalStateException("非法状态")，然后 catch 住，返回它的 message。
    // 期望返回 "非法状态"
    // ==================================================================
    static String throwAndCatch() {
        throw new UnsupportedOperationException("TODO 5");
    }

    // ==================================================================
    // TODO 6 · 包装后重抛（异常链）
    // try 里做 1/0；catch 到 ArithmeticException 后，
    // 抛一个 new RuntimeException("包装", e)（把原异常作为 cause）。
    // 方法最外层再 catch RuntimeException，返回 e.getCause().getClass().getSimpleName()。
    // 期望返回 "ArithmeticException"
    // ==================================================================
    static String wrapAndRethrow() {
        throw new UnsupportedOperationException("TODO 6");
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
        System.out.println("=== ExceptionBasicsDemo 自测 ===");

        check("1. parseIntSafe(\"123\") == 123", () -> parseIntSafe("123") == 123);

        check("2. parseIntSafe(\"abc\") == -1（不崩，而是被捕获）", () -> parseIntSafe("abc") == -1);

        check("3. nullPointerSafe(null) == \"空引用\"", () -> "空引用".equals(nullPointerSafe(null)));

        check("4. nullPointerSafe(\"ab\") == \"ab\"", () -> "ab".equals(nullPointerSafe("ab")));

        check("5. finallyRuns() == \"catch,finally\"（finally 在 return 前跑完）", () ->
                "catch,finally".equals(finallyRuns()));

        check("6. whichException(\"10\",\"2\") == \"无异常\"", () -> "无异常".equals(whichException("10", "2")));

        check("7. whichException(\"1\",\"0\") == \"ArithmeticException\"", () ->
                "ArithmeticException".equals(whichException("1", "0")));

        check("8. whichException(\"x\",\"1\") == \"NumberFormatException\"", () ->
                "NumberFormatException".equals(whichException("x", "1")));

        check("9. throwAndCatch() == \"非法状态\"", () -> "非法状态".equals(throwAndCatch()));

        check("10. wrapAndRethrow() == \"ArithmeticException\"（cause 还在）", () ->
                "ArithmeticException".equals(wrapAndRethrow()));

        System.out.println();
        System.out.println("结果：PASS " + pass + " / FAIL " + fail);
    }
}
