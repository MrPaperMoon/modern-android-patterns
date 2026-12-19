# Template Method — Шаблонный метод

[К группе «Поведенческие»](behavioral.md)

Общий метод фиксирует последовательность алгоритма и вызывает настраиваемые шаги. Подкласс переопределяет шаг или, при использовании композиции, предоставляет его реализацию.

**Участники.** Импортёр подготавливает исходную строку, конкретный декодер определяет формат результата.

Импорт заметки всегда очищает лишние пробелы по краям, затем декодирует значение. Подтип задаёт только шаг декодирования.

**Выигрыш.** Шаги с общими гарантиями и их порядок проверяются в одном месте.

**Цена.** Подкласс зависит от порядка вызовов. В языках с композицией тот же алгоритм удобно оформить как функцию с переданным шагом.

## Псевдокод

```text
Importer.run(raw):
    clean = trim(raw)
    return decode(clean)
TaggedImporter.decode(clean) = "note/" + clean
print TaggedImporter.run(" A ")
```

Ожидаемый вывод примеров — `note/A`.

## Java

```java
class Demo {
    abstract static class Importer {
        final String run(String raw) { return decode(raw.strip()); }
        abstract String decode(String clean);
    }
    static class TaggedImporter extends Importer {
        String decode(String clean) { return "note/" + clean; }
    }

    public static void main(String[] args) {
        System.out.println(new TaggedImporter().run(" A "));
    }
}
```

## Go

```go
package main

import (
	"fmt"
	"strings"
)

type Decoder interface{ Decode(string) string }
type TaggedDecoder struct{}

func (TaggedDecoder) Decode(clean string) string { return "note/" + clean }
func runImport(raw string, decoder Decoder) string {
	clean := strings.TrimSpace(raw)
	return decoder.Decode(clean)
}

func main() {
	fmt.Println(runImport(" A ", TaggedDecoder{}))
}
```

## C++

```cpp
#include <iostream>
#include <string>
using std::string;

class Importer {
public:
    string run(const string& raw) const {
        auto begin = raw.find_first_not_of(" \t\r\n");
        auto end = raw.find_last_not_of(" \t\r\n");
        return decode(begin == string::npos ? "" : raw.substr(begin, end - begin + 1));
    }
    virtual ~Importer() = default;
private:
    virtual string decode(const string& clean) const = 0;
};
class TaggedImporter : public Importer {
    string decode(const string& clean) const override { return "note/" + clean; }
};

int main() {
    std::cout << TaggedImporter{}.run(" A ") << '\n';
}
```

## Python

```python
class Importer:
    def run(self, raw):
        return self.decode(raw.strip())

    def decode(self, clean):
        raise NotImplementedError


class TaggedImporter(Importer):
    def decode(self, clean):
        return f"note/{clean}"


print(TaggedImporter().run(" A "))
```
