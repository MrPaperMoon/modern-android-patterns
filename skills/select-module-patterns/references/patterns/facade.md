# Facade — Фасад

[К группе «Структурные»](structural.md)

Фасад предоставляет потребителю операции более высокого уровня и внутри выполняет нужный протокол нескольких объектов.

**Участники.** Публикатор координирует выдачу адреса, загрузку и подтверждение. Каждый клиент отвечает за свой шаг.

Публикация клипа требует получить адрес загрузки, передать содержимое и подтвердить результат. Фасад предоставляет приложению одну операцию publish.

**Выигрыш.** Потребители освобождаются от порядка вызовов трёх клиентов и знания их форматов.

**Цена.** Контракт фасада должен описывать частичный успех и повтор операции. В примере показан успешный путь.

## Псевдокод

```text
Publisher.publish(clip):
    target = ticketClient.allocate(clip)
    receipt = uploadClient.send(target, clip)
    return catalog.confirm(receipt)
print publisher.publish("demo")
```

Ожидаемый вывод примеров — `published demo`.

## Java

```java
import java.util.function.Function;

class Demo {
    record Publisher(Function<String, String> allocate,
                     java.util.function.BiFunction<String, String, String> upload,
                     Function<String, String> confirm) {
        String publish(String clip) {
            String target = allocate.apply(clip);
            return confirm.apply(upload.apply(target, clip));
        }
    }

    public static void main(String[] args) {
        Publisher publisher = new Publisher(clip -> "slot", (target, clip) -> clip,
                                            receipt -> "published " + receipt);
        System.out.println(publisher.publish("demo"));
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

func (p Publisher) Publish(clip string) string {
	target := p.allocate(clip)
	return p.confirm(p.upload(target, clip))
}

func main() {
	p := Publisher{
		allocate: func(string) string { return "slot" },
		upload:   func(target, clip string) string { return clip },
		confirm:  func(receipt string) string { return "published " + receipt },
	}
	fmt.Println(p.Publish("demo"))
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
    string publish(string clip) const {
        auto target = allocate(clip);
        return confirm(upload(target, clip));
    }
};

int main() {
    Publisher p{
        [](string) { return "slot"; },
        [](string, string clip) { return clip; },
        [](string receipt) { return "published " + receipt; }
    };
    std::cout << p.publish("demo") << '\n';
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

    def publish(self, clip):
        target = self.allocate(clip)
        return self.confirm(self.upload(target, clip))


publisher = Publisher(lambda clip: "slot", lambda target, clip: clip,
                      lambda receipt: f"published {receipt}")
print(publisher.publish("demo"))
```
