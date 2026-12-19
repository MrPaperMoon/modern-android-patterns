# Flyweight — Легковес

[К группе «Структурные»](structural.md)

Многие экземпляры разделяют общие неизменяемые данные, а индивидуальное состояние хранится снаружи. Пул подбирает разделяемый объект по ключу.

**Участники.** Значок хранит тип места. Маркеры хранят отдельные координаты и ссылку на значок, найденный в пуле.

Для множества маркеров карты координаты различны, а значок одного типа общий. Пул выдаёт один неизменяемый значок по ключу, маркер хранит позицию отдельно.

**Выигрыш.** При множестве повторов расход памяти на тяжёлую общую часть зависит от числа типов значков.

**Цена.** Ключ должен учитывать всё общее состояние. Пул требует политики времени жизни и оправдан при измеримой экономии.

## Псевдокод

```text
icon(kind) = pool.getOrCreate(kind, ImmutableIcon)
a = Marker(10, icon("cafe"))
b = Marker(20, icon("cafe"))
print a.icon и b.icon одна ссылка
```

Ожидаемый вывод примеров — `shared`.

## Java

```java
import java.util.Map;
import java.util.HashMap;

class Demo {
    record Icon(String kind) {}
    record Marker(int x, Icon icon) {}
    static class Pool {
        final Map<String, Icon> icons = new HashMap<>();
        Icon icon(String key) { return icons.computeIfAbsent(key, Icon::new); }
    }

    public static void main(String[] args) {
        Pool pool = new Pool();
        Marker a = new Marker(10, pool.icon("cafe"));
        Marker b = new Marker(20, pool.icon("cafe"));
        if (a.icon() == b.icon()) System.out.println("shared");
    }
}
```

## Go

```go
package main

import "fmt"

type Icon struct{ kind string }
type Marker struct {
	x    int
	icon *Icon
}
type Pool map[string]*Icon

func (p Pool) Icon(key string) *Icon {
	if p[key] == nil {
		p[key] = &Icon{key}
	}
	return p[key]
}

func main() {
	pool := Pool{}
	a := Marker{10, pool.Icon("cafe")}
	b := Marker{20, pool.Icon("cafe")}
	if a.icon == b.icon {
		fmt.Println("shared")
	}
}
```

## C++

```cpp
#include <iostream>
#include <map>
#include <memory>
#include <string>
using std::string;
using std::map;
using std::shared_ptr;
using std::make_shared;

struct Icon { string kind; };
struct Marker { int x; shared_ptr<const Icon> icon; };
struct Pool {
    map<string, shared_ptr<const Icon>> icons;
    shared_ptr<const Icon> icon(string key) {
        auto& slot = icons[key];
        if (!slot) slot = make_shared<const Icon>(Icon{key});
        return slot;
    }
};

int main() {
    Pool pool;
    Marker a{10, pool.icon("cafe")}, b{20, pool.icon("cafe")};
    if (a.icon == b.icon) std::cout << "shared\n";
}
```

## Python

```python
from dataclasses import dataclass
from functools import cache


@dataclass(frozen=True)
class Icon:
    kind: str


@dataclass
class Marker:
    x: int
    icon: Icon


icon_for = cache(Icon)
a = Marker(10, icon_for("cafe"))
b = Marker(20, icon_for("cafe"))
if a.icon is b.icon:
    print("shared")
```
