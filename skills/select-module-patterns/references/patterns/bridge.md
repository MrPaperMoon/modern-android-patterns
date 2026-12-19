# Bridge — Мост

[К группе «Структурные»](structural.md)

Абстракция хранит реализацию за контрактом. Расширения поведения абстракции и конкретные реализации могут развиваться по отдельности.

**Участники.** Обычное и срочное уведомления управляют содержанием сообщения. Канал определяет способ доставки.

У уведомления меняются независимо формат (обычный или срочный) и канал доставки (экран или журнал). Уведомление получает канал через контракт.

**Выигрыш.** Добавление нового канала не требует нового подкласса для каждого формата.

**Цена.** Нужны стабильные примитивы на стороне реализации. Если есть только одна ось изменений, разделение усложняет вызов.

## Псевдокод

```text
Notice(channel).send(text) → channel.write(text)
UrgentNotice добавляет префикс перед отправкой
LogChannel и ScreenChannel реализуют write
print UrgentNotice(LogChannel).send("disk")
```

Ожидаемый вывод примеров — `log: urgent disk`.

## Java

```java
class Demo {
    interface Channel { String write(String text); }
    static class Notice {
        final Channel channel;
        Notice(Channel channel) { this.channel = channel; }
        String send(String text) { return channel.write(text); }
    }
    static class Urgent extends Notice {
        Urgent(Channel channel) { super(channel); }
        String send(String text) { return super.send("urgent " + text); }
    }

    public static void main(String[] args) {
        Channel log = text -> "log: " + text;
        System.out.println(new Urgent(log).send("disk"));
    }
}
```

## Go

```go
package main

import "fmt"

type Channel func(string) string
type Notice struct{ channel Channel }

func (n Notice) Send(text string) string { return n.channel(text) }

type Urgent struct{ Notice }

func (u Urgent) Send(text string) string { return u.Notice.Send("urgent " + text) }

func main() {
	log := func(text string) string { return "log: " + text }
	fmt.Println(Urgent{Notice{log}}.Send("disk"))
}
```

## C++

```cpp
#include <functional>
#include <iostream>
#include <string>
using std::string;
using std::function;

struct Notice {
    function<string(string)> channel;
    explicit Notice(function<string(string)> out) : channel(out) {}
    virtual string send(string text) const { return channel(text); }
    virtual ~Notice() = default;
};
struct Urgent : Notice {
    using Notice::Notice;
    string send(string text) const override { return Notice::send("urgent " + text); }
};

int main() {
    Urgent notice([](string text) { return "log: " + text; });
    std::cout << notice.send("disk") << '\n';
}
```

## Python

```python
class Notice:
    def __init__(self, channel):
        self.channel = channel

    def send(self, text):
        return self.channel(text)


class Urgent(Notice):
    def send(self, text):
        return super().send("urgent " + text)


def log_channel(text):
    return "log: " + text


print(Urgent(log_channel).send("disk"))
```
