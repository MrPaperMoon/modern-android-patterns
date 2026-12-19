# Factory Method — Фабричный метод

[К группе «Порождающие»](creational.md)

В базовом процессе выделяют переопределяемую операцию создания продукта. Процесс работает с контрактом продукта, а конкретный создатель выбирает реализацию.

**Участники.** Экспортёр задаёт порядок обработки отчёта. Его фабричный метод создаёт форматтер заголовка. Markdown-экспортёр выбирает оформление с префиксом.

При экспорте отчёта нужно получить заголовок в формате выбранного документа.

**Выигрыш.** Новый формат можно подключить к существующему процессу экспорта.

**Цена.** Каждый способ создания продукта требует отдельной реализации создателя. Простому выбору формата часто достаточно передать функцию.

## Псевдокод

```text
Exporter.export(title) = createFormatter().format(title)
MarkdownExporter.createFormatter() = MarkdownHeading
exporter = MarkdownExporter()
print exporter.export("Notes")
```

Ожидаемый вывод примеров — `## Notes`.

## Java

```java
class Demo {
    interface Formatter {
        String format(String title);
    }

    abstract static class Exporter {
        abstract Formatter createFormatter();
        String export(String title) { return createFormatter().format(title); }
    }

    static class MarkdownExporter extends Exporter {
        Formatter createFormatter() { return title -> "## " + title; }
    }

    public static void main(String[] args) {
        System.out.println(new MarkdownExporter().export("Notes"));
    }
}
```

## Go

```go
package main

import "fmt"

type Formatter func(string) string

type Creator interface {
	CreateFormatter() Formatter
}

type MarkdownExporter struct{}

func (MarkdownExporter) CreateFormatter() Formatter {
	return func(title string) string { return "## " + title }
}

func export(c Creator, title string) string {
	return c.CreateFormatter()(title)
}

func main() {
	fmt.Println(export(MarkdownExporter{}, "Notes"))
}
```

## C++

```cpp
#include <functional>
#include <iostream>
#include <string>
using std::string;
using std::function;

struct Exporter {
    virtual function<string(string)> createFormatter() const = 0;
    virtual ~Exporter() = default;
    string render(string title) const { return createFormatter()(title); }
};

struct MarkdownExporter : Exporter {
    function<string(string)> createFormatter() const override {
        return [](string title) { return "## " + title; };
    }
};

int main() {
    std::cout << MarkdownExporter{}.render("Notes") << '\n';
}
```

## Python

```python
class Exporter:
    def create_formatter(self):
        raise NotImplementedError

    def export(self, title):
        return self.create_formatter()(title)


class MarkdownExporter(Exporter):
    def create_formatter(self):
        return lambda title: "## " + title


print(MarkdownExporter().export("Notes"))
```
