# Modern Android Patterns

Плагин для разработки Android-приложений на Kotlin и общего кода Kotlin Multiplatform. Четыре навыка помогают пройти путь от постановки задачи до проверки реализации. Каждый можно использовать отдельно.

| Навык | Когда использовать |
| --- | --- |
| [`define-business-requirements`](skills/define-business-requirements/SKILL.md) | Проверить пользовательский путь, уточнить требования и описать критерии приёмки в BDD-сценариях. |
| [`systeam-design`](skills/systeam-design/SKILL.md) | Разделить ответственность между модулями и построить граф зависимостей. |
| [`select-module-patterns`](skills/select-module-patterns/SKILL.md) | Выбрать паттерны для каждого модуля и оценить их пользу и издержки на конкретном сценарии. |
| [`implement-android-code`](skills/implement-android-code/SKILL.md) | Реализовать фичу или провести рефакторинг с учётом стиля проекта, UI и границ между общим и платформенным кодом. |

## Пример запроса

Для разбора используйте [учебное условие про мозаику](skills/define-business-requirements/references/mirror-paint.md).

> Используй $define-business-requirements. В мозаике одно касание красит клетку и её отражение. Защищённые клетки менять нельзя. Уточни, как поступить с парой, если защищена только одна клетка, и составь примеры для приёмки.

## Сборка архива

В корне проекта выполните команду для текущего коммита.

```sh
git archive --format=zip --output=modern-android-patterns.zip HEAD plugin.json skills
```

В архив попадут [манифест](plugin.json) и каталог `skills/` с инструкциями, шаблонами и примерами.
