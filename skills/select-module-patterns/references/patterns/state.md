# State — Состояние

[К группе «Поведенческие»](behavioral.md)

Контекст направляет событие текущему объекту состояния. Реакция зависит от этого состояния и может привести к переходу в другое.

**Участники.** Панель принимает нажатие. Collapsed и Expanded выбирают новое состояние с учётом текущего режима.

Кнопка панели переключает свёрнутое и раскрытое состояния. Каждое состояние определяет реакцию на нажатие.

**Выигрыш.** Правила перехода сосредоточены у конкретного состояния. Переход легко проверить последовательностью событий.

**Цена.** Число типов растёт с числом состояний. Для пары простых переходов достаточно перечисления и явной таблицы.

## Псевдокод

```text
Collapsed.press() → Expanded
Expanded.press() → Collapsed
Panel.press(): state = state.press()
нажать дважды из Collapsed и вывести имя состояния
```

Ожидаемый вывод примеров — `collapsed`.

## Java

```java
class Demo {
    interface Mode { Mode press(); String label(); }
    static class Collapsed implements Mode {
        public Mode press() { return new Expanded(); }
        public String label() { return "collapsed"; }
    }
    static class Expanded implements Mode {
        public Mode press() { return new Collapsed(); }
        public String label() { return "expanded"; }
    }
    static class Panel {
        Mode mode = new Collapsed();
        void press() { mode = mode.press(); }
    }

    public static void main(String[] args) {
        Panel p = new Panel();
        p.press();
        p.press();
        System.out.println(p.mode.label());
    }
}
```

## Go

```go
package main

import "fmt"

type Mode interface {
	Press() Mode
	Label() string
}
type Collapsed struct{}
type Expanded struct{}

func (Collapsed) Press() Mode    { return Expanded{} }
func (Collapsed) Label() string  { return "collapsed" }
func (Expanded) Press() Mode   { return Collapsed{} }
func (Expanded) Label() string { return "expanded" }

type Panel struct{ mode Mode }

func (p *Panel) Press() { p.mode = p.mode.Press() }

func main() {
	p := Panel{Collapsed{}}
	p.Press()
	p.Press()
	fmt.Println(p.mode.Label())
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

struct Mode {
    virtual unique_ptr<Mode> press() const = 0;
    virtual string label() const = 0;
    virtual ~Mode() = default;
};
struct Collapsed : Mode {
    unique_ptr<Mode> press() const override;
    string label() const override { return "collapsed"; }
};
struct Expanded : Mode {
    unique_ptr<Mode> press() const override { return make_unique<Collapsed>(); }
    string label() const override { return "expanded"; }
};
unique_ptr<Mode> Collapsed::press() const { return make_unique<Expanded>(); }
struct Panel {
    unique_ptr<Mode> mode = make_unique<Collapsed>();
    void press() { mode = mode->press(); }
};

int main() {
    Panel p;
    p.press();
    p.press();
    std::cout << p.mode->label() << '\n';
}
```

## Python

```python
class Collapsed:
    label = "collapsed"

    def press(self):
        return Expanded()


class Expanded:
    label = "expanded"

    def press(self):
        return Collapsed()


class Panel:
    def __init__(self):
        self.mode = Collapsed()

    def press(self):
        self.mode = self.mode.press()


panel = Panel()
panel.press()
panel.press()
print(panel.mode.label)
```
