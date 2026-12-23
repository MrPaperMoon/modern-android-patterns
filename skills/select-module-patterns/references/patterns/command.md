# Command — Команда

[К группе «Поведенческие»](behavioral.md)

Запрос представлен самостоятельным объектом или вызываемым значением, которое содержит всё необходимое для конкретного действия.

**Участники.** AddTrack хранит получателя и название трека. Исполнитель запускает сохранённую команду позже.

Редактор очереди воспроизведения откладывает добавление трека. Объект команды связывает получателя и параметры, а планировщик выбирает момент исполнения.

**Выигрыш.** Команду можно поставить в очередь, передать другому исполнителю и проверить независимо от кнопки.

**Цена.** Для повтора, сохранения или отмены нужно явно определить идентификатор, сериализацию и обратную операцию.

## Псевдокод

```text
AddTrack(queue, title).execute(): queue.append(title)
pending = AddTrack(playlist, "demo")
исполнитель вызывает pending.execute()
print playlist[0]
```

Ожидаемый вывод примеров — `demo`.

## Java

```java
import java.util.ArrayList;
import java.util.List;

class Demo {
    interface Command { void execute(); }
    record AddTrack(List<String> queue, String title) implements Command {
        public void execute() { queue.add(title); }
    }

    public static void main(String[] args) {
        List<String> queue = new ArrayList<>();
        Command pending = new AddTrack(queue, "demo");
        pending.execute();
        System.out.println(queue.get(0));
    }
}
```

## Go

```go
package main

import "fmt"

type Command interface{ Execute() }
type AddTrack struct {
	queue *[]string
	title string
}

func (c AddTrack) Execute() { *c.queue = append(*c.queue, c.title) }

func main() {
	var queue []string
	var pending Command = AddTrack{&queue, "demo"}
	pending.Execute()
	fmt.Println(queue[0])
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

struct AddTrack {
    vector<string>& queue;
    string title;
    void operator()() const { queue.push_back(title); }
};

int main() {
    vector<string> queue;
    function<void()> pending = AddTrack{queue, "demo"};
    pending();
    std::cout << queue.front() << '\n';
}
```

## Python

```python
from dataclasses import dataclass


@dataclass
class AddTrack:
    queue: list[str]
    title: str

    def execute(self):
        self.queue.append(self.title)


queue = []
pending = AddTrack(queue, "demo")
pending.execute()
print(queue[0])
```
