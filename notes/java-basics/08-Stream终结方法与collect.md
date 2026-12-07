# 08 · Stream 终结方法与 collect（2026-12-07）

> 课内范围：黑马 Stream流-04 终结方法、Stream流-05 collect。
> 规则：每题自己写答案，不抄视频原话。写不出的就写「不会」——**空着比瞎写更糟**。

---

## 一、终结方法本身（4 问）

**1.** 中间方法和终结方法，从「返回值」上怎么区分？各举两个例子。

答：

    中间方法的返回值是 Stream（或 IntStream 等），可以继续链式调用；终结方法返回值是具体结果（集合、数字、boolean 等），或是 void，链在这里断开。
    中间方法例：filter()、map()（返回 Stream）
    终结方法例：collect()（返回集合）、count()（返回 long）

**2.** `count()` 的返回类型是什么？（不是 int）为什么这个方法必须等到执行时才算出结果？

答：

    返回 long。因为 Stream 是 惰性求值 的：filter、map 等中间操作只记录「要做什么」，不真正处理数据；只有遇到 count 这种终结方法时，才一次性遍历元素、执行整条流水线把结果算出来。

**3.** 一个流调用了终结方法之后，还能再用吗？会抛什么异常？

答:

    不能。一个流只能被消费一次，用完就「关闭」了；再次使用会抛 IllegalStateException（常见提示 stream has already been operated upon or closed）。

**4.** 下面这段代码最后打印什么？为什么？

```java
List<String> list = List.of("a", "b", "c");
Stream<String> s = list.stream().filter(x -> !x.equals("b"));
s.forEach(System.out::println);
s.forEach(System.out::println);
```

答：

    先打印 a、c（第 3 行 forEach 过滤掉 "b" 后输出），随后第 4 行再调用 s.forEach(...) 时抛出 IllegalStateException。原因是 s 在第 3 行已经被终结方法 forEach 消费过，同一流不能重复使用。

---

## 二、collect 三兄弟（4 问）

**5.** `collect(Collectors.toList())` 和直接把 list 赋给变量，除了「写法不同」，本质区别是什么？

答：

    本质区别是 是否产生新集合、是否经过流处理 。collect(toList()) 是遍历流里的元素、把（可能经过 filter/map 变换后的）结果装进一个 新的  List；直接赋值只是引用同一个 List 对象（属于同一份数据的别名），不做任何加工。前者是「生成一个新结果」，后者是「指向原对象」。

**6.** 为什么 `collect(Collectors.toSet())` 得到的结果**顺序不确定**？

提示：想想它内部用的是哪个 Set 实现。

答：

    因为 Collectors.toSet() 底层用的是 HashSet，它按元素的 hashCode 决定存储位置，与插入顺序无关；遍历时按哈希桶顺序输出，因此顺序既不同于原列表，也不稳定。若要保序，应改用 toCollection(LinkedHashSet::new)。

**7.** `Collectors.joining(",")`、`joining(", ", "[", "]")` 这两个重载，分别对 `[a,b,c]` 输出什么？

答：

    joining(",") 输出：a,b,c
    joining(", ", "[", "]") 输出：[a, b, c]

**8.** `toList()` 和 `toArray()` 有什么区别？`toArray(String[]::new)` 里那个参数是干什么的？

答：

    toList() 把流收集成 List（Java 16+ 的 Stream.toList() 返回不可变列表）；toArray() 把流转成 数组 。toArray(String[]::new) 的参数是一个数组构造器，用来告诉方法「要创建什么类型、多大的数组」——它按流的元素个数创建 String[]，避免默认返回 Object[] 而需要强制类型转换。

---

## 三、分组（2 问 · 今天最重要）

**9.** `groupingBy(String::length)` 对 `["ab", "cd", "e"]` 得到什么？把结果原样写出来（包括类型）。

答：

    {2=[ab, cd], 1=[e]}
    类型：Map<Integer, List<String>>，key 是长度，value 是该长度下的所有字符串。

**10.** `partitioningBy` 和 `groupingBy` 最本质的区别是什么？

提示：想想「如果某一组没有任何元素，结果里还有没有这个 key」。

答：

    最本质区别是 空组是否保留 key 。partitioningBy 的 key 固定只有 true / false 两个桶，即使某一组没有元素，结果里 仍会保留该 key（value 为空 List） ；而 groupingBy 按实际数据分组， 不存在的类别就不会出现对应的 key 。所以 partitioningBy 适合二元判断，groupingBy 适合任意多类别。

---

## 四、自查

- [ ] 这 10 题里，我**真的会**的有几题：____
- [ ] 我写「不会」的有几题：____（题号：______）
- [ ] `StreamTerminalOpsDemo` 跑出了 PASS 10 / FAIL 0

> 最后一栏也别跳过——你已经在「自评」上漏过 4 次了。
