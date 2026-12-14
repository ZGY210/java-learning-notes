# 12 · File 入门

> 对应黑马：File-01 概述和构造 / File-02 判断和获取 / File-03 创建和删除
> 规矩：**只写你自己的答案**。写不出就写「不会，因为……」，不要留空。

---

## 第一组：File 是什么（File-01）

**1. `File` 对象代表的是「一个文件」还是「一个路径」？**
（提示：`new File("根本不存在的文件.txt")` 会不会抛异常？为什么？）

答：

    代表 一个路径 （抽象路径名），不一定对应真实存在的文件/目录。new File("根本不存在的文件.txt")  不会抛异常 ，因为构造 File 只是在内存里拼路径字符串，不访问磁盘、不检查存在性；只有真正去做 I/O（比如 createNewFile()、listFiles()）才会因文件不存在而出问题。

**2. 写出 File 的三种构造方法，并各说一句「什么场景用它」。**
（String path / String parent, String child / File parent, String child）

答：

    new File(String path)：直接给完整路径，比如 new File("D:/demo/a.txt")。
    new File(String parent, String child)：父路径是字符串时，拼出子文件，比如 new File("D:/demo", "a.txt")。
    new File(File parent, String child)：父目录已经是 File 对象时用，比如遍历拿到目录对象后再拼子文件，new File(dir, "a.txt")。

---

## 第二组：判断与获取（File-02）

**3. `exists()`、`isFile()`、`isDirectory()` 三者，什么时候 `isFile()` 和 `isDirectory()` 同时为 false？**

答：

    当 路径对应的东西不存在 时（exists() 为 false），两者都返回 false。这正是上一题那个 FAIL 的原因——只 new File 没建文件，所以 isFile() 也是 false。

**4. `length()` 对一个**目录**返回什么？能不能用它算「文件夹大小」？**

答：

    对目录一般返回  0 （取决于具体平台，某些系统返回目录项本身占的空间，不是内容总和）。 不能 用它算文件夹大小，要算得递归遍历里面所有文件累加 length()。

**5. `list()` 和 `listFiles()` 的区别是什么？分别返回什么类型？**

答：

    ist() 返回 String[]，只给 名字 。
    listFiles() 返回 File[]，给的是  File 对象 ，能继续调各种方法。想对每个文件做操作、拼路径、判断类型，就用 listFiles()。

**6. `listFiles()` 在什么情况下会返回 `null`？（至少说两种情况）不判空会怎样？**

答：

    常见两种情况：①  目录不存在 ；②  没有访问权限 ；另外 ③ 路径本身不是一个目录（是个文件）也会返回 null。
    不判空就在循环里用 for (File f : files) 会直接  NullPointerException ——这正是你 javaFilesIn 里必须 if (files == null) return list; 的原因。

**7. `getAbsolutePath()`、`getPath()`、`getCanonicalPath()` 三者区别。**
（提示：哪个会处理 `..` 和符号链接？）

答：

    etPath()：返回构造 File 时传进去的 原始路径字符串 ，可能相对可能绝对。
    getAbsolutePath()：转成 绝对路径 ，但只是简单拼接当前工作目录， 不处理 ..、不解析符号链接 。
    getCanonicalPath()：返回 规范化的绝对路径 ，会 处理 ..、.、解析符号链接 ，所以结果唯一、最“干净”。（会抛 IOException）

---

## 第三组：创建与删除（File-03）

**8. `mkdir()` 和 `mkdirs()` 的区别？举一个 `mkdir()` 会失败的例子。**

答：

    mkdir()：只能建 一级 目录，父目录必须已存在。
    mkdirs()： 连同不存在的父目录一起创建 （多级）。
    失败例子：父目录不存在时 new File("D:/noExist/a/b").mkdir() 返回  false （因为 noExist/a 都没有），但 mkdirs() 能成功建出整条链。

**9. `createNewFile()` 返回 `false` 是「失败」还是「已经有了」？**

答：

    是 「已经有了」 ——文件已存在，所以没新建，返回 false。不是失败。真正的失败（如无权限、路径非法）会 抛 IOException ，不是返回 false。

**10. `delete()` 能不能删掉一个**非空**目录？如果不能，现实里怎么删？**
（提示：想想今天自查代码里的 `cleanup` 方法为什么那样写。）

答：

    不能 删非空目录，返回 false。现实里要 先递归删掉目录里所有文件和子目录 ，最后再删这个空目录——这就是你自测代码里 cleanup 方法为什么那样写：先遍历 listFiles() 逐个删，再删外层目录。

---

## 第四组：连回今天的代码

**11（必答）. `deleteQuietly` 里，如果传进来的是非空目录，`delete()` 返回什么？我在代码里是把它当成「异常」还是「正常返回值」处理的？为什么这样更好？**

答：

    delete() 返回  false （删不掉非空目录，不抛异常）。代码里把它当成 正常返回值 处理——不抛异常、不上报，静默忽略失败结果（所以叫 deleteQuietly）。
    这样更好是因为：清理临时文件属于 尽力而为 的操作，删失败不影响主流程，没必要因为清理失败让整个程序报错中断。把“删不掉”当布尔结果吞掉，比抛异常更符合清理场景的语义。

---

## 写完自检

- [ ] 11 题全部有字（不会也要写不会在哪）
- [ ] 第 1 题答出「File 只是路径的抽象，不会去磁盘检查」
- [ ] 第 6 题说清了「目录不存在 / 不是目录 / 没权限」
- [ ] 第 10 题说出了「必须先递归删子项」
