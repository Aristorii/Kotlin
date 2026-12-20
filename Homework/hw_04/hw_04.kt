// ============================================================
// Задание 1. Обобщённый класс Pair
// ============================================================

class Pair<A, B>(val first: A, val second: B) {
    fun swap(): Pair<B, A> = Pair(second, first)
}

// ============================================================
// Задание 2. Ограничение типа и сортировка
// ============================================================

fun <T : Comparable<T>> sortedDescending(list: List<T>): List<T> {
    return list.sortedDescending()
}

// ============================================================
// Задание 3. Ковариантность и out
// ============================================================

class Repository<out T>(private val items: List<T>) {
    fun getAll(): List<T> = items
}

// ============================================================
// Задание 4. Reified: фильтрация по типу
// ============================================================

inline fun <reified T> filterByType(list: List<Any>): List<T> {
    return list.filterIsInstance<T>()
}

// ============================================================
// Задание 5. Работа с Map: группировка
// ============================================================

fun main() {
    // --- Задание 1 ---
    val p = Pair("hello", 42)
    println(p.first)          // hello
    println(p.second)         // 42
    val swapped = p.swap()
    println(swapped.first)    // 42
    println(swapped.second)   // hello

    // --- Задание 2 ---
    println(sortedDescending(listOf(3, 1, 4, 1, 5))) // [5, 4, 3, 1, 1]
    println(sortedDescending(listOf("b", "a", "c"))) // [c, b, a]

    // --- Задание 3 ---
    val stringRepo = Repository(listOf("a", "b"))
    val anyRepo: Repository<Any> = stringRepo
    println(anyRepo.getAll()) // [a, b]

    // --- Задание 4 ---
    val mixed = listOf(1, "hello", 2.5, "world", 3)
    println(filterByType<String>(mixed)) // [hello, world]
    println(filterByType<Int>(mixed))    // [1, 3]

    // --- Задание 5 ---
    val words = listOf("apple", "banana", "avocado", "blueberry", "cherry", "apricot")
    val grouped = words
        .groupBy { it.first() }
        .mapValues { (_, list) -> list.sorted() }
    println(grouped)
    // {a=[apple, apricot, avocado], b=[banana, blueberry], c=[cherry]}
}
