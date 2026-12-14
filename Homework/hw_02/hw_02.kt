// ============================================================
// Домашняя работа №2
// ============================================================

import kotlin.properties.Delegates

// ============================================================
// Задание 1. Делегирование
// ============================================================

interface Logger {
    fun log(msg: String)
}

class ConsoleLogger : Logger {
    override fun log(msg: String) {
        println(msg)
    }
}

class Service(logger: Logger) : Logger by logger {
    fun doWork() {
        log("начали работу")
    }
}

// ============================================================
// Задание 2. Делегированные свойства lazy + observable
// ============================================================

class Profile {
    val id: Long by lazy {
        println("генерация id")
        42L
    }

    var nickname: String by Delegates.observable("гость") { _, old, new ->
        println("nickname: '$old' -> '$new'")
    }
}

// ============================================================
// Задание 3. Вложенный и внутренний класс
// ============================================================

class Outer(val x: Int) {
    class Nested {
        fun hello(): String = "Nested"
    }

    inner class Inner {
        fun getX(): Int = x
    }
}

// ============================================================
// Задание 4. Обобщённый Box<T>
// ============================================================

class Box<T>(var value: T) {
    fun get(): T = value
    fun set(v: T) { value = v }
    fun <R> map(f: (T) -> R): Box<R> = Box(f(value))
}

// ============================================================
// Задание 5. Мини-программа: обработчик заказов
// ============================================================

data class OrderItem(val name: String, val price: Double, val qty: Int)

sealed class OrderStatus {
    object New : OrderStatus()
    data class Paid(val amount: Double) : OrderStatus()
    object Shipped : OrderStatus()
    data class Cancelled(val reason: String) : OrderStatus()
}

data class Order(val id: Long, val items: List<OrderItem>) {
    fun total(): Double = items.sumOf { it.price * it.qty }
}

interface OrderProcessor {
    fun process(order: Order): OrderStatus
}

class SimpleOrderProcessor : OrderProcessor {
    override fun process(order: Order): OrderStatus =
        if (order.total() < 1000.0) OrderStatus.New
        else OrderStatus.Paid(order.total())
}

fun describe(s: OrderStatus): String = when (s) {
    OrderStatus.New          -> "Новый заказ"
    is OrderStatus.Paid      -> "Оплачен на ${s.amount}"
    OrderStatus.Shipped      -> "Отправлен"
    is OrderStatus.Cancelled -> "Отменён: ${s.reason}"
}

// ============================================================
// Задание 6. Мини-программа: «плагины» для форматирования
// ============================================================

interface Formatter {
    fun format(text: String): String
}

class UpperFormatter : Formatter {
    override fun format(text: String): String = text.uppercase()
}

class PrefixFormatter(val prefix: String) : Formatter {
    override fun format(text: String): String = prefix + text
}

class Pipeline(formatter: Formatter) : Formatter by formatter {
    fun run(text: String): String = format(text)
}

// ============================================================
// Задание 7. Мини-программа: «библиотека»
// ============================================================

sealed class LibraryItem {
    abstract val title: String
}

data class Book(
    override val title: String,
    val author: String,
    val pages: Int
) : LibraryItem()

data class Magazine(
    override val title: String,
    val issue: Int
) : LibraryItem()

abstract class Person(val name: String) {
    abstract fun role(): String
}

class Reader(name: String) : Person(name) {
    override fun role() = "Читатель"
}

class Librarian(name: String) : Person(name) {
    override fun role() = "Библиотекарь"
}

class Library {
    private val items = mutableListOf<LibraryItem>()

    fun add(item: LibraryItem) { items.add(item) }

    fun count(): Int = items.size

    fun titles(): List<String> = items.map { it.title }

    fun find(predicate: (LibraryItem) -> Boolean): List<LibraryItem> =
        items.filter(predicate)
}

// ============================================================
// main
// ============================================================

fun main() {

    // ---------- Задание 1 ----------
    println("=== Задание 1: Делегирование ===")
    val service = Service(ConsoleLogger())
    service.doWork()

    // ---------- Задание 2 ----------
    println("\n=== Задание 2: lazy + observable ===")
    val p = Profile()
    println(p.id)
    println(p.id)
    p.nickname = "Анна"
    p.nickname = "Аня"

    // ---------- Задание 3 ----------
    println("\n=== Задание 3: Nested vs Inner ===")
    val nested = Outer.Nested()
    println(nested.hello())
    val outer = Outer(42)
    val inner = outer.Inner()
    println(inner.getX())

    // ---------- Задание 4 ----------
    println("\n=== Задание 4: Box<T> ===")
    val box = Box(5)
    println(box.map { it * 2 }.get())
    println(Box("Kotlin").get())

    // ---------- Задание 5 ----------
    println("\n=== Задание 5: Обработчик заказов ===")
    val processor = SimpleOrderProcessor()
    val order1 = Order(1, listOf(OrderItem("Книга", 250.0, 2)))
    val order2 = Order(2, listOf(OrderItem("Ноутбук", 2500.0, 1)))
    for (order in listOf(order1, order2)) {
        val status = processor.process(order)
        println("Заказ ${order.id}: ${order.total()} → ${describe(status)}")
    }

    // ---------- Задание 6 ----------
    println("\n=== Задание 6: Плагины форматирования ===")
    val upper = Pipeline(UpperFormatter())
    println("UpperFormatter → ${upper.run("hello")}")
    val prefixed = Pipeline(PrefixFormatter(">> "))
    println("PrefixFormatter(\">> \") → ${prefixed.run("hello")}")

    // ---------- Задание 7 ----------
    println("\n=== Задание 7: Библиотека ===")
    val library = Library()
    library.add(Book("Мастер и Маргарита", "Булгаков", 480))
    library.add(Book("Война и мир", "Толстой", 1225))
    library.add(Book("Преступление и наказание", "Достоевский", 672))
    library.add(Magazine("Квант", 12))
    library.add(Magazine("Наука и жизнь", 7))

    println("Всего: ${library.count()}")
    println("Названия: ${library.titles()}")
    val found = library.find { it is Book && it.pages > 500 }
    println("Найдено по filter: ${found.size}")

    val people = listOf(Reader("Иван"), Librarian("Ольга"))
    people.forEach { println("${it.name} — ${it.role()}") }
}
