# Chain of Responsibility — Цепочка обязанностей

[К группе «Поведенческие»](behavioral.md)

Запрос проходит через настраиваемую последовательность обработчиков. Каждый участник определяет, продолжать ли обработку, и может завершить её своим результатом.

**Участники.** Проверки длины и пустой строки вызывают следующий обработчик только при успехе. Конечный обработчик принимает запрос.

Перед отправкой заметки несколько правил по очереди проверяют текст. Каждый обработчик может отклонить запрос или передать его дальше.

**Выигрыш.** Правила и их порядок можно задать при сборке, а причину первого отказа проверить отдельно.

**Цена.** Результат зависит от порядка. Следует определить, что происходит, когда запрос дошёл до конца цепочки.

## Псевдокод

```text
lengthCheck пропускает строки длиной до 10 дальше
blankCheck отклоняет пустую строку, иначе передаёт дальше
конечный обработчик возвращает ok
print lengthCheck(blankCheck(accept))("")
```

Ожидаемый вывод примеров — `empty`.

## Java

```java
class Demo {
    interface Handler { String handle(String text); }
    static Handler limit(int max, Handler next) {
        return text -> text.length() > max ? "long" : next.handle(text);
    }
    static Handler requireText(Handler next) {
        return text -> text.isEmpty() ? "empty" : next.handle(text);
    }

    public static void main(String[] args) {
        Handler chain = limit(10, requireText(text -> "ok"));
        System.out.println(chain.handle(""));
    }
}
```

## Go

```go
package main

import "fmt"

type Handler func(string) string

func limit(max int, next Handler) Handler {
	return func(s string) string {
		if len(s) > max {
			return "long"
		}
		return next(s)
	}
}
func requireText(next Handler) Handler {
	return func(s string) string {
		if s == "" {
			return "empty"
		}
		return next(s)
	}
}

func main() {
	accept := func(string) string { return "ok" }
	fmt.Println(limit(10, requireText(accept))(""))
}
```

## C++

```cpp
#include <functional>
#include <iostream>
#include <string>
using std::string;
using std::function;

using Handler = function<string(string)>;
Handler limit(int max, Handler next) {
    return [=](string s) { return s.size() > static_cast<size_t>(max) ? "long" : next(s); };
}
Handler requireText(Handler next) {
    return [=](string s) { return s.empty() ? "empty" : next(s); };
}

int main() {
    auto accept = [](string) { return "ok"; };
    std::cout << limit(10, requireText(accept))("") << '\n';
}
```

## Python

```python
def limit(maximum, following):
    def handle(text):
        if len(text) > maximum:
            return "long"
        return following(text)
    return handle


def require_text(following):
    return lambda text: following(text) if text else "empty"


chain = limit(10, require_text(lambda text: "ok"))
print(chain(""))
```
