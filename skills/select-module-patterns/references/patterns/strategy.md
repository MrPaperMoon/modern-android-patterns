# Strategy — Стратегия

[К группе «Поведенческие»](behavioral.md)

Контекст получает алгоритм за общим контрактом. При сборке один алгоритм можно заменить другим, сохранив публичную операцию контекста.

**Участники.** Репозиторий — контекст. Политики CacheFirst и Refresh решают, как использовать переданные клиенты сети и БД.

Репозиторий получает сетевой клиент, клиент локальной БД и политику кэша через конструктор. Клиенту репозитория доступна одна операция чтения. На этом примере ресурс один, строка в БД изначально содержит old, сетевой клиент возвращает fresh.

**Выигрыш.** CacheFirst обслуживает попадание из БД и пополняет её при промахе. Refresh всегда читает сеть и заменяет локальное значение. Политику можно сменить в DI и проверить с теми же двумя клиентами.

**Цена.** Контракт политики должен определить семантику промаха, устаревания и ошибок. Образец демонстрирует успешное чтение. В прикладной реализации добавь ключ ресурса и правило отказа из ТЗ.

## Псевдокод

```text
Refresh.read(network, db):
    value = network.fetch()
    db.write(value)
    return value
CacheFirst.read(network, db):
    cached = db.read()
    если cached присутствует: return cached
    return Refresh.read(network, db)
Repository(network, db, policy).read() = policy.read(network, db)
print cacheFirstRepo.read(), refreshRepo.read(), cacheFirstRepo.read()
```

Ожидаемый вывод примеров — `old fresh fresh`.

## Java

```java
import java.util.Optional;

class Demo {
    interface Network { String fetch(); }
    static class Database {
        String value;
        Database(String initial) { value = initial; }
        Optional<String> read() { return Optional.ofNullable(value); }
        void write(String item) { value = item; }
    }
    interface CachePolicy { String read(Network network, Database db); }

    static String refresh(Network network, Database db) {
        String item = network.fetch();
        db.write(item);
        return item;
    }

    static String cacheFirst(Network network, Database db) {
        return db.read().orElseGet(() -> refresh(network, db));
    }

    record Repository(Network network, Database db, CachePolicy policy) {
        String read() { return policy.read(network, db); }
    }

    public static void main(String[] args) {
        Network network = () -> "fresh";
        Database db = new Database("old");
        Repository cached = new Repository(network, db, Demo::cacheFirst);
        Repository live = new Repository(network, db, Demo::refresh);
        System.out.println(cached.read() + " " + live.read() + " " + cached.read());
    }
}
```

## Go

```go
package main

import "fmt"

type Network interface{ Fetch() string }
type FixedNetwork struct{ value string }

func (n FixedNetwork) Fetch() string { return n.value }

type Database struct {
	value   string
	present bool
}

func (d *Database) Read() (string, bool) { return d.value, d.present }
func (d *Database) Write(value string)   { d.value, d.present = value, true }

type CachePolicy func(Network, *Database) string

func refresh(n Network, db *Database) string {
	value := n.Fetch()
	db.Write(value)
	return value
}
func cacheFirst(n Network, db *Database) string {
	if value, ok := db.Read(); ok {
		return value
	}
	return refresh(n, db)
}

type Repository struct {
	network Network
	db      *Database
	policy  CachePolicy
}

func (r Repository) Read() string { return r.policy(r.network, r.db) }

func main() {
	network, db := FixedNetwork{"fresh"}, &Database{"old", true}
	cached := Repository{network, db, cacheFirst}
	live := Repository{network, db, refresh}
	fmt.Println(cached.Read(), live.Read(), cached.Read())
}
```

## C++

```cpp
#include <functional>
#include <iostream>
#include <optional>
#include <string>
using std::string;
using std::optional;
using std::function;

using Network = function<string()>;
struct Database {
    optional<string> value;
    optional<string> read() const { return value; }
    void write(string item) { value = item; }
};
using CachePolicy = function<string(const Network&, Database&)>;
string refresh(const Network& network, Database& db) {
    auto item = network();
    db.write(item);
    return item;
}
string cacheFirst(const Network& network, Database& db) {
    if (auto item = db.read()) return *item;
    return refresh(network, db);
}
struct Repository {
    Network network;
    Database& db;
    CachePolicy policy;
    string read() const { return policy(network, db); }
};

int main() {
    Network network = [] { return "fresh"; };
    Database db{string("old")};
    Repository cached{network, db, cacheFirst}, live{network, db, refresh};
    std::cout << cached.read() << ' ' << live.read() << ' ' << cached.read() << '\n';
}
```

## Python

```python
from dataclasses import dataclass
from collections.abc import Callable


@dataclass
class Database:
    value: str | None

    def read(self):
        return self.value

    def write(self, item):
        self.value = item


def refresh(network, db):
    item = network()
    db.write(item)
    return item


def cache_first(network, db):
    cached = db.read()
    return cached if cached is not None else refresh(network, db)


@dataclass
class Repository:
    network: Callable
    db: Database
    policy: Callable

    def read(self):
        return self.policy(self.network, self.db)


def network():
    return "fresh"


db = Database("old")
cached = Repository(network, db, cache_first)
live = Repository(network, db, refresh)
print(cached.read(), live.read(), cached.read())
```
