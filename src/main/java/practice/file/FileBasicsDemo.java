package practice.file;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 模块 H · Day 1 · File 入门
 * 对应黑马：File-01 概述和构造 / File-02 判断和获取 / File-03 创建和删除
 *
 * 今天只做「一层」的操作，递归遍历留到 12/21（那天写递归拷贝，一套模板两个目标）。
 */
public class FileBasicsDemo {

    // ==================== TODO 1 ====================
    /**
     * describe —— 把 File 的关键信息拼成一行。
     * 格式："名字|是否文件|是否目录|字节数|绝对路径"
     * 例：a.txt|true|false|0|/tmp/xxx/a.txt
     * 用到的 API：getName() / isFile() / isDirectory() / length() / getAbsolutePath()
     */
    public static String describe(File f) {
        return f.getName() + "|"
                + f.isFile() + "|"
                + f.isDirectory() + "|"
                + f.length() + "|"
                + f.getAbsolutePath();
    }

    // ==================== TODO 2 ====================
    /**
     * javaFilesIn —— 列出目录下所有 .java 文件的**名字**（只这一层，不进子目录）。
     * 返回 List&lt;String&gt;，顺序按名字升序；没有则返回空 List（不要返回 null）。
     * 提示：dir.listFiles() 可能返回 null（目录不存在或没权限），要先判。
     * 过滤：名字以 ".java" 结尾。
     */
    public static List<String> javaFilesIn(File dir) {
        List<String> list = new ArrayList<>();
        File[] files = dir.listFiles();
        if (files == null) {          // 目录不存在或无权限，先判空，返回空 List
            return list;
        }
        for (File file : files) {
            if (file.getName().endsWith(".java")) {
                list.add(file.getName());   // 只加名字，不加路径
            }
        }
        Collections.sort(list);       // 按名字升序
        return list;
    }

    // ==================== TODO 3 ====================
    /**
     * makeDirs —— 建多级目录（即使父目录不存在也能建）。
     * 返回 true 表示"这次真的建出来了"，false 表示路径已存在。
     * 提示：mkdirs() 与 mkdir() 的区别是今天要能脱口而出的一问。
     */
    public static boolean makeDirs(File dir) {
        return dir.mkdirs();
    }

    // ==================== TODO 4 ====================
    /**
     * touchAndDelete —— 先建文件，再删文件，返回 "创建成功→删除成功"。
     * 建：createNewFile()，返回 true 表示真建了，false 表示已经存在。
     * 删：delete()，删成功返回 true。
     * 注意：方法签名已带 throws IOException，不用改。
     */
    public static String touchAndDelete(File f) throws IOException {
        boolean created = f.createNewFile();
        String res1 = created ? "创建成功" : "文件已存在";
        boolean deleted = f.delete();
        String res2 = deleted ? "删除成功" : "文件不存在";
        return res1 + "→" + res2;
    }

    // ==================== TODO 5 ====================
    /**
     * deleteQuietly —— 安全删除，不抛异常。
     * 删除成功返回 true；目录**非空**时 delete() 返回 false，此时也要返回 false（不要递归删）。
     * 提示：delete() 对非空目录直接失败，这是 File 类最容易被面试问的一句。
     */
    public static boolean deleteQuietly(File f) {
        return f.delete();
    }

    // ==================== TODO 6 ====================
    /**
     * parentName —— 返回父目录的名字。
     * 例：/tmp/a/b.txt → "a"
     * 若没有父目录（比如相对路径 "b.txt"），返回 "无"。
     * 提示：getParent() 返回 String，getParentFile() 返回 File，两者都要会用。
     */
    public static String parentName(File f) {
        File parent = f.getParentFile();
        if (parent == null) {
            return "无";
        }
        return parent.getName();
    }

    // ==================== 自查（不要改） ====================
    private static int pass = 0;
    private static int fail = 0;

    private static void assertTrue(String name, boolean cond, String detail) {
        if (cond) {
            pass++;
        } else {
            fail++;
            System.out.println("[FAIL] " + name + (detail.isEmpty() ? "" : " → " + detail));
        }
    }

    private static void check(String name, Runnable body) {
        try {
            body.run();
        } catch (UnsupportedOperationException e) {
            fail++;
            System.out.println("[FAIL] " + name + " → 还没实现（" + e.getMessage() + "）");
        } catch (Throwable t) {
            fail++;
            System.out.println("[FAIL] " + name + " → 抛了意外异常：" + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    public static void main(String[] args) throws IOException {
        String base = System.getProperty("java.io.tmpdir") + "/file-demo-" + System.nanoTime();
        File root = new File(base);
        root.mkdirs();
        new File(base, "a.txt").createNewFile();

        // 1~2：describe
        check("1 describe 名字前缀", () -> {
            File f = new File(base, "a.txt");
            String d = describe(f);
            assertTrue("1 describe 以 a.txt| 开头", d != null && d.startsWith("a.txt|"), "实际：" + d);
        });

        check("2 describe 判断位", () -> {
            File f = new File(base, "a.txt");
            String d = describe(f);
            assertTrue("2 describe 含 |true|false|", d != null && d.contains("|true|false|"), "实际：" + d);
        });

        // 3~4：javaFilesIn
        check("3 javaFilesIn 数量", () -> {
            File dir = new File(base, "src");
            dir.mkdirs();
            try {
                new File(dir, "A.java").createNewFile();
                new File(dir, "B.java").createNewFile();
                new File(dir, "c.txt").createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            List<String> list = javaFilesIn(dir);
            assertTrue("3 应只列出 2 个 .java", list != null && list.size() == 2, "实际：" + list);
        });

        check("4 javaFilesIn 排序", () -> {
            List<String> list = javaFilesIn(new File(base, "src"));
            assertTrue("4 首元素应是 A.java", list != null && !list.isEmpty() && "A.java".equals(list.get(0)), "实际：" + list);
        });

        // 5~6：makeDirs
        check("5 makeDirs 新建", () -> {
            File deep = new File(base, "x/y/z");
            assertTrue("5 新建多级目录应返回 true", makeDirs(deep), "返回 false");
            assertTrue("5b 目录应真实存在", deep.isDirectory(), "不存在");
        });

        check("6 makeDirs 已存在", () -> {
            File deep = new File(base, "x/y/z");
            assertTrue("6 已存在应返回 false", !makeDirs(deep), "却返回 true");
        });

        // 7~8：touchAndDelete
        check("7 touchAndDelete", () -> {
            File f = new File(base, "tmp.txt");
            String r;
            try {
                r = touchAndDelete(f);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            assertTrue("7 返回值", "创建成功→删除成功".equals(r), "实际：" + r);
        });

        check("8 删除后不存在", () -> {
            assertTrue("8 tmp.txt 应已被删掉", !new File(base, "tmp.txt").exists(), "文件还在");
        });

        // 9~10：deleteQuietly
        check("9 deleteQuietly 非空目录", () -> {
            assertTrue("9 非空目录应返回 false", !deleteQuietly(new File(base, "src")), "却返回 true");
            assertTrue("9b 目录还应存在", new File(base, "src").isDirectory(), "被误删了");
        });

        check("10 deleteQuietly 空目录", () -> {
            File empty = new File(base, "x/y/z");
            assertTrue("10 空目录应返回 true", deleteQuietly(empty), "返回 false");
            assertTrue("10b 空目录应被删掉", !empty.exists(), "还在");
        });

        // 11：parentName
        check("11 parentName", () -> {
            File f = new File(base, "src/A.java");
            assertTrue("11 父目录名应为 src", "src".equals(parentName(f)), "实际：" + parentName(f));
            assertTrue("11b 无父目录应返回 无", "无".equals(parentName(new File("A.java"))), "实际：" + parentName(new File("A.java")));
        });

        // 清理（不参与打分）
        cleanup(root);

        System.out.println();
        System.out.println("==================================");
        System.out.println("结果：PASS " + pass + " / FAIL " + fail);
        System.out.println("==================================");
    }

    /** 递归清理测试目录，与今天的作业无关。 */
    private static void cleanup(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) {
                cleanup(c);
            }
        }
        f.delete();
    }
}
