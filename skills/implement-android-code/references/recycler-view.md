# Строки палитры в RecyclerView

Учебная палитра состоит из образцов цвета и статического разделителя. Каждый тип строки описывает, какой XML использовать и как заполнить созданное представление. Адаптер делегирует привязку текущему элементу.

```kotlin
sealed interface PaletteRow {
    val layout: Int
    fun bind(view: View)
}

data class Swatch(val title: String, val selected: Boolean) : PaletteRow {
    override val layout = R.layout.swatch

    override fun bind(view: View) {
        view.findViewById<TextView>(R.id.title).text = title
        view.isSelected = selected
    }
}

object Gap : PaletteRow {
    override val layout = R.layout.palette_gap
    override fun bind(view: View) = Unit
}
```

В примере тип представления совпадает с идентификатором разметки. Строки одного типа должны поддерживать одинаковый способ создания holder.

```kotlin
class PaletteAdapter(private val rows: List<PaletteRow>) :
    RecyclerView.Adapter<PaletteAdapter.Cell>() {

    class Cell(view: View) : RecyclerView.ViewHolder(view)

    override fun getItemCount() = rows.size
    override fun getItemViewType(position: Int) = rows[position].layout

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Cell {
        val inflater = LayoutInflater.from(parent.context)
        return Cell(inflater.inflate(viewType, parent, false))
    }

    override fun onBindViewHolder(holder: Cell, position: Int) {
        rows[position].bind(holder.itemView)
    }
}
```

Привяжи к одному holder сначала выбранный образец «Охра», затем обычный «Индиго». Должны смениться и подпись, и выделение. Условие, которое устанавливает только положительное значение `isSelected`, оставило бы след предыдущей строки.

Вставь между образцами `Gap` и проверь типы в трёх позициях. У разделителя собственная разметка, поэтому он не получает holder образца. В этом варианте список постоянный. Если данные меняются, проверь ещё привязку после перестановки и сброс обработчиков, если они появились.
