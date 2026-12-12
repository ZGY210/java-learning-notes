package practice.exception;

/**
 * 模块 G · Day 2 · 自定义异常与异常转译
 * 对应黑马：异常-08 常见方法 / 异常-09 抛出 / 异常-11 自定义异常
 *
 * 规则：先关掉参考答案，自己把 6 个 TODO 写完，再跑 main 看结果。
 */
public class CustomExceptionDemo {

    /** 业务异常：带错误码，继承 RuntimeException（非受检，业务方不必到处 try）。 */
    public static class BizException extends RuntimeException {

        private final int code;

        public BizException(int code, String message) {
            super(message);
            this.code = code;
        }

        public BizException(int code, String message, Throwable cause) {
            super(message, cause);
            this.code = code;
        }

        public int getCode() {
            return code;
        }
    }

    /** 受检异常：继承 Exception，调用方必须 try 或继续 throws。 */
    public static class CheckedBizException extends Exception {

        public CheckedBizException(String message) {
            super(message);
        }
    }

    // ==================== TODO 1 ====================
    /**
     * 注册校验。规则：
     * name 为 null 或去掉首尾空格后为空 → 抛 BizException(4001, 年龄不能为负数)
     * age < 0 → 抛 BizException(4002, "年龄不能为负数")
     * 都通过 → 返回 "注册成功"
     */
    public static String register(String name, int age) {
        if (name == null || name.trim().isEmpty()) {
            throw new BizException(4001, "姓名不能为空");
        }
        if (age < 0) {
            throw new BizException(4002, "年龄不能为负数");
        }
        return "注册成功";
    }

    // ==================== TODO 2 ====================
    /**
     * 把字符串转成用户 id（int）。
     * 正常：parseUserId("123") == 123
     * 非法：捕获 NumberFormatException，**转译**成 BizException(5001, "用户id格式不正确：" + text)
     * 注意：转译时不要把原始异常丢掉（用带 cause 的构造器）
     */
    public static int parseUserId(String text) {
        try {
            return Integer.parseInt(text);
        }catch (NumberFormatException e) {
            throw new BizException(5001, "用户id格式不正确：" + text,e);
        }
    }

    // ==================== TODO 3 ====================
    /**
     * 演示受检异常必须声明。
     * flag 为 true → throw new CheckedBizException("受检异常必须处理")
     * flag 为 false → 返回 "ok"
     * 方法签名已带 throws CheckedBizException，不用改。
     */
    public static String checked(boolean flag) throws CheckedBizException {
        if (flag) {
            throw new CheckedBizException("受检异常必须处理");
        }
        return "ok";
    }

    // ==================== TODO 4 ====================
    /**
     * 异常链：把底层异常包进业务异常。
     * 做法：try { Integer.parseInt(text); } catch (NumberFormatException e) {
     *          throw new BizException(5002, "解析失败", e);
     *       }
     * 但这个方法要**返回**结果而不是抛出去：所以在外层再 try 一次接住 BizException，
     * 返回 e.getCause().getClass().getSimpleName()
     * 期望：chained("abc") → "NumberFormatException"
     */
    public static String chained(String text) {
        try {
            try { Integer.parseInt(text); }
            catch (NumberFormatException e) {
                throw new BizException(5002, "解析失败", e);
            }
        } catch (BizException e) {
            return e.getCause().getClass().getSimpleName();
        }
        return "ok";
    }

    // ==================== TODO 5 ====================
    /**
     * 演示 catch 顺序必须「子类在前」。
     * 方法体：String s = (String) o; Integer.parseInt(s);
     * 两个 catch：先 catch (IllegalArgumentException e)，再 catch (RuntimeException e)，
     * 都返回 e.getClass().getSimpleName()
     * 期望：catchOrder("abc") → "NumberFormatException"
     *       catchOrder(123)   → "ClassCastException"
     */
    public static String catchOrder(Object o) {
        try {
            String s = (String) o;
            Integer.parseInt(s);
            return "ok";
        }catch (IllegalArgumentException e){
            return e.getClass().getSimpleName();
        } catch (RuntimeException e){
            return e.getClass().getSimpleName();
        }
    }
    // ==================== TODO 6 ====================
    /** finally 的轨迹，供 finallyWithReturn 使用。 */
    private static final StringBuilder TRACE = new StringBuilder();

    /**
     * 演示 finally 在三种情况下都执行。
     * mode == 1 → 正常走完 → 返回 "try,finally"
     * mode == 3 → try 里抛 RuntimeException → 返回 "try,catch,finally"
     */
    public static String finallyRuns(int mode) {
        StringBuilder sb = new StringBuilder();
        try {
            sb.append("try,");
            if (mode == 3) {
                throw new RuntimeException("模拟异常");
            }
        } catch (RuntimeException e) {
            sb.append("catch,");
        } finally {
            sb.append("finally");
        }
        return sb.toString();
    }

    /**
     * 演示 finally 在 return 之前执行。
     * try 里 TRACE.append("try") 然后 return "A"，finally 里 TRACE.append(",finally")
     * 期望：返回值是 "A"，且 TRACE.toString() 是 "try,finally"
     */
    public static String finallyWithReturn() {
        try {
            TRACE.append("try,");
            return "A";
        }finally {
            TRACE.append("finally");
        }
    }

    // ==================== 自查（不要改） ====================
    private static int pass = 0;
    private static int fail = 0;

    /** 允许 body 里抛受检异常的包装接口。 */
    private interface Body {
        void run() throws Exception;
    }

    private static void check(String name, Body body) {
        try {
            body.run();
            pass++;
        } catch (UnsupportedOperationException e) {
            fail++;
            System.out.println("[FAIL] " + name + " → 还没实现（" + e.getMessage() + "）");
        } catch (Throwable t) {
            fail++;
            System.out.println("[FAIL] " + name + " → 抛了意外异常：" + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    private static void assertTrue(String name, boolean cond, String detail) {
        if (cond) {
            pass++;
        } else {
            fail++;
            System.out.println("[FAIL] " + name + (detail.isEmpty() ? "" : " → " + detail));
        }
    }

    public static void main(String[] args) {

        // 1
        check("1 register 正常", () -> assertTrue("1 register(\"张三\",20)", "注册成功".equals(register("张三", 20)), ""));

        // 2
        check("2 register 空名", () -> {
            try {
                register("   ", 20);
                assertTrue("2 register 空名", false, "应抛 BizException 却没抛");
            } catch (BizException e) {
                assertTrue("2 register 空名 错误码", e.getCode() == 4001, "错误码应为 4001，实际 " + e.getCode());
            }
        });

        // 3
        check("3 register 负年龄", () -> {
            try {
                register("张三", -1);
                assertTrue("3 register 负年龄", false, "应抛 BizException 却没抛");
            } catch (BizException e) {
                assertTrue("3 register 负年龄 错误码", e.getCode() == 4002, "错误码应为 4002，实际 " + e.getCode());
            }
        });

        // 4
        check("4 parseUserId 正常", () -> assertTrue("4 parseUserId(\"123\")", parseUserId("123") == 123, ""));

        // 5 + 6
        check("5 parseUserId 非法", () -> {
            try {
                parseUserId("abc");
                assertTrue("5 parseUserId(\"abc\")", false, "应抛 BizException 却没抛");
            } catch (BizException e) {
                assertTrue("5 parseUserId 错误码", e.getCode() == 5001, "错误码应为 5001，实际 " + e.getCode());
                assertTrue("6 parseUserId message", e.getMessage() != null && e.getMessage().contains("abc"),
                        "message 应包含原始输入 abc，实际：" + e.getMessage());
            }
        });

        // 7
        check("7 chained", () -> assertTrue("7 chained(\"abc\")", "NumberFormatException".equals(chained("abc")),
                "应返回 NumberFormatException"));

        // 8
        check("8 catchOrder 字符串", () -> assertTrue("8 catchOrder(\"abc\")", "NumberFormatException".equals(catchOrder("abc")),
                "应返回 NumberFormatException"));

        // 9
        check("9 catchOrder 类型", () -> assertTrue("9 catchOrder(123)", "ClassCastException".equals(catchOrder(123)),
                "应返回 ClassCastException"));

        // 10
        check("10 finallyRuns", () -> {
            assertTrue("10a finallyRuns(1)", "try,finally".equals(finallyRuns(1)), "实际 " + finallyRuns(1));
            assertTrue("10b finallyRuns(3)", "try,catch,finally".equals(finallyRuns(3)), "实际 " + finallyRuns(3));
        });

        // 11
        check("11 finallyWithReturn", () -> {
            String returned = finallyWithReturn();
            assertTrue("11a 返回值", "A".equals(returned), "实际 " + returned);
            assertTrue("11b finally 先跑", "try,finally".equals(TRACE.toString()), "TRACE 实际 " + TRACE);
        });

        // 12
        check("12 checked(false)", () -> assertTrue("12 checked(false)", "ok".equals(checked(false)), "应返回 ok"));

        System.out.println();
        System.out.println("==================================");
        System.out.println("结果：PASS " + pass + " / FAIL " + fail);
        System.out.println("==================================");
    }
}
