# Stream 中间操作 · 深入（模块 E · Day 2）

> **问答卷：只有问题。**
> 昨天的 06 你已经答了 29 问，那 29 问是「会用」。今天这 22 问是「用对」。
> Stream 的坑全在边界上，不在语法上。

---

## 一、flatMap（4 问）

1. `map` 和 `flatMap` 的本质区别是什么？
   提示：一个返回「值」，一个返回「Stream」。

2. 我要把 `List<List<Integer>>` 变成 `List<Integer>`，为什么用 `map(List::stream)` 不行？
   写出 `map` 版的返回类型，你就明白了。

3. `flatMap` 除了拍平嵌套集合，还能干什么？举两个别的场景。
   提示：把 `String[]` 拆成单词 / 把对象里的 List 字段展开。

4. `flatMapToInt` 和 `flatMap` 有什么区别？什么时候必须用前者？
   提示：`mapToInt` 之后才有 `sum()`/`average()`。

---

## 二、sorted + Comparator（5 问）

5. `sorted()` 无参版本，要求元素实现什么接口？

6. 写出「按字符串长度升序，长度相同按字典序」的一行代码。

7. `Comparator.comparing` 和 `Comparator.comparingInt` 有什么区别？
   为什么处理 `int` 字段时**优先用后者**？（提示：装箱）

8. `thenComparing` 可以链几次？链条长了有什么问题？
   提示：性能 / 可读性 —— 什么时候该换成 `Comparator` 的静态工厂组合。

9. `Comparator.reversed()` 放在链条的**哪个位置**，效果会不一样？
   举例说明 `.comparingInt(...).thenComparing(...).reversed()` 和
   `.comparingInt(...).reversed().thenComparing(...)` 的区别。

---

## 三、distinct（3 问）

10. `distinct()` 内部靠什么判断重复？（提示：`LinkedHashSet` + `equals`/`hashCode`）

11. 如果元素是普通 class 且**没重写 equals/hashCode**，`distinct()` 还能去重吗？
    为什么？（联系你 11/17 手打的那 31 条规则）

12. `distinct()` 是**有状态**的中间操作（它得记住见过什么）。
    这对「并行流」有什么影响？

---

## 四、limit / skip / 顺序（4 问）

13. **实验题**：拿 `1..10` 的流
    - `skip(2).limit(3)` 结果是？
    - `limit(3).skip(2)` 结果是？
    两个一样吗？为什么？

14. `limit` 在无限流里为什么能让程序结束？（提示：短路中间操作）

15. `skip` 是短路操作吗？`skip` 一个无限流会发生什么？

16. 如果一个流既 `.filter()` 又 `.limit(5)`，Stream 会遍历**全部**元素还是**只遍历到凑够 5 个**？
    写一段代码证明你的答案。

---

## 五、惰性与副作用（4 问）

17. 「Stream 是惰性的」这句话，你的**实验**怎么证明的？
    写出你 TODO 5 里的 `before` 和 `after` 分别是什么，以及为什么。

18. 为什么 Stream 的 lambda 里**不能**改外部的局部变量？
    （提示：`effectively final`）如果非要改，怎么绕？（你 TODO 5 用的什么招）

19. `peek` 的官方定位是什么？为什么**不能**用 `peek` 做业务逻辑（比如改对象字段）？
    提示：终结操作可能不执行全部元素（比如 `findFirst` 之后）。

20. `forEach` 和 `forEachOrdered` 在串行流里有区别吗？并行流里呢？

---

## 六、并行流（2 问）

21. `.parallelStream()` 和 `.stream().parallel()` 有区别吗？
    并行流一定更快吗？举一个并行流**更慢**的场景。

22. 并行流 + `forEach` 打印，输出顺序会怎样？
    为什么会这样？（提示：ForkJoinPool 分片）

---

## 今天必须能脱口而出的三句

| # | 问题 | 我的答案（一句话） |
|---|---|---|
| A | map 和 flatMap 的区别 | |
| B | skip 和 limit 的顺序为什么会改变结果 | |
| C | 为什么 Stream 的中间操作不调终结操作就不执行 | |

---

## 自评

| 档次 | 标准 | 我 |
|---|---|---|
| 优秀 | 22 问 ≥ 20，且 A/B/C 三句都能一句话答出 | [ ] |
| 合格 | ≥ 17 问 | [ ] |
| 需补 | < 17 问 | [ ] |

**答不出的题号：**



---

## 明天（Day 3）预告

Day 3 讲 **终结操作 + `collect` 全套**，这是 Stream 后半段最值钱的部分：
- `Collectors.toList` / `toMap` / `groupingBy` / `partitioningBy` / `joining` / `counting` / `averagingDouble` / `maxBy`
- **`toMap` 的 key 重复会抛异常** —— 这是生产事故高发点

你今天把 22 问答完，明天会轻松很多。
