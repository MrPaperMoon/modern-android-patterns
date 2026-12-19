# Decorator — Декоратор

[К группе «Структурные»](structural.md)

Объект реализует тот же контракт, что и вложенный компонент, и расширяет поведение его операции до или после вызова.

**Участники.** Считающий читатель оборачивает базовый источник и регистрирует каждое обращение к read.

Чтение документа получает дополнительное поведение — подсчёт обращений. Обёртка и исходный клиент поддерживают один контракт чтения.

**Выигрыш.** Поведение можно добавить в точке композиции и сочетать с другими обёртками.

**Цена.** Порядок вложения влияет на результат. Счётчик снаружи кэша учитывает попадания, а внутри — только промахи.

## Псевдокод

```text
CountingReader.read(key):
    calls += 1
    return inner.read(key)
r = CountingReader(Reader)
r.read("A")
print r.calls
```

Ожидаемый вывод примеров — `1`.

## Java

```java
class Demo {
    interface Reader { String read(String key); }
    static class CountingReader implements Reader {
        final Reader inner;
        int calls;
        CountingReader(Reader inner) { this.inner = inner; }
        public String read(String key) {
            calls++;
            return inner.read(key);
        }
    }

    public static void main(String[] args) {
        CountingReader reader = new CountingReader(key -> key);
        reader.read("A");
        System.out.println(reader.calls);
    }
}
```

## Go

```go
package main

import "fmt"

type Reader interface{ Read(string) string }
type Echo struct{}

func (Echo) Read(key string) string { return key }

type CountingReader struct {
	inner Reader
	calls int
}

func (r *CountingReader) Read(key string) string {
	r.calls++
	return r.inner.Read(key)
}

func main() {
	r := &CountingReader{inner: Echo{}}
	r.Read("A")
	fmt.Println(r.calls)
}
```

## C++

```cpp
#include <iostream>
#include <string>
using std::string;

struct Reader {
    virtual string read(string key) = 0;
    virtual ~Reader() = default;
};
struct Echo : Reader { string read(string key) override { return key; } };
struct CountingReader : Reader {
    Reader& inner;
    int calls = 0;
    explicit CountingReader(Reader& inner) : inner(inner) {}
    string read(string key) override {
        ++calls;
        return inner.read(key);
    }
};

int main() {
    Echo inner;
    CountingReader reader(inner);
    reader.read("A");
    std::cout << reader.calls << '\n';
}
```

## Python

```python
class CountingReader:
    def __init__(self, inner):
        self.inner = inner
        self.calls = 0

    def __call__(self, key):
        self.calls += 1
        return self.inner(key)


reader = CountingReader(lambda key: key)
reader("A")
print(reader.calls)
```
