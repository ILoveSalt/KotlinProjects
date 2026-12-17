package tetris.core

import kotlin.random.Random

/**
 * Генератор фигур «7-bag»: в каждой семёрке все семь тетромино выпадают ровно по одному разу.
 * Такой рандомайзер исключает длинные серии одинаковых фигур.
 */
class PieceBag(private val random: Random = Random.Default) {

    private val queue = ArrayDeque<PieceType>()

    fun reset() {
        queue.clear()
    }

    /** Следующая фигура. */
    fun next(): PieceType {
        if (queue.isEmpty()) refill()
        return queue.removeFirst()
    }

    /** Посмотреть ближайшие [count] фигур, не изымая их из очереди. */
    fun peek(count: Int): List<PieceType> {
        while (queue.size < count) refill()
        return queue.take(count)
    }

    private fun refill() {
        val batch = PieceType.entries.toMutableList()
        batch.shuffle(random)
        queue.addAll(batch)
    }
}
