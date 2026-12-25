# Modern Android Patterns

Пять навыков Codex для разработки на Kotlin под Android и Kotlin Multiplatform. С их помощью можно уточнить требования, проверить поведение экрана, спроектировать модули или реализовать фичу от первого примера до приёмки.

## С чего начать

В проекте с подключённым плагином назовите навык и опишите результат, который хотите получить. Для разбора без правок подойдёт такой запрос.

> Используй $define-business-requirements. В мозаике одно касание красит клетку и её отражение. Защищённые клетки менять нельзя. Уточни, как поступить с парой, если защищена только одна клетка, и составь примеры для приёмки. Файлы пока не меняй.

Сравните ответ с [критериями и примерами](skills/define-business-requirements/references/mirror-paint.md). В этом варианте защита одной клетки отменяет весь мазок. [В примере на Kotlin](examples/mirror-paint/README.md) можно вызвать операцию и проверить результат.

## Какой навык выбрать

| Задача | Навык |
|---|---|
| Согласовать границы задачи, критерии приёмки и примеры «Дано / Когда / Тогда» | [`define-business-requirements`](skills/define-business-requirements/SKILL.md) |
| Проверить отклик, загрузку, повторные действия и восстановление после ошибки | [`design-product-ux`](skills/design-product-ux/SKILL.md) |
| Определить границы модулей, владельцев контрактов и зависимости | [`systeam-design`](skills/systeam-design/SKILL.md) |
| Выбрать устройство модуля и обосновать паттерн на конкретном сценарии | [`select-module-patterns`](skills/select-module-patterns/SKILL.md) |
| Реализовать фичу, продолжить работу, провести рефакторинг или ревью | [`implement-android-code`](skills/implement-android-code/SKILL.md) |

## Как поручить разработку

> Используй $implement-android-code. В корзине два быстрых нажатия «+» должны добавить две единицы товара. Реализуй немедленный отклик и проверь, что запоздалый ответ сервера не отменяет последнее изменение.

Вы определяете поведение и границы задачи. Product Owner ведёт продуктовый бэклог, уточняет спорные решения и показывает результат. Product Manager [управляет командой](skills/implement-android-code/references/agent-team.md) и передаёт ваши решения всем, чьи задачи они затрагивают.

В [Jira-flow](skills/implement-android-code/references/jira-flow.md) есть три типа задач. Фича меняет поведение, багфикс восстанавливает его, исследование отвечает на открытый вопрос. Каждый багфикс связан с фичей, для которой нарушен согласованный сценарий. [Правила связей](skills/implement-android-code/references/jira-flow.md#связи-задач) показывают, когда ошибка блокирует сдачу и как снять блокировку.

До реализации нового правила вы увидите [псевдокод и ручную сверку с BDD](skills/implement-android-code/references/feature-workflow.md#зеркальный-мазок). Как только заработает первый сценарий, Product Owner покажет [демо](skills/implement-android-code/references/feature-workflow.md#демо). При сдаче Kotlin-фичи получите [руководство и справочник API](skills/implement-android-code/references/documentation.md) и [два независимых заключения «Воронки»](skills/implement-android-code/references/agent-team.md#воронка) по реализации и поведению продукта.

## Примеры по темам

| Задача | С чего начать | Как проверить решение |
| --- | --- | --- |
| Закрепление заметки | [Три исхода при одинаковом списке](examples/pin-note/README.md) | [Псевдокод и ручная сверка](examples/pin-note/docs/features/pin-note.md#ручная-сверка) |
| Таймер сна | [Критерии и BDD](skills/define-business-requirements/references/sleep-timer.md) | [Модули плеера](skills/systeam-design/references/sleep-timer.md) и [выбор паттернов](skills/select-module-patterns/references/sleep-timer.md) |
| Редактор шаблонов | [Граница MVP](skills/define-business-requirements/references/template-editor-mvp.md) | [Предпросмотр и сохранение в список](skills/systeam-design/references/template-list.md) |
| Android mesh | [Публичные и внутренние операции](skills/define-business-requirements/references/android-mesh-server.md) | [Вызовы между узлами](skills/systeam-design/references/android-mesh-server.md) и [события Nearby](skills/implement-android-code/references/mesh-connections.md) |
| Совместный просмотр | [Как уточнить сигналинг WebRTC](skills/define-business-requirements/references/webrtc-signaling.md) | [Применение SDP и повторная отправка offer](skills/implement-android-code/references/webrtc.md) |

## Сборка архива

В корне репозитория выполните одну из команд. В ZIP войдут [манифест](plugin.json) и каталог `skills/` со всеми пятью навыками.

```sh
# Из текущего коммита
git archive --format=zip --output=modern-android-patterns.zip HEAD plugin.json skills

# Из рабочей копии с локальными правками
python -m zipfile -c modern-android-patterns-local.zip plugin.json skills
```
