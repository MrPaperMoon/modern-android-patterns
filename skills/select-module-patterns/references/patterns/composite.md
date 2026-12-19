# Composite — Компоновщик

[К группе «Структурные»](structural.md)

Лист и группа реализуют общий контракт. Группа выполняет операцию над дочерними элементами, среди которых могут быть другие группы.

**Участники.** Файл хранит размер, а папка суммирует размеры дочерних элементов через общий интерфейс.

Папка содержит отдельные файлы и вложенные папки. Общая операция вычисления размера применима к листу и к узлу, который обходит детей.

**Выигрыш.** Клиент вычисляет размер дерева любой глубины через один контракт.

**Цена.** Нужно определить семантику операций для группы и листа и сохранять древовидную структуру.

## Псевдокод

```text
FileItem.size = размер файла
Folder.size = сумма child.size
root = Folder([FileItem(3), Folder([FileItem(4)])])
print root.size
```

Ожидаемый вывод примеров — `7`.

## Java

```java
import java.util.List;

class Demo {
    interface Entry { int size(); }
    record FileItem(int size) implements Entry {}
    record Folder(List<Entry> items) implements Entry {
        public int size() { return items.stream().mapToInt(Entry::size).sum(); }
    }

    public static void main(String[] args) {
        Entry root = new Folder(List.of(new FileItem(3), new Folder(List.of(new FileItem(4)))));
        System.out.println(root.size());
    }
}
```

## Go

```go
package main

import "fmt"

type Entry interface{ Size() int }
type FileItem int

func (t FileItem) Size() int { return int(t) }

type Folder []Entry

func (p Folder) Size() int {
	total := 0
	for _, item := range p {
		total += item.Size()
	}
	return total
}

func main() {
	root := Folder{FileItem(3), Folder{FileItem(4)}}
	fmt.Println(root.Size())
}
```

## C++

```cpp
#include <iostream>
#include <memory>
#include <vector>
using std::vector;
using std::shared_ptr;
using std::make_shared;

struct Entry {
    virtual int size() const = 0;
    virtual ~Entry() = default;
};
struct FileItem : Entry {
    int length;
    explicit FileItem(int length) : length(length) {}
    int size() const override { return length; }
};
struct Folder : Entry {
    vector<shared_ptr<Entry>> items;
    int size() const override {
        int total = 0;
        for (const auto& item : items) total += item->size();
        return total;
    }
};

int main() {
    auto inner = make_shared<Folder>();
    inner->items.push_back(make_shared<FileItem>(4));
    Folder root;
    root.items = {make_shared<FileItem>(3), inner};
    std::cout << root.size() << '\n';
}
```

## Python

```python
from dataclasses import dataclass


@dataclass
class FileItem:
    byte_count: int

    def size(self):
        return self.byte_count


class Folder:
    def __init__(self, items):
        self.items = items

    def size(self):
        return sum(item.size() for item in self.items)


print(Folder([FileItem(3), Folder([FileItem(4)])]).size())
```
