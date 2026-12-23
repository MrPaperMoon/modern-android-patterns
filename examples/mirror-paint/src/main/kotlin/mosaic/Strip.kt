package mosaic

/** Цвет клетки в учебной палитре. */
enum class Color {
    /** Исходный фон. */
    WHITE,

    /** Цвет узора. */
    BLUE,
}

/**
 * Одна клетка мозаики.
 *
 * @property color текущий цвет заливки.
 * @property locked запрет на весь мазок, если клетка попала в число целей.
 */
data class Cell(val color: Color = Color.WHITE, val locked: Boolean = false)

/**
 * Снимок пяти клеток слева направо. Нумерация начинается с единицы.
 *
 * @param cells исходные клетки. Последующие изменения списка не влияют на снимок.
 * @throws IllegalArgumentException если передано не пять клеток.
 */
class Strip(cells: List<Cell>) {
    private val snapshot = cells.toList()

    init {
        require(snapshot.size == 5)
    }

    /**
     * Возвращает клетку на позиции [position] от 1 до 5.
     * @throws IndexOutOfBoundsException если позиция вне полосы.
     */
    operator fun get(position: Int): Cell = snapshot[position - 1]
}
