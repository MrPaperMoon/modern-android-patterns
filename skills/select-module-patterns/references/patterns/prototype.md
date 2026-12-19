# Prototype — Прототип

[К группе «Порождающие»](creational.md)

Клиент вызывает операцию копирования у уже настроенного экземпляра. Тип объекта определяет, как воспроизвести его состояние.

**Участники.** Палитра создаёт копию вместе с метками.

Копия палитры получает собственный список меток. Палитра определяет, какие значения можно разделять между копиями.

**Выигрыш.** Клиент получает настроенную копию через общий контракт и не воспроизводит детали сборки.

**Цена.** Нужно явно решить, какие поля копировать, а какие разделять. Поверхностная копия списка свяжет две правки.

## Псевдокод

```text
Palette.copy() = Palette(копия списка tags)
a = Palette(["base"])
b = a.copy()
b.tags.append("new")
print size(a.tags), size(b.tags)
```

Ожидаемый вывод примеров — `1 2`.

## Java

```java
import java.util.ArrayList;
import java.util.List;

class Demo {
    interface Prototype<T> { T copy(); }
    record Palette(List<String> tags) implements Prototype<Palette> {
        public Palette copy() { return new Palette(new ArrayList<>(tags)); }
    }

    public static void main(String[] args) {
        Palette a = new Palette(new ArrayList<>(List.of("base")));
        Palette b = a.copy();
        b.tags().add("new");
        System.out.println(a.tags().size() + " " + b.tags().size());
    }
}
```

## Go

```go
package main

import "fmt"

type Palette struct{ Tags []string }

func (t Palette) Clone() Palette {
	return Palette{append([]string(nil), t.Tags...)}
}

func main() {
	a := Palette{[]string{"base"}}
	b := a.Clone()
	b.Tags = append(b.Tags, "new")
	fmt.Println(len(a.Tags), len(b.Tags))
}
```

## C++

```cpp
#include <iostream>
#include <memory>
#include <string>
#include <vector>
using std::string;
using std::vector;
using std::unique_ptr;
using std::make_unique;

struct Prototype {
    virtual unique_ptr<Prototype> clone() const = 0;
    virtual void add(string tag) = 0;
    virtual int size() const = 0;
    virtual ~Prototype() = default;
};
struct Palette : Prototype {
    vector<string> tags;
    unique_ptr<Prototype> clone() const override { return make_unique<Palette>(*this); }
    void add(string tag) override { tags.push_back(tag); }
    int size() const override { return static_cast<int>(tags.size()); }
};

int main() {
    Palette original;
    original.add("base");
    auto copy = original.clone();
    copy->add("new");
    std::cout << original.size() << ' ' << copy->size() << '\n';
}
```

## Python

```python
from dataclasses import dataclass


@dataclass
class Palette:
    tags: list[str]

    def clone(self):
        return Palette(self.tags.copy())


original = Palette(["base"])
draft = original.clone()
draft.tags.append("new")
print(len(original.tags), len(draft.tags))
```
