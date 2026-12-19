# Facade — Фасад

[К группе «Структурные»](structural.md)

Фасад предоставляет потребителю операции более высокого уровня и внутри выполняет нужный протокол нескольких объектов.

**Участники.** Публикатор координирует выдачу адреса, загрузку и подтверждение. Каждый клиент отвечает за свой шаг.

Публикация схемы требует получить адрес загрузки, передать содержимое и подтвердить результат. Фасад предоставляет приложению одну операцию publish.

**Выигрыш.** Потребители освобождаются от порядка вызовов трёх клиентов и знания их форматов.

**Цена.** Контракт фасада должен описывать частичный успех и повтор операции. В примере показан успешный путь.

## Псевдокод

```text
Publisher.publish(diagram):
    target = ticketClient.allocate(diagram)
    receipt = uploadClient.send(target, diagram)
    return catalog.confirm(receipt)
print publisher.publish("plan")
```

Ожидаемый вывод примеров — `published plan`.

## Java

```java
import java.util.function.Function;

class Demo {
    record Publisher(Function<String, String> allocate,
                     java.util.function.BiFunction<String, String, String> upload,
                     Function<String, String> confirm) {
        String publish(String diagram) {
            String target = allocate.apply(diagram);
            return confirm.apply(upload.apply(target, diagram));
        }
    }

    public static void main(String[] args) {
        Publisher publisher = new Publisher(diagram -> "slot", (target, diagram) -> diagram,
                                            receipt -> "published " + receipt);
        System.out.println(publisher.publish("plan"));
    }
}
```

## Go

```go
package main

import "fmt"

type Publisher struct {
	allocate func(string) string
	upload   func(string, string) string
	confirm  func(string) string
}

func (p Publisher) Publish(diagram string) string {
	target := p.allocate(diagram)
	return p.confirm(p.upload(target, diagram))
}

func main() {
	p := Publisher{
		allocate: func(string) string { return "slot" },
		upload:   func(target, diagram string) string { return diagram },
		confirm:  func(receipt string) string { return "published " + receipt },
	}
	fmt.Println(p.Publish("plan"))
}
```

## C++

```cpp
#include <functional>
#include <iostream>
#include <string>
using std::string;
using std::function;

struct Publisher {
    function<string(string)> allocate;
    function<string(string, string)> upload;
    function<string(string)> confirm;
    string publish(string diagram) const {
        auto target = allocate(diagram);
        return confirm(upload(target, diagram));
    }
};

int main() {
    Publisher p{
        [](string) { return "slot"; },
        [](string, string diagram) { return diagram; },
        [](string receipt) { return "published " + receipt; }
    };
    std::cout << p.publish("plan") << '\n';
}
```

## Python

```python
from dataclasses import dataclass
from collections.abc import Callable


@dataclass
class Publisher:
    allocate: Callable
    upload: Callable
    confirm: Callable

    def publish(self, diagram):
        target = self.allocate(diagram)
        return self.confirm(self.upload(target, diagram))


publisher = Publisher(lambda diagram: "slot", lambda target, diagram: diagram,
                      lambda receipt: f"published {receipt}")
print(publisher.publish("plan"))
```
