# WebRTC-клиент и границы его ответственности

[Обмен параметрами до открытия канала](../../define-business-requirements/references/webrtc-signaling.md) уже определён. Рассмотрим сторону, которая отправляет предложение. Клиент владеет одним `PeerConnection`. Он получает SDP по каналу сигналинга и применяет ответ к тому же соединению. Если вызывающий код уже работает с `SessionDescription`, дополнительная модель с копиями всех полей SDK здесь не нужна.

## Когда достаточно применить ответ

В этой ветке ожидается окончательный answer на установленный локальный offer. Промежуточные ответы и одновременное создание предложений не входят в пример. Обработчик вызывается последовательно в рамках одного раунда.

```kotlin
private suspend fun applyAnswer(sdp: SessionDescription): Boolean {
    val pc = peerConnection ?: return false
    if (sdp.type != SessionDescription.Type.ANSWER) return false
    if (pc.signalingState() != PeerConnection.SignalingState.HAVE_LOCAL_OFFER) return false
    if (pc.localDescription == null) return false

    suspendCoroutine<Unit> { continuation ->
        pc.setRemoteDescription(CompletionObserver(continuation), sdp)
    }
    return true
}
```

В примере `CompletionObserver` завершает ожидание один раз. При успехе он возвращает `Unit`, при ошибке установки SDP передаёт исключение. Возврат из вызова `setRemoteDescription` сам по себе ещё не подтверждает успех. Если отправкой и ожиданием занимается другой компонент, на этом ответственность клиента заканчивается.

## Когда клиент отвечает и за повтор

Теперь требуется при таймауте повторно отправить тот же offer. Каждому раунду назначаем отдельный ключ из идентификатора соединения и номера предложения. Получатель должен уметь распознать повтор. Операции ниже обрабатывает один последовательный владелец, а задача задержки только ставит событие в его очередь.

```kotlin
data class Round(val connectionId: String, val number: Long)
data class Pending(val key: Round, val offer: SessionDescription)

private var pending: Pending? = null
private var timerJob: Job? = null

private fun clearTimer() {
    timerJob?.cancel()
    timerJob = null
}

private suspend fun sendOffer(request: Pending) {
    clearTimer()
    pending = null
    signaling.sendOffer(request.key, request.offer).getOrThrow()
    pending = request
    timerJob = callScope.launch {
        delay(answerTimeoutMillis)
        timeouts.send(request.key)
    }
}

private suspend fun onTimeout(key: Round) {
    val request = pending ?: return
    if (request.key == key) sendOffer(request)
}

private suspend fun onNegotiation(key: Round, sdp: SessionDescription) {
    val request = pending ?: return
    if (key != request.key) return
    if (applyAnswer(sdp)) {
        pending = null
        clearTimer()
    }
}
```

Сигналинг передаёт ключ вместе с описанием. Пока обработчик ждёт SDK, событие таймаута может уже попасть в очередь. После успеха оно увидит пустой `pending`. При замене раунда старое событие отбрасывается по ключу. Владелец при закрытии соединения сбрасывает ожидание и отменяет `callScope`. Для ошибки SDK, отказа отправки и предела повторов определи отдельную политику завершения по требованиям приложения.

## Что проверить

- При состоянии `STABLE` или отсутствии локального описания клиент не устанавливает чужой ответ.
- Сдвинь тестовые часы до таймаута. Через сигналинг повторно уходит прежнее предложение с тем же ключом.
- Передай answer другого соединения или предыдущего раунда. Ожидание текущего ответа продолжается.
- Подтверди применение подходящего answer, затем доставь уже поставленный в очередь таймаут. Новых отправок нет.
