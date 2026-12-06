# 08 · Stream 终结方法与 collect（2026-12-07）

> 课内范围：黑马 Stream流-04 终结方法、Stream流-05 collect。
> 规则：每题自己写答案，不抄视频原话。写不出的就写「不会」——**空着比瞎写更糟**。

---

## 一、终结方法本身（4 问）

**1.** 中间方法和终结方法，从「返回值」上怎么区分？各举两个例子。

答：


**2.** `count()` 的返回类型是什么？（不是 int）为什么这个方法必须等到执行时才算出结果？

答：


**3.** 一个流调用了终结方法之后，还能再用吗？会抛什么异常？

答：


**4.** 下面这段代码最后打印什么？为什么？

```java
List<String> list = List.of("a", "b", "c");
Stream<String> s = list.stream().filter(x -> !x.equals("b"));
s.forEach(System.out::println);
s.forEach(System.out::println);
```

答：


---

## 二、collect 三兄弟（4 问）

**5.** `collect(Collectors.toList())` 和直接把 list 赋给变量，除了「写法不同」，本质区别是什么？

答：


**6.** 为什么 `collect(Collectors.toSet())` 得到的结果**顺序不确定**？

提示：想想它内部用的是哪个 Set 实现。

答：


**7.** `Collectors.joining(",")`、`joining(", ", "[", "]")` 这两个重载，分别对 `[a,b,c]` 输出什么？

答：


**8.** `toList()` 和 `toArray()` 有什么区别？`toArray(String[]::new)` 里那个参数是干什么的？

答：


---

## 三、分组（2 问 · 今天最重要）

**9.** `groupingBy(String::length)` 对 `["ab", "cd", "e"]` 得到什么？把结果原样写出来（包括类型）。

答：


**10.** `partitioningBy` 和 `groupingBy` 最本质的区别是什么？

提示：想想「如果某一组没有任何元素，结果里还有没有这个 key」。

答：


---

## 四、自查

- [ ] 这 10 题里，我**真的会**的有几题：____
- [ ] 我写「不会」的有几题：____（题号：______）
- [ ] `StreamTerminalOpsDemo` 跑出了 PASS 10 / FAIL 0

> 最后一栏也别跳过——你已经在「自评」上漏过 4 次了。
