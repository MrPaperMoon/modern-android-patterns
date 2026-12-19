# Singleton — Одиночка

[К группе «Порождающие»](creational.md)

Предоставляет общую точку доступа к единственному экземпляру в заданной области. Для приложения с несколькими процессами или загрузчиками классов границу определяют отдельно.

**Участники.** Модуль или тип создаёт общий реестр, а клиенты получают одну ссылку.

Внутри одного процесса код обращается к одному реестру меток. Пример проверяет идентичность двух полученных ссылок.

**Выигрыш.** У потребителей одна согласованная точка доступа и единый срок жизни объекта.

**Цена.** Глобальная зависимость осложняет изоляцию тестов. Для изменяемых полей отдельно решается синхронизация. Если нужна лишь общая область жизни, экземпляр можно передать через DI.

## Псевдокод

```text
хранить единственный registry в области процесса
getRegistry() возвращает registry
print getRegistry() и getRegistry() указывают на один объект
```

Ожидаемый вывод примеров — `shared`.

## Java

```java
class Demo {
    enum Registry { INSTANCE }

    public static void main(String[] args) {
        if (Registry.INSTANCE == Registry.INSTANCE) System.out.println("shared");
    }
}
```

## Go

```go
package main

import "fmt"

type registry struct{ name string }

var sharedRegistry = &registry{name: "labels"}

func getRegistry() *registry { return sharedRegistry }

func main() {
	if getRegistry() == getRegistry() {
		fmt.Println("shared")
	}
}
```

## C++

```cpp
#include <iostream>


class Registry {
    Registry() = default;
public:
    Registry(const Registry&) = delete;
    Registry& operator=(const Registry&) = delete;
    static Registry& instance() {
        static Registry single;
        return single;
    }
};

int main() {
    if (&Registry::instance() == &Registry::instance()) std::cout << "shared\n";
}
```

## Python

```python
# Один экземпляр создаётся при импорте модуля.
_registry = {}


def get_registry():
    return _registry


if get_registry() is get_registry():
    print("shared")
```
