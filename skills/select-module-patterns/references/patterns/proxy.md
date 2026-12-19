# Proxy — Заместитель

[К группе «Структурные»](structural.md)

Заместитель принимает вызов через контракт исходного объекта и управляет доступом к нему. Здесь контроль состоит в отложенном создании.

**Участники.** Клиент использует Covers. LazyCovers хранит реальный каталог после первого запроса.

Каталог обложек дорог в создании. Виртуальный заместитель принимает запрос через тот же контракт и создаёт реальный каталог при первом чтении.

**Выигрыш.** Подключение в DI дёшево для потребителей, которым обложка может не понадобиться.

**Цена.** Задержка и ошибка создания проявляются при первом чтении. При конкурентном доступе нужна согласованная инициализация. Пример однопоточный.

## Псевдокод

```text
LazyCovers.title():
    если real отсутствует: real = factory()
    return real.title()
print lazy.title()
```

Ожидаемый вывод примеров — `cover`.

## Java

```java
import java.util.function.Supplier;

class Demo {
    interface Covers { String title(); }
    static class LazyCovers implements Covers {
        final Supplier<Covers> factory;
        Covers real;
        LazyCovers(Supplier<Covers> factory) { this.factory = factory; }
        public String title() {
            if (real == null) real = factory.get();
            return real.title();
        }
    }

    public static void main(String[] args) {
        Covers covers = new LazyCovers(() -> () -> "cover");
        System.out.println(covers.title());
    }
}
```

## Go

```go
package main

import "fmt"

type Covers interface{ Title() string }
type Catalog struct{}

func (Catalog) Title() string { return "cover" }

type LazyCovers struct {
	create func() Covers
	real   Covers
}

func (p *LazyCovers) Title() string {
	if p.real == nil {
		p.real = p.create()
	}
	return p.real.Title()
}

func main() {
	var covers Covers = &LazyCovers{create: func() Covers { return Catalog{} }}
	fmt.Println(covers.Title())
}
```

## C++

```cpp
#include <iostream>
#include <memory>
#include <string>
using std::string;
using std::unique_ptr;
using std::make_unique;

struct Covers {
    virtual string title() = 0;
    virtual ~Covers() = default;
};
struct Catalog : Covers { string title() override { return "cover"; } };
struct LazyCovers : Covers {
    unique_ptr<Covers> real;
    string title() override {
        if (!real) real = make_unique<Catalog>();
        return real->title();
    }
};

int main() {
    LazyCovers proxy;
    Covers& covers = proxy;
    std::cout << covers.title() << '\n';
}
```

## Python

```python
class Catalog:
    def title(self):
        return "cover"


class LazyCovers:
    def __init__(self, factory):
        self.factory = factory
        self.real = None

    def title(self):
        if self.real is None:
            self.real = self.factory()
        return self.real.title()


print(LazyCovers(Catalog).title())
```
