# Nearby и UDF. Адаптер, менеджер и актор

В [примере сети Android-устройств](../../systeam-design/references/android-mesh-server.md) пользователь запускает обмен и видит его состояние. Разделим три задачи. Адаптер отвечает за SDK, менеджер направляет события нужному участнику, актор обрабатывает команды и сообщает состояние ViewModel.

## Как колбэк становится событием

Внутри адаптера Nearby получаем результат подключения. Одно обнаружение соседа ещё не даёт права считать его подключённым.

```kotlin
override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
    if (result.status.isSuccess) {
        publish(LinkEvent.Connected(endpointId, isHost))
    } else {
        publish(LinkEvent.Rejected(endpointId))
    }
}
```

Для этого упражнения первая подписка включает поиск и объявление, а уход последнего подписчика освобождает соединения. Ниже `listeners` хранит функции доставки. Регистрация, снятие и вызов `publish` выполняются на одном диспетчере. Фрагмент показывает время жизни регистрации. Политику доставки при переполнении буфера выбирают отдельно.

```kotlin
suspend fun observe(listener: (LinkEvent) -> Unit) {
    val token = Any()
    listeners[token] = listener
    try {
        if (listeners.size == 1) startConnections()
        awaitCancellation()
    } finally {
        listeners.remove(token)
        if (listeners.isEmpty()) stopConnections()
    }
}
```

В данном варианте обработчик подписки менеджера помещает события в поток `events`. Записи диспетчеризуются последовательно. На уровне экрана подписка на состояние сервиса живёт отдельно от подписки менеджера на SDK.

## Кто отвечает за конкретный обмен

На один `endpointId` приходится один активный обработчик. Замыкание отправки удерживает идентификатор своего адресата.

```kotlin
private suspend fun routeEvents() {
    try {
        events.collect { event ->
            val id = event.endpointId
            when (event) {
                is LinkEvent.Connected -> {
                    val exchange = exchanges.getOrPut(id) {
                        Exchange { bytes -> adapter.send(id, bytes) }
                    }
                    exchange.onEvent(event)
                }
                is LinkEvent.Rejected, is LinkEvent.Disconnected -> {
                    exchanges.remove(id)?.close()
                }
                is LinkEvent.Payload -> exchanges[id]?.onEvent(event)
            }
            if (exchanges[id]?.isComplete == true) {
                exchanges.remove(id)?.close()
            }
        }
    } finally {
        exchanges.values.forEach { it.close() }
        exchanges.clear()
    }
}
```

Запоздалые данные после отключения не создают обработчик заново. Если SDK может повторно использовать идентификатор до завершения доставки старых событий, добавь к ключу поколение соединения.

## Как команда экрана превращается в состояние

ViewModel отправляет команду запуска в очередь и наблюдает `StateFlow`. Метод `send` возвращает результат постановки, чтобы вызывающая сторона могла обработать закрытие или переполнение очереди. Длительную работу запускаем отдельно от цикла обработки команд.

```kotlin
private val current = MutableStateFlow(ServiceState.Idle)
val state = current.asStateFlow()
private var session: Job? = null

fun send(command: ServiceAction) = actions.trySend(command)

private fun startService() {
    if (session?.isActive == true) return
    current.value = ServiceState.Starting
    session = scope.launch {
        try {
            manager.run(onReady = { current.value = ServiceState.Ready })
            current.value = ServiceState.Idle
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            current.value = ServiceState.Failed
        }
    }
}

private suspend fun stopService() {
    session?.cancelAndJoin()
    session = null
    current.value = ServiceState.Idle
}
```

В этом контракте менеджер подтверждает готовность после успешного старта адаптера, продолжает слушать события и снимает подписку при отмене. Колбэк действует только до завершения сеанса. Если поставить `Ready` после возврата из `run`, экран будет ждать весь сеанс.

## Проверка

1. Задержи подтверждение. Повторный запуск в `Starting` не создаёт ещё одну сессию. После подтверждения состояние уже `Ready`, хотя менеджер ещё работает.
2. Подключи двух соседей. Проверь адрес каждого ответа, заверши обмен с первым и доставь данные второму.
3. Отключи одну из двух подписок на адаптер. Поиск ещё активен. После снятия последней проверь остановку и очистку таблицы обменов.
4. Различи ошибку запуска и штатную отмену. В первом случае экран видит `Failed`, во втором команда остановки возвращает `Idle`.
