# Публикация документа и границы репозитория

Опубликовать документ может только автор. Связь может оборваться после локальной записи или после обработки запроса на сервере. При повторе той же публикации сервер должен получить прежний идентификатор.

## Порядок операций

Для упражнения возьмём неизменяемую редакцию документа. Внешний сервис принимает повторный `put` по одному ключу без создания ещё одной публикации. Репозиторий получает хранилище, реализацию сервиса и генератор ключей.

```kotlin
data class Document(val id: String, val isAuthor: Boolean, val content: String,
                    val publicationId: String? = null)

interface DocumentStore {
    suspend fun find(id: String): Document?
    suspend fun save(document: Document)
}

fun interface Publisher {
    suspend fun put(key: String, content: String)
}

class DocumentRepository(
    private val store: DocumentStore,
    private val publisher: Publisher,
    private val newKey: () -> String
) {
    private val lock = Mutex()

    suspend fun publish(id: String): String = lock.withLock {
        val document = requireNotNull(store.find(id))
        require(document.isAuthor)
        val key = document.publicationId ?: newKey().also {
            store.save(document.copy(publicationId = it))
        }
        publisher.put(key, document.content)
        key
    }
}
```

Проверка авторства предшествует созданию ключа. Если локальная запись не удалась, запрос не уйдёт. При ошибке отправки следующий вызов найдёт уже сохранённое значение. Внешний сервис также проверяет права пользователя.

## Как проверить частичный сбой

```kotlin
@Test
fun retryReusesPublicationId() = runTest {
    var row = Document("draft", true, "sample")
    val store = object : DocumentStore {
        override suspend fun find(id: String) = row.takeIf { it.id == id }
        override suspend fun save(document: Document) { row = document }
    }
    val published = mutableMapOf<String, String>()
    var offline = true
    val service = Publisher { key, body ->
        check(!offline)
        published[key] = body
    }
    var sequence = 0
    fun open() = DocumentRepository(store, service) { "key-${++sequence}" }

    assertFailsWith<IllegalStateException> { open().publish(row.id) }
    val saved = assertNotNull(row.publicationId)
    assertTrue(published.isEmpty())
    offline = false
    assertEquals(saved, open().publish(row.id))
    assertEquals(saved, open().publish(row.id))
    assertEquals(1, sequence)
    assertEquals(mapOf(saved to row.content), published)
}
```

Создание репозитория заново исключает зависимость от поля старого экземпляра. Проверь также документ чужого автора. При отказе генератор, хранилище записи и сервис не должны вызываться.

## Где проходит граница

В отладочной конфигурации точка композиции связывает `Publisher` с реализацией в памяти, а в рабочей — с сетевым клиентом. В обоих случаях правило сохранения ключа остаётся в одном месте. Если публичная операция возвращает строку конкретной таблицы, смена схемы хранения затронет вызывающий код. В KMP проверь направление импортов по контрактам самой операции. Одна зависимость `:app → :shared` описывает расположение кода, но ещё не показывает, где защищено правило.

- `Mutex` упорядочивает вызовы внутри одного экземпляра, включая ожидание сети. Для нескольких писателей потребуется атомарное назначение ключа в общем хранилище.
- `CoroutineDispatcher` полезен для блокирующего источника. Например, реализация может выполнить чтение через `withContext(dispatcher) { storage.contains(id) }`. Этот выбор проверяй независимо от взаимного исключения.
- `CacheStrategy` имеет смысл, когда разные операции чтения требуют разного порядка обращения к сети и кэшу. Для проверки ключа публикации достаточно подставного сервиса.
