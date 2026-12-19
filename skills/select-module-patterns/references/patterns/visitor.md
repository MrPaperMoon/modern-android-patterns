# Visitor — Посетитель

[К группе «Поведенческие»](behavioral.md)

Каждый тип элемента передаёт себя подходящему методу посетителя. Так выбор операции учитывает и конкретный элемент, и подключённого посетителя.

**Участники.** Текстовая и числовая ячейки реализуют accept. Посетитель Preview форматирует обе разновидности.

Редактор документа содержит текстовые и числовые ячейки. Каждая ячейка принимает посетителя и вызывает его операцию для своего конкретного типа.

**Выигрыш.** Новую операцию над известными типами можно добавить отдельным посетителем. Код форматирования собран по назначению.

**Цена.** Добавление нового типа ячейки меняет контракт посетителя и все реализации. Нужен доступ к данным элементов.

## Псевдокод

```text
Text.accept(visitor) = visitor.text(this)
Number.accept(visitor) = visitor.number(this)
Preview.text(cell) = cell.value
Preview.number(cell) = строка(cell.value)
print Text("A").accept(Preview), Number(2).accept(Preview)
```

Ожидаемый вывод примеров — `A 2`.

## Java

```java
import java.util.List;

class Demo {
    interface Cell { String accept(Visitor visitor); }
    interface Visitor {
        String visit(Text cell);
        String visit(NumberCell cell);
    }
    record Text(String value) implements Cell {
        public String accept(Visitor v) { return v.visit(this); }
    }
    record NumberCell(int value) implements Cell {
        public String accept(Visitor v) { return v.visit(this); }
    }
    static class Preview implements Visitor {
        public String visit(Text c) { return c.value(); }
        public String visit(NumberCell c) { return Integer.toString(c.value()); }
    }

    public static void main(String[] args) {
        Visitor preview = new Preview();
        List<Cell> cells = List.of(new Text("A"), new NumberCell(2));
        System.out.println(cells.get(0).accept(preview) + " " + cells.get(1).accept(preview));
    }
}
```

## Go

```go
package main

import (
	"fmt"
	"strconv"
)

type Cell interface{ Accept(Visitor) string }
type Visitor interface {
	Text(TextCell) string
	Number(NumberCell) string
}
type TextCell string
type NumberCell int

func (c TextCell) Accept(v Visitor) string   { return v.Text(c) }
func (c NumberCell) Accept(v Visitor) string { return v.Number(c) }

type Preview struct{}

func (Preview) Text(c TextCell) string     { return string(c) }
func (Preview) Number(c NumberCell) string { return strconv.Itoa(int(c)) }

func main() {
	cells := []Cell{TextCell("A"), NumberCell(2)}
	v := Preview{}
	fmt.Println(cells[0].Accept(v), cells[1].Accept(v))
}
```

## C++

```cpp
#include <iostream>
#include <string>
using std::string;
using std::to_string;

struct Text;
struct Number;
struct Visitor {
    virtual string visit(const Text&) const = 0;
    virtual string visit(const Number&) const = 0;
    virtual ~Visitor() = default;
};
struct Cell {
    virtual string accept(const Visitor&) const = 0;
    virtual ~Cell() = default;
};
struct Text : Cell {
    string value;
    explicit Text(string v) : value(v) {}
    string accept(const Visitor& v) const override { return v.visit(*this); }
};
struct Number : Cell {
    int value;
    explicit Number(int v) : value(v) {}
    string accept(const Visitor& v) const override { return v.visit(*this); }
};
struct Preview : Visitor {
    string visit(const Text& c) const override { return c.value; }
    string visit(const Number& c) const override { return to_string(c.value); }
};

int main() {
    Text title("A");
    Number count(2);
    Preview v;
    const Cell& first = title;
    const Cell& second = count;
    std::cout << first.accept(v) << ' ' << second.accept(v) << '\n';
}
```

## Python

```python
from dataclasses import dataclass


@dataclass
class Text:
    value: str

    def accept(self, visitor):
        return visitor.text(self)


@dataclass
class Number:
    value: int

    def accept(self, visitor):
        return visitor.number(self)


class Preview:
    def text(self, cell):
        return cell.value

    def number(self, cell):
        return str(cell.value)


cells = [Text("A"), Number(2)]
print(*(cell.accept(Preview()) for cell in cells))
```
