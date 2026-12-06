# Stream 中间方法（模块 E · Day 2）

> **只看课内的六把刀。** 对应黑马：Stream流-03-中间方法。
> 上一版我写了 flatMap / 无限流 / 惰性证明 —— 课里没讲，已全部删掉。
> 今天 10 问，全在课程范围内。

---

## 一、六把刀（6 问，每把一刀）

1. `filter` 的入参是什么？返回什么？
   （提示：`Predicate<T>` → `boolean`，返回还是 `Stream`）

    入参：Predicate<T>（本质是 T -> boolean 判断函数）
    返回：还是 Stream<T>（中间方法，返回新流）

3. `map` 和 `filter` 都是中间方法，区别是什么？
   一句话：一个决定「留不留」，一个决定「变成什么」。

    filter 决定“留不留”，map 决定“变成什么” 。
    filter：只筛不换，元素数量变少，元素内容不变
    map：一定要换，一对一转换，数量不变、内容变

5. `distinct` 去重后，**原来的顺序还在吗**？为什么？

    在 （对有序流）。因为 distinct 是基于元素 equals/hashCode 去掉重复项，但它保留每个元素 首次出现的相对位置 ，不重排。注意：无序流（如 parallelStream 的 HashSet 场景）顺序不保证。

7. `limit(3)` 和 `skip(2)` 分别做什么？
   拿 `[5,6,7,8,9]` 举例，各写一遍结果。

    limit(3) → 取前 3 个：[5,6,7]
    skip(2) → 跳过前 2 个：[7,8,9]

9. `Stream.concat(a, b)` 的作用？它和 `list.addAll()` 的区别是什么？

    Stream.concat(a.stream(), b.stream())：把两个 流 拼成一个新流，是 函数式 写法，不修改原集合，产生新结果
    list.addAll()：把另一个 集合 的元素加到当前 list，是 命令式 写法，会 修改调用方本身 ，产生副作用
    一句话：concat 产生新数据、原集合安全；addAll 改原对象、有副作用

11. 中间方法和终结方法，区别是什么？
    写出你学过的三个终结方法。

    中间方法：返回 Stream，可继续链式调用， 惰性 （不触发执行），如 filter/map/distinct/limit/skip
    终结方法：返回非 Stream（集合/数值/void）， 触发真正执行 ，如：
    collect()
    forEach()
    count()
    （另外 reduce、anyMatch、toArray 也算）

---

## 二、顺序问题（2 问，今天的重点）

7. **实验题**：输入 `["ab","cd","ab","e","fg"]`

   - `filter(长度>=2) → map(大写) → distinct → limit(2)` 结果是什么？
       ["AB","CD"]
   - 如果把 `limit(2)` **挪到 filter 前面**，结果还是同一个吗？
       这题用这个数据 碰巧一样 ，容易误判。换成 ["e","ab","cd"] 试试就露馅：
       正常顺序：filter 后 ab,cd → map → AB,CD → limit(2) → [AB,CD] ✅
       limit 提前：先取 ["e","ab"] → filter ["ab"] → map → [AB] ← 变了！

8. 想清楚上面为什么不一样，写一句话：
   **中间操作的顺序，会影响最终结果，因为 中间操作是逐个依次作用在流上的，每一步都改变了传给下一步的元素集合（数量和内容），前一步的输出就是后一步的输入。顺序一变，后续每一步拿到的数据都不同，最终结果自然不同。**

---

## 三、昨天那份作业的补救（2 问）

9. 昨天 `StreamBasicsDemo` 里用了 `groupingBy` —— 那是**第 05 集 collect** 的内容，你当时还没学。
   现在想一下：你觉得 `groupingBy` 大概是干什么的

    它是 collect 的 分组 工具：按某种规则把流里的元素分成若干组，返回一个 Map。
    例：list.stream().collect(Collectors.groupingBy(String::length)) → 按字符串长度分组得到 Map<Integer, List<String>>。相当于 SQL 的 GROUP BY。

11. 昨天那份 10/10 不算数。**你打算什么时候回来重做它？**
       （建议：看完 05 集 collect 的当天）

    看完“05 集 collect”的当天回来重做  StreamBasicsDemo 的 TODO 5/6，那份成绩才算数。你现在用的正是 collect 相关内容，可以把这题记到你的待办里。

---

## 自评

| 档次  | 标准                  | 我   |
| --- | ------------------- | --- |
| 优秀  | 10 问全答对，且第 7、8 问能讲清 | [ ] |
| 合格  | ≥ 8 问               | [ ] |
| 需补  | < 8 问               | [ ] |

**答不出的题号：**



---

## 下一步（不着急，按排期走）

- Day 3（12/06）：Stream流-04 终结方法 + 05 collect → 这一天看完，回来把昨天的 `StreamBasicsDemo` TODO 5/6 重做一遍，那份成绩才算数。
