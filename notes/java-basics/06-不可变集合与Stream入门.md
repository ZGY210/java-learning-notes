# 不可变集合 + Stream 入门（模块 E · Day 1）

> **这份是问答卷：只有问题，没有答案。**
> 每答完一问，问自己一句「如果面试官追问，我还能答下去吗」。
> 答不下去就在那题后面画 `⭐`，第二天先补 `⭐`。

---

## 一、不可变集合（8 问）

1. `List.of("a","b")` 建出来的 list，调 `add` 会抛什么异常？**异常类型全名**写下来。

    java.lang.UnsupportedOperationException
    它继承自 RuntimeException，意思是“这个操作不被支持”。不可变集合本身能创建，但增删改都抛它。

3. `Collections.unmodifiableList(list)` 和 `List.copyOf(list)` 有什么区别？
   提示：一个是「套壳」，一个是「拷贝」。**套壳的那个，如果原 list 被改了，视图会看到变化吗？**

    Collections.unmodifiableList(list) 是「套壳」：返回一个 视图 ，包装着原 list。原 list 被改，视图 会跟着变 （看到变化）。
    List.copyOf(list) 是「拷贝」：复制一份 独立的新集合 ，和原 list 完全脱钩，原 list 再改，拷贝 不受影响 。

5. 那 `List.of()` 到底是「套壳」还是「拷贝」？你怎么验证？（写出验证思路，不是结论）

    是「拷贝」（更准确说是 新建 ，不是包装）。
    验证思路 （写思路，别急着跑）：先造一个可变 list src，用它内容建 List.of(...)？ 注意 List.of 是变长参数，不能直接接 list，要用 src.toArray(...) 或逐个传入；然后 改 src ，再看 List.of 出来的集合有没有变。
    如果变了 → 是套壳（共享数据）
    如果没变 → 是拷贝（独立）
    结论：List.of 得到的是独立不可变集合，改原数据 看不出变化 ，所以是拷贝性质。

7. `List.of` 能不能放 `null`？试一下，把异常写下来。

    不能。  放 null 抛 java.lang.NullPointerException。
    这是不可变集合的硬规定：元素不允许为 null（List.of、Set.of、Map.of 都一样）。

9. 为什么 JDK 要提供不可变集合？说三个理由。
   提示：线程安全 / 可安全共享 / 防止调用方改你的内部数据。

    线程安全 ：不可变，多线程随便读，不用加锁。
    可安全共享 ：可以作为常量、缓存到处传，谁拿到都改不了，不怕被意外篡改。
    防止调用方改你内部数据 ：类里返回不可变集合，就能保护自己的内部状态不被人从外部破坏。

11. 如果你有一个类，构造器里接收一个 `List`，并把它存成字段。
    你怎么防止调用方之后改这个 list、从而改掉你对象内部的状态？写出那行代码。

    this.list = List.copyOf(list);   // 或 new ArrayList<>(list)别写 this.list = list;
    不能写 this.list = list;，否则调用方还持有同一引用，能改你内部状态。
    ★ 注意区别：List.copyOf 拷完是 不可变 的（更安全）；new ArrayList<>(list) 拷完是 可变 的（你内部还能改，只是外部改不到）。。

13. `Map.of("a",1,"b",2)` 最多能放几个键值对？（这个限制很奇怪，查一下，写下来）

    Map.of(...) 这个重载 最多 10 个键值对 （即 10 组 key-value，20 个参数）。
    超过 10 组要用 Map.ofEntries(Map.entry(...), ...)，它是变长的，不受这个限制。
    ★ 这个“10 个”限制是 JDK 为了性能/签名做的特殊设计，确实奇怪，面试偶尔问。

15. **思考题**：`final List<String> list = new ArrayList<>();` 这行代码，「不可变」了吗？
    `final` 修饰的是什么？和「集合不可变」是同一件事吗？

    final 修饰的是 变量引用 ：list 这个变量不能再指向别的对象（不能 list = new ArrayList<>()）。
    但 集合内容照样能改 ：list.add("x") 完全合法。
    final ≠ 集合不可变。final 锁的是“引用不变”，不是“内容不变”。真正不可变要用 List.of/List.copyOf/Collections.unmodifiableList。

---

## 二、Stream 是什么（5 问）

9. 用一句话说清 Stream 和集合的区别。
   提示：集合是「数据」，Stream 是「对数据的操作流水线」。

    集合是 存储数据的容器 ；Stream 是 对数据进行操作的一条流水线 ，本身不存数据，用完即弃。

11. Stream 的三段式是哪三段？各举一个方法名。

    创建流 ：Arrays.stream(arr) / list.stream() / Stream.of(...)
    中间操作 （可多个，返回新流）：filter / map / sorted / distinct
    终端操作 （只能一个，触发执行并出结果）：collect / forEach / count / toList

13. Stream 能不能被重复使用？写一段代码试一下：把同一个 stream 用两次，看抛什么异常。

    不能。  一个流只能被终端操作消耗一次
    Stream<String> s = Stream.of("a", "b");
    s.forEach(System.out::println);   // 第一次，正常
    s.forEach(System.out::println);   // 第二次，抛异常
    第二次使用抛：java.lang.IllegalStateException: stream has already been operated upon or closed

15. Stream 是「惰性」的，这句话什么意思？写个实验证明：
    一个 `filter` 里加 `System.out.println`，不调终结操作，会不会打印？

    不会打印。
    因为中间操作（filter/map）是 惰性 的：只是“记下要做的事”， 不真正执行 。只有遇到终端操作（forEach/collect...）时，整条流水线才真正跑起来。没终端操作，filter 里的 println 一次都不执行。

17. 为什么 `stream.filter(...)` 之后**必须**有一个终结操作才有结果？

    因为 Stream 是 惰性求值 的：中间操作只负责“搭流水线（描述要做什么）”，不产生数据、不执行。必须由 终端操作 来“点火”启动这条流水线，才会真正遍历数据、执行 filter/map 并把结果输出/收集。没有终端操作，流水线就躺在那，什么也不做。

---

## 三、中间操作（6 问）

14. `filter` 和 `map` 分别做什么？用一句话区分。



16. `map` 和 `flatMap` 的区别？举一个只能用 `flatMap` 的例子
    （提示：`List<List<Integer>>` 想变成 `List<Integer>`）。



18. `sorted()` 和 `sorted(Comparator)` 的区别？后者怎么实现「按字符串长度排序」？



20. `distinct()` 靠什么判断重复？（提示：和你 11/17 学的 `equals`/`hashCode` 有关）



22. `limit(3)` 和 `skip(3)` 分别干什么？`limit` 在无限流里有什么用？



24. `peek` 是中间操作还是终结操作？它和 `forEach` 的区别？



---

## 四、终结操作（7 问）

20. 写出 5 个终结操作的方法名。

21. `collect(Collectors.toList())` 和 `toList()`（Java 16+）有什么区别？
    提示：一个返回可变 list，一个返回不可变 list。**哪个能再 add？**

22. `Collectors.groupingBy` 干的事，用 for 循环怎么写？（写出伪代码）
    对照你在 11/17 写的词频统计。

23. `Collectors.partitioningBy` 和 `groupingBy` 的区别？（提示：key 只有两种）

24. `average()` 返回的是 `OptionalDouble` 而不是 `double`，为什么？
    **空流调 `average()` 会发生什么？**

25. `reduce` 三个参数版本里的第三个参数是干什么的？（并行流才会用到）
    串行流里能不能省？

26. `forEach` 和 `forEachOrdered` 在**串行流**里有区别吗？并行流里呢？

---

## 五、必答的对照题（3 问，这题决定你会不会用 Stream）

27. 你 11/17 用 for 循环 + `HashMap.computeIfAbsent` 写过词频统计。
    现在用 Stream 写一遍（`collect(groupingBy(identity(), counting()))`）。
    **把两版并排放，然后回答：哪一版更好读？为什么？**

    Stream 版更好读 。因为 groupingBy(identity(), counting()) 一眼读出意图： 按元素本身分组、每组计数 ，把“做什么”讲清楚了，读的人不用在 for 循环里逐行追踪 merge/computeIfAbsent 在干嘛。
    性能上 for 版更省 （无装箱、无流水线开销）。所以是“可读性 Stream 胜，性能 for 胜”，不是无脑选 Stream。

手写版（11/17 你写的）

    Map<String, Integer> count = new HashMap<>();
    for (String word : words) {
        count.merge(word, 1, Integer::sum);
    }
    // 或者
    for (String word : words) {
        count.computeIfAbsent(word, k -> 0);
        count.put(word, count.get(word) + 1);
    }

Stream 版

    Map<String, Long> count = words.stream()
            .collect(Collectors.groupingBy(
                    word -> word,        // 即 Function.identity()
                    Collectors.counting() // 每组计数
            ));

33. 面试官问「你为什么用 Stream」，你怎么答？
    注意：**「代码更短」不是好答案**。想想「意图表达」和「可读性」哪个才是真正的理由。

    我用 Stream 主要是 让代码直接表达“要做什么”，而不是“怎么做” 。
    比如“筛选、转换、分组、统计”这类操作，Stream 用 filter、map、groupingBy 这类方法名，把 业务意图 直接写在代码上，读的人一眼能懂流程，维护时也不容易改错循环边界。
    而且声明式写法 移除了手写循环里的样板代码 （临时变量、累加、边界判断），减少了出错空间。
    当然我会权衡：性能敏感的地方、需要 break/continue 的地方，我还是用普通循环。
    核心两句： ① 表达意图更清楚（声明式 vs 命令式）；② 消除循环样板代码、降低出错率。  再加一句“会权衡场景”，显得成熟。

35. **反问题**：什么情况下**不该**用 Stream？
    提示：性能敏感的热点循环 / 需要 break 或 continue / 需要在循环里改外部变量。

    性能敏感的热点循环 ：Stream 有装箱、lambda 调用、流水线建立的开销，超大集合或高频调用里，裸 for 更快、内存更省。
    需要 break / continue / return 提前跳出 ：Stream 没有 break/continue，强行用 anyMatch/findFirst 之类勉强表达，反而更绕、更难读。
    需要在循环里修改外部变量（副作用） ：Stream 鼓励无副作用，在 lambda 里改外部可变变量很别扭（还有effectively final 限制），用普通 for 更自然。
    逻辑本身是“命令式流程” （比如复杂的多步状态机、带很多条件分支的循环），硬套 Stream 会变成没人看得懂的一长串链式调用，可读性反而下降。
    调试困难 ：Stream 链里打断点、看中间值不如 for 循环直观。
    一句话总结： Stream 擅长“对集合做声明式转换/过滤/统计”；一旦变成“需要精细控制流程或追性能”，就该退回普通循环。

---

## 今天的三个「必须能脱口而出」

| #   | 问题                                      | 我的答案                                                                                                                                                                                     |
| --- | --------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| A   | Stream 和集合的区别                           | 集合是 **存数据的容器** ；Stream 是对数据做操作的 **流水线** ，本身不存数据、用完即弃。                                                                                                                                    |
| B   | 中间操作和终结操作的区分标准                          | 看 **返回类型** ：中间操作返回的还是 **Stream** （能继续链），且 **惰性** 不执行，如 `filter`/`map`/`sorted`；终端操作返回 **非 Stream 结果** （List/void/数值/Optional），并 **触发整条流水线真正执行** ，如 `collect`/`forEach`/`count`/`toList`。 |
| C   | `Collectors.groupingBy` 相当于 for 循环的什么写法 | 相当于 **for 循环 + `computeIfAbsent`** ：遍历元素 → 按规则算 key → key 不存在先建空容器 → 把元素塞进对应分组。即“按 key 归类、同组塞一个容器”的循环自动化。                                                                                |

---

## 自评

| 档次  | 标准                              | 我   |
| --- | ------------------------------- | --- |
| 优秀  | 29 问里能答 ≥ 26 问，且 27/28/29 三题都能答 | [ ] |
| 合格  | ≥ 22 问                          | [ ] |
| 需补  | < 22 问                          | [ ] |

**打了 `⭐` 的题号（明天先补这些）：**



---

## 明天（模块 E Day 2）预告

Day 2 会讲：**中间方法的完整清单 + 综合练习**。
你今天把 27 题（两版词频统计）写好，明天会轻松很多 —— 因为明天的练习全是「把已有代码改成 Stream」。
