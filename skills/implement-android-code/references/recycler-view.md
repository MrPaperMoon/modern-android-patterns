# Делегат строки RecyclerView

Нужно поставить статический разделитель между двумя строками, не добавляя ветку в общий адаптер. Делегат описывает разметку и привязку конкретной строки. Адаптер выбирает его по позиции, создаёт holder и сообщает делегату о завершении привязки.

## От позиции к разметке

В этой схеме идентификатор XML служит типом представления. Базовый делегат допускает пустую привязку. Для статического элемента достаточно указать ресурс.

```kotlin
abstract class RowDelegate {
    abstract val layoutId: Int
    open fun bind(view: View, payloads: List<Any>, onAction: (String) -> Unit) {}
    open fun unbind(view: View) {}
}

class DividerRow : RowDelegate() {
    override val layoutId = R.layout.row_divider
}
```

## Кто получает событие освобождения

При переиспользовании holder позиция уже может относиться к другому элементу. Сохрани ссылку на того, кто действительно заполнял представление. Это позволяет снять обработчики и при повторной привязке без промежуточного вызова `onViewRecycled`.

```kotlin
class Rows(
    private val items: List<RowDelegate>,
    private val onAction: (String) -> Unit
) : RecyclerView.Adapter<Rows.Holder>() {
    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        var bound: RowDelegate? = null
        fun release() {
            bound?.unbind(itemView)
            itemView.setOnClickListener(null)
            bound = null
        }
    }

    override fun getItemCount() = items.size
    override fun getItemViewType(position: Int) = items[position].layoutId

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val inflater = LayoutInflater.from(parent.context)
        return Holder(inflater.inflate(viewType, parent, false))
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        onBindViewHolder(holder, position, emptyList())
    }

    override fun onBindViewHolder(holder: Holder, position: Int, payloads: List<Any>) {
        val next = items[position]
        val same = holder.bound === next
        if (!same) holder.release()
        holder.bound = next
        next.bind(holder.itemView, if (same) payloads else emptyList(), onAction)
    }

    override fun onViewRecycled(holder: Holder) {
        holder.release()
        super.onViewRecycled(holder)
    }
}
```

Делегат с текстом при полной привязке задаёт все изменяемые поля, а при освобождении отменяет принадлежащую строке работу. Обработчик нажатия должен обращаться к текущей модели. Если делегат сменился, частичных данных предыдущей строки для этого недостаточно.

**Проверка.** Вставь `DividerRow()` между двумя строками. Прокрути их за границы экрана и вернись. Подписи и действия должны соответствовать текущим элементам. Переиспользуй один holder для двух разных строк одного типа и проверь, что первая получила `unbind`, а после нажатия приходит только действие второй строки.
