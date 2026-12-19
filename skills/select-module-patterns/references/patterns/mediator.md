# Mediator — Посредник

[К группе «Поведенческие»](behavioral.md)

Участники посылают события координатору. Он определяет, какие другие участники должны отреагировать.

**Участники.** Список сообщает о выборе образца, координатор обновляет панель деталей.

Выбор образца в списке должен обновить панель деталей. Компонент списка сообщает о выборе посреднику, который координирует участников экрана.

**Выигрыш.** Список можно заменить независимо от панели. Правила взаимодействия проверяются через одно событие.

**Цена.** Посредник растёт, если через него проводить несвязанные сценарии. Общий посредник требует явной области жизни.

## Псевдокод

```text
List.choose(id) сообщает посреднику о выборе
ScreenCoordinator связывает событие списка с Details.show(id)
list.choose("sample7")
print details.selected
```

Ожидаемый вывод примеров — `sample7`.

## Java

```java
import java.util.function.Consumer;

class Demo {
    static class Samples {
        Consumer<String> onSelect;
        void choose(String id) { onSelect.accept(id); }
    }
    static class Details { String selected = ""; }
    record ScreenCoordinator(Samples list, Details details) {
        void connect() { list.onSelect = id -> details.selected = id; }
    }

    public static void main(String[] args) {
        Samples list = new Samples();
        Details details = new Details();
        new ScreenCoordinator(list, details).connect();
        list.choose("sample7");
        System.out.println(details.selected);
    }
}
```

## Go

```go
package main

import "fmt"

type Samples struct{ onSelect func(string) }

func (e Samples) Choose(id string) { e.onSelect(id) }

type Details struct{ selected string }
type ScreenCoordinator struct {
	list    *Samples
	details *Details
}

func (s ScreenCoordinator) Connect() {
	s.list.onSelect = func(id string) { s.details.selected = id }
}

func main() {
	list, details := &Samples{}, &Details{}
	ScreenCoordinator{list, details}.Connect()
	list.Choose("sample7")
	fmt.Println(details.selected)
}
```

## C++

```cpp
#include <functional>
#include <iostream>
#include <string>
using std::string;
using std::function;

struct Samples {
    function<void(string)> onSelect;
    void choose(string id) { onSelect(id); }
};
struct Details { string selected; };
struct ScreenCoordinator {
    Samples& list;
    Details& details;
    void connect() { list.onSelect = [this](string id) { details.selected = id; }; }
};

int main() {
    Samples list;
    Details details;
    ScreenCoordinator screen{list, details};
    screen.connect();
    list.choose("sample7");
    std::cout << details.selected << '\n';
}
```

## Python

```python
class Samples:
    def choose(self, sample):
        self.on_select(sample)


class Details:
    selected = None


class ScreenCoordinator:
    def __init__(self, samples, details):
        self.details = details
        samples.on_select = self.selected

    def selected(self, sample):
        self.details.selected = sample


samples, details = Samples(), Details()
screen = ScreenCoordinator(samples, details)
samples.choose("sample7")
print(details.selected)
```
