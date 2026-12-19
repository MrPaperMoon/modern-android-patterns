# Iterator — Итератор

[К группе «Поведенческие»](behavioral.md)

Курсор хранит позицию обхода и выдаёт следующий элемент через единый протокол. Коллекция управляет способом создания независимых курсоров.

**Участники.** Архив содержит записи. Каждый вызов операции обхода создаёт курсор со своей позицией.

Архив содержит несколько записей. Каждому читателю нужен свой курсор, чтобы продолжить просмотр с текущей позиции независимо от соседнего читателя.

**Выигрыш.** Клиенты обходят коллекцию через протокол итерации. Два обхода не делят изменяемый индекс.

**Цена.** Нужно определить конец обхода и поведение при изменении исходной коллекции. В примере данные постоянны во время обхода.

## Псевдокод

```text
a = archive.iterator(); b = archive.iterator()
a.next() получает A
print a.next(), b.next()
```

Ожидаемый вывод примеров — `B A`.

## Java

```java
import java.util.List;
import java.util.Iterator;

class Demo {
    static class Archive implements Iterable<String> {
        private final List<String> entries = List.of("A", "B");
        public Iterator<String> iterator() { return entries.iterator(); }
    }

    public static void main(String[] args) {
        Archive archive = new Archive();
        Iterator<String> a = archive.iterator();
        Iterator<String> b = archive.iterator();
        a.next();
        System.out.println(a.next() + " " + b.next());
    }
}
```

## Go

```go
package main

import "fmt"

type Archive struct{ entries []string }
type Cursor struct {
	entries []string
	index   int
}

func (a Archive) Iterator() *Cursor { return &Cursor{entries: a.entries} }
func (c *Cursor) Next() (string, bool) {
	if c.index == len(c.entries) {
		return "", false
	}
	item := c.entries[c.index]
	c.index++
	return item, true
}

func main() {
	archive := Archive{[]string{"A", "B"}}
	a, b := archive.Iterator(), archive.Iterator()
	a.Next()
	left, _ := a.Next()
	right, _ := b.Next()
	fmt.Println(left, right)
}
```

## C++

```cpp
#include <iostream>
#include <string>
#include <vector>
using std::string;
using std::vector;

class Archive {
    vector<string> entries{"A", "B"};
public:
    auto begin() const { return entries.cbegin(); }
    auto end() const { return entries.cend(); }
};

int main() {
    Archive archive;
    auto a = archive.begin();
    auto b = archive.begin();
    ++a;
    std::cout << *a << ' ' << *b << '\n';
}
```

## Python

```python
class Archive:
    def __init__(self):
        self._entries = ("A", "B")

    def __iter__(self):
        return iter(self._entries)


archive = Archive()
a, b = iter(archive), iter(archive)
next(a)
print(next(a), next(b))
```
