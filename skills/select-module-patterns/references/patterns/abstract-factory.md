# Abstract Factory — Абстрактная фабрика

[К группе «Порождающие»](creational.md)

Клиент получает объект, который создаёт сразу несколько типов продуктов одного семейства. Замена фабрики согласованно меняет весь набор.

**Участники.** Фабрика темы создаёт подпись и разделитель. Сборщик отчёта работает с обоими продуктами через контракты.

Оформление подписи и разделитель отчёта должны принадлежать одной теме. Потребитель получает фабрику согласованных элементов.

**Выигрыш.** Тему можно заменить в точке композиции, сохранив код сборки отчёта.

**Цена.** Добавление нового типа элемента потребует изменения контракта всех фабрик.

## Псевдокод

```text
Theme создаёт Label и Separator
BracketTheme создаёт подпись [text] и разделитель ---
render(theme) = theme.label().draw("A") + theme.separator().draw()
print render(BracketTheme)
```

Ожидаемый вывод примеров — `[A]---`.

## Java

```java
class Demo {
    interface Label { String draw(String text); }
    interface Separator { String draw(); }
    interface Theme {
        Label label();
        Separator separator();
    }

    static class BracketTheme implements Theme {
        public Label label() { return text -> "[" + text + "]"; }
        public Separator separator() { return () -> "---"; }
    }

    static String render(Theme theme) {
        return theme.label().draw("A") + theme.separator().draw();
    }

    public static void main(String[] args) {
        System.out.println(render(new BracketTheme()));
    }
}
```

## Go

```go
package main

import "fmt"

type Label func(string) string
type Separator func() string
type Theme interface {
	Label() Label
	Separator() Separator
}
type BracketTheme struct{}

func (BracketTheme) Label() Label {
	return func(s string) string { return "[" + s + "]" }
}
func (BracketTheme) Separator() Separator {
	return func() string { return "---" }
}
func render(theme Theme) string {
	return theme.Label()("A") + theme.Separator()()
}

func main() {
	fmt.Println(render(BracketTheme{}))
}
```

## C++

```cpp
#include <functional>
#include <iostream>
#include <string>
using std::string;
using std::function;

struct Theme {
    virtual function<string(string)> label() const = 0;
    virtual function<string()> separator() const = 0;
    virtual ~Theme() = default;
};
struct BracketTheme : Theme {
    function<string(string)> label() const override {
        return [](string text) { return "[" + text + "]"; };
    }
    function<string()> separator() const override {
        return [] { return "---"; };
    }
};
string render(const Theme& theme) {
    return theme.label()("A") + theme.separator()();
}

int main() {
    std::cout << render(BracketTheme{}) << '\n';
}
```

## Python

```python
class BracketTheme:
    def label(self):
        return lambda text: f"[{text}]"

    def separator(self):
        return lambda: "---"


def render(theme):
    return theme.label()("A") + theme.separator()()


print(render(BracketTheme()))
```
