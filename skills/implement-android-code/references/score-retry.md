# Повторная отправка результата упражнения

В учебном тренажёре каждая завершённая попытка имеет свой номер. При отправке табло могло уже учесть результат, хотя приложение потеряло ответ. Повтор должен подтвердить ту же попытку. Две разные попытки с равными баллами учитываются отдельно.

## Контракт и порядок записи

Завершённая попытка неизменяема. Её уникальный номер и баллы сохраняются локально до отправки. Табло принимает повтор с тем же номером и теми же данными без второй записи. Если табло этого не гарантирует, одна локальная отметка не решит задачу при потере ответа.

```kotlin
data class Score(val number: Long, val points: Int, val sent: Boolean)

interface Scores {
    suspend fun read(number: Long): Score
    suspend fun markSent(number: Long)
}

fun interface Board {
    suspend fun put(number: Long, points: Int)
}

class ScoreRepository(private val scores: Scores, private val board: Board) {
    suspend fun submit(number: Long) {
        val saved = scores.read(number)
        if (saved.sent) return
        board.put(saved.number, saved.points)
        scores.markSent(saved.number)
    }
}
```

При ошибке чтения вызов табло не состоится. При потере подтверждения или сбое локальной отметки следующая отправка повторит прежний ключ. Само начисление баллов остаётся правилом тренажёра. Репозиторий согласует два источника данных.

## Проверка потери ответа

```kotlin
@Test
fun retryAfterLostReply() = runTest {
    var row = Score(17L, 8, false)
    val storage = object : Scores {
        override suspend fun read(number: Long) = row.also { check(it.number == number) }
        override suspend fun markSent(number: Long) {
            check(row.number == number)
            row = row.copy(sent = true)
        }
    }
    val entries = mutableMapOf<Long, Int>()
    var calls = 0
    val board = Board { number, points ->
        entries[number] = points
        calls++
        if (calls == 1) error("reply lost")
    }

    assertFailsWith<IllegalStateException> {
        ScoreRepository(storage, board).submit(17L)
    }
    assertFalse(row.sent)
    assertEquals(mapOf(17L to 8), entries)

    val restarted = ScoreRepository(storage, board)
    restarted.submit(17L)
    restarted.submit(17L)
    assertTrue(row.sent)
    assertEquals(2, calls)
    assertEquals(mapOf(17L to 8), entries)
}
```

Здесь подставное табло записывает результат до сбоя. Если бы ошибка происходила раньше записи, тест не проверял бы потерю ответа. Для второго испытания подготовь ещё одну попытку с номером 18 и теми же баллами. Должны остаться две записи.

## Как выбирать зависимости

Свяжи `Board` с сетевой реализацией в точке композиции приложения, а с подставной — в тесте. Если хранилище блокирует поток, назначь подходящий диспетчер в реализации доступа к данным. При одновременных вызовах контракт табло сохраняет один результат, но число сетевых запросов может вырасти. Если требуется ограничить и его, проверь совместное выполнение по ключу попытки.
