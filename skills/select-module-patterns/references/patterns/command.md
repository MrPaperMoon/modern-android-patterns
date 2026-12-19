# Command — Команда

[К группе «Поведенческие»](behavioral.md)

Запрос представлен самостоятельным объектом или вызываемым значением, которое содержит всё необходимое для конкретного действия.

**Участники.** AddColor хранит получателя и название цвета. Исполнитель запускает сохранённую команду позже.

В палитру можно добавить цвет по отложенной команде. Объект команды связывает получателя и параметры, а планировщик выбирает момент исполнения.

**Выигрыш.** Команду можно поставить в очередь, передать другому исполнителю и проверить независимо от кнопки.

**Цена.** Для повтора, сохранения или отмены нужно явно определить идентификатор, сериализацию и обратную операцию.

## Псевдокод

```text
AddColor(colors, title).execute(): colors.append(title)
pending = AddColor(colors, "ochre")
исполнитель вызывает pending.execute()
print colors[0]
```

Ожидаемый вывод примеров — `ochre`.

## Java

```java
import java.util.ArrayList;
import java.util.List;

class Demo {
    interface Command { void execute(); }
    record AddColor(List<String> colors, String title) implements Command {
        public void execute() { colors.add(title); }
    }

    public static void main(String[] args) {
        List<String> colors = new ArrayList<>();
        Command pending = new AddColor(colors, "ochre");
        pending.execute();
        System.out.println(colors.get(0));
    }
}
```

## Go

```go
package main

import "fmt"

type Command interface{ Execute() }
type AddColor struct {
	colors *[]string
	title string
}

func (c AddColor) Execute() { *c.colors = append(*c.colors, c.title) }

func main() {
	var colors []string
	var pending Command = AddColor{&colors, "ochre"}
	pending.Execute()
	fmt.Println(colors[0])
}
```

## C++

```cpp
#include <functional>
#include <iostream>
#include <string>
#include <vector>
using std::string;
using std::vector;
using std::function;

struct AddColor {
    vector<string>& colors;
    string title;
    void operator()() const { colors.push_back(title); }
};

int main() {
    vector<string> colors;
    function<void()> pending = AddColor{colors, "ochre"};
    pending();
    std::cout << colors.front() << '\n';
}
```

## Python

```python
from dataclasses import dataclass


@dataclass
class AddColor:
    colors: list[str]
    title: str

    def execute(self):
        self.colors.append(self.title)


colors = []
pending = AddColor(colors, "ochre")
pending.execute()
print(colors[0])
```
