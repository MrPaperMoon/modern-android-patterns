package mosaic

/** Результат одной попытки [paint]. */
sealed interface PaintResult

/**
 * Хотя бы одна цель защищена. Для следующего мазка используйте прежнюю полосу.
 *
 * @sample samples.protectedReflection
 */
data object Blocked : PaintResult

/**
 * Мазок разрешён, даже если у всех целей уже был выбранный цвет.
 *
 * @property strip новая полоса для следующего мазка.
 * @property targets номера выбранной клетки и её отражения без повторов.
 * @property changed позиции из [targets], где цвет действительно изменился.
 */
data class Applied(
    val strip: Strip,
    val targets: Set<Int>,
    val changed: Set<Int>,
) : PaintResult
