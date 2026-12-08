# 09 · Stream 综合练习与总结（2026-12-08）

> 课内范围：黑马 Stream流-06 综合练习。
> 这一篇是模块 E 的最后一篇笔记，所以多两问「总结」。
> 规矩：每题自己写；写不出就写「不会」，别空着。

---

## 一、流水线的思维方式（3 问）

**1.** 写一条 Stream 流水线之前，你会先想清楚哪三件事？

提示：数据从哪来 → 中间怎么形变 → 最后收成什么。

答：

    数据从哪来 ：源，比如 people.stream()
    中间怎么形变 ：中间操作，filter / map / sorted / limit 等
    最后收成什么 ：终止操作，如 collect(toList())、count()、average()

**2.** 下面这四个「终点」，分别对应哪个 collect 或终结方法？

答：

| 我要的结果          | 用什么                                              |
| -------------- | ------------------------------------------------ |
| 一个 List，保留顺序   | `collect(Collectors.toList())`                   |
| 一个 Set，去重      | `collect(Collectors.toSet())`                    |
| 用逗号连接的字符串      | `collect(Collectors.joining(","))`               |
| 一个数字（平均/求和/个数） | `average()` / `sum()` / `count()`（配合 `mapToInt`） |

**3.** `sorted()` 不加参数时，要求元素具备什么条件？不加参数排的是升序还是降序？

答：

    不加参数时， 元素必须实现 Comparable 接口 （如 Integer、String）；按 自然顺序升序 排列，不是降序。

---

## 二、几个容易踩的坑（3 问）

**4.** `sorted(...).reversed()` 里，`reversed()` 是作用在谁身上的？如果写成 `sorted(...).limit(3).reversed()` 会怎样？

答：

    reversed() 作用在 比较器（Comparator）身上 ，是给排序规则加反转，不是给流加反转。
    写成 sorted(...).limit(3).reversed() 会编译不过——因为 limit 之后是 Stream，而 Stream  没有 reversed() 方法 ，reversed() 是 Comparator 的。

**5.** `averageScore` 那题里，为什么 `average()` 返回的是 `OptionalDouble` 而不是 `double`？空集合时直接取会怎样？

答：

    因为流 可能是空的 ，空流求平均没有意义，所以 average() 返回 OptionalDouble，逼你先判断"到底有没有值"。
    空集合直接取（如 getAsDouble()）会抛  NoSuchElementException ；所以要用 orElse(0.0) 兜底。

**6.** `anyMatch` 找到第一个满足条件的元素就停止遍历了，这个特性叫什么？它有什么好处？

答：

    这个特性叫 短路 。
    好处：一旦找到第一个满足条件的元素就 立刻停止遍历 ，不用把剩下的都跑一遍， 效率更高 ，大集合或无限流时尤其明显。

---

## 三、和前面章节的连接（2 问）

**7.** `distinct()` 和 `collect(toSet())` 都能去重，它们有什么不同？分别适合什么场景？

提示：想想「结果是什么类型」「顺序保不保」「什么时候去重」。

答：

|      | `distinct()`      | `collect(toSet())`                                           |
| ---- | ----------------- | ------------------------------------------------------------ |
| 结果类型 | 还是 `Stream`，是中间操作 | 直接得到 `Set`，是终止操作                                             |
| 顺序   | **保留** 原有顺序       | `HashSet` **不保证顺序** （除非用 `toCollection(LinkedHashSet::new)`） |
| 去重时机 | 在流里中途去重，后面还能继续操作  | 只在最后收集时去重                                                    |

**8.** `anyMatch(x -> x < 60)` 和 `filter(x -> x < 60).count() > 0` 结果一样，但哪个更快？

答：

    anyMatch 更快 。它找到第一个满足的就 短路 返回，不再往下遍历；filter(...).count() > 0 要把所有元素都过一遍、数完总数才知道是不是 > 0，做的是无用功。

---

## 四、模块 E 总结（必写）

**9.** 用一句话概括：`Stream` 到底解决了什么问题？为什么有了 for 循环还要它？

答：

    Stream 解决的是" 对集合的一连串数据处理 "问题：把"遍历 + 判断 + 转换 + 累积"用 声明式链式 写出来，代码短、可读、不易错。
    有了 for 循环还要它，是因为 for 是" 命令式 "——每一步怎么做都得手写、还要手动建结果容器；而 Stream 是" 声明式 "——只说要什么结果，遍历和中间容器的细节由它处理，还能 可读地组合、并行化 。

**10.** 到今天为止，你能不看笔记写出下面这条链吗？请默写一遍：

> 从 `List<Person>` 里筛出成年人，按分数降序，取前 3 个名字，用「、」连接。

答：

    List<String> result = people.stream()
            .filter(p -> p.getAge() >= 18)          // 筛出成年人
            .sorted(Comparator.comparingInt(Person::getScore).reversed())  // 按分数降序
            .limit(3)                               // 取前 3
            .map(Person::getName)                   // 取名字
            .collect(Collectors.joining("、"));     // 用「、」连接

---

## 五、自查

- [x] 这 10 题里我真的会的有几题：9
- [x] 我写「不会」的题号：5
- [x] `StreamPractice` 跑出了 PASS 10 / FAIL 0
- [x] LC438 补完了（昨天欠的账）
