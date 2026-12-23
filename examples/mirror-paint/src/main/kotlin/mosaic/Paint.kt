package mosaic

/**
 * Красит выбранную клетку и её отражение одним мазком.
 *
 * Для позиции 2 отражением служит 4. Середина (3) попадает в цели один раз.
 * Защита любой цели отменяет весь мазок, в том числе для середины.
 * Повтор тем же цветом на свободной паре даёт пустое [Applied.changed].
 *
 * @param strip исходная полоса. Сохраняет все цвета при любом исходе.
 * @param position номер выбранной клетки слева направо, от 1 до 5.
 * @param color цвет для обеих целей.
 * @return [Applied] с новой полосой либо [Blocked], если хотя бы одна цель защищена.
 * @throws IllegalArgumentException если [position] вне диапазона.
 * @sample samples.mirrorStroke
 */
fun paint(strip: Strip, position: Int, color: Color): PaintResult {
    require(position in 1..5)
    val targets = setOf(position, 6 - position)
    if (targets.any { strip[it].locked }) return Blocked

    val changed = targets.filterTo(mutableSetOf()) { strip[it].color != color }
    val cells = (1..5).map { index ->
        val cell = strip[index]
        if (index in changed) cell.copy(color = color) else cell
    }
    return Applied(Strip(cells), targets, changed)
}
