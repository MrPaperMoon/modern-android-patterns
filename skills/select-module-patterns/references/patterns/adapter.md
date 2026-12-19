# Adapter — Адаптер

[К группе «Структурные»](structural.md)

Объект реализует контракт потребителя и переводит его вызовы и данные в формат существующего исполнителя.

**Участники.** Планировщик использует порт задержки в миллисекундах. Адаптер читает драйвер секунд и приводит единицы.

Порт планировщика ожидает задержку в миллисекундах, а драйвер выдаёт целые секунды. Адаптер реализует порт, переводит единицы и обращается к драйверу.

**Выигрыш.** Код планировщика сохраняет свой контракт при замене драйвера.

**Цена.** Преобразование может терять точность. Формат ошибок и единицы измерения нужно проверить на границе.

## Псевдокод

```text
SecondsDriver.delay() = 3
MillisecondsAdapter.delayMs() = driver.delay() × 1000
scheduler получает адаптер через порт Delay
print scheduler.delayMs()
```

Ожидаемый вывод примеров — `3000`.

## Java

```java
class Demo {
    interface Delay { long millis(); }
    static class SecondsDriver { long seconds() { return 3; } }
    record DelayAdapter(SecondsDriver driver) implements Delay {
        public long millis() { return driver.seconds() * 1000; }
    }

    public static void main(String[] args) {
        Delay delay = new DelayAdapter(new SecondsDriver());
        System.out.println(delay.millis());
    }
}
```

## Go

```go
package main

import "fmt"

type Delay interface{ Millis() int64 }
type SecondsDriver struct{}

func (SecondsDriver) Seconds() int64 { return 3 }

type DelayAdapter struct{ driver SecondsDriver }

func (a DelayAdapter) Millis() int64 { return a.driver.Seconds() * 1000 }

func main() {
	var delay Delay = DelayAdapter{SecondsDriver{}}
	fmt.Println(delay.Millis())
}
```

## C++

```cpp
#include <iostream>


struct Delay {
    virtual long millis() const = 0;
    virtual ~Delay() = default;
};
struct SecondsDriver { long seconds() const { return 3; } };
struct DelayAdapter : Delay {
    SecondsDriver driver;
    long millis() const override { return driver.seconds() * 1000; }
};

int main() {
    DelayAdapter adapter;
    const Delay& delay = adapter;
    std::cout << delay.millis() << '\n';
}
```

## Python

```python
class SecondsDriver:
    def seconds(self):
        return 3


class DelayAdapter:
    def __init__(self, driver):
        self.driver = driver

    def millis(self):
        return self.driver.seconds() * 1000


print(DelayAdapter(SecondsDriver()).millis())
```
