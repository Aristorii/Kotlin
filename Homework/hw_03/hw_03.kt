// ============================================================
// Домашняя работа №3 (задания 3–10)
// ============================================================

import kotlin.math.PI
import kotlin.math.sqrt

// ============================================================
// Задание 3. Иерархия Animal → Dog, Cat
// ============================================================

open class Animal(val name: String) {
    open fun sound(): String = "..."
    open val description: String get() = "Животное по имени $name"
}

class Dog(name: String) : Animal(name) {
    override fun sound(): String = "Гав"
    override val description: String get() = "Собака $name"
}

class Cat(name: String) : Animal(name) {
    override fun sound(): String = "Мяу"
    // description наследуется из Animal
}

// ============================================================
// Задание 4. Абстрактная фигура
// ============================================================

abstract class Shape {
    abstract fun area(): Double
    abstract fun perimeter(): Double

    fun info(): String =
        "%s: area=%.2f, perim=%.2f".format(
            this::class.simpleName, area(), perimeter()
        )
}

class Circle(val radius: Double) : Shape() {
    override fun area() = PI * radius * radius
    override fun perimeter() = 2 * PI * radius
}

class Square(val side: Double) : Shape() {
    override fun area() = side * side
    override fun perimeter() = 4 * side
}

class Triangle(val a: Double, val b: Double, val c: Double) : Shape() {
    override fun area(): Double {
        val p = (a + b + c) / 2
        return sqrt(p * (p - a) * (p - b) * (p - c))
    }
    override fun perimeter() = a + b + c
}

// ============================================================
// Задание 5. data class + copy
// ============================================================

data class Product(
    val id: Long,
    val name: String,
    val price: Double
)

// ============================================================
// Задание 6. Синглтон + companion
// ============================================================

object Settings {
    var theme: String = "light"
    var fontSize: Int = 14
}

class Formatter {
    companion object {
        fun describe(fontSize: Int): String = "шрифт $fontSize pt"
    }
}

// ============================================================
// Задание 7. Валидация в init
// ============================================================

class Email(val value: String) {
    val domain: String

    init {
        require(value.isNotBlank()) { "Email не может быть пустым" }
        require(value.contains("@")) { "Email должен содержать @: '$value'" }
        domain = value.substringAfter("@")
    }
}

// ============================================================
// Задание 8. Полиморфизм: платежи
// ============================================================

abstract class Payment {
    abstract val name: String
    abstract fun pay(amount: Double): String
}

class CardPayment(val cardNumber: String) : Payment() {
    override val name: String get() = "Карта **** ${cardNumber.takeLast(4)}"
    override fun pay(amount: Double): String = "списано $amount"
}

class CashPayment : Payment() {
    override val name: String get() = "Наличные"
    override fun pay(amount: Double): String = "получено $amount"
}

// ============================================================
// Задание 9. Мини-программа: каталог товаров
// ============================================================

data class Category(val id: Long, val title: String)

data class ProductInCatalog(
    val id: Long,
    val name: String,
    val price: Double,
    val category: Category?
)

class Catalog {
    private val products = mutableListOf<ProductInCatalog>()

    fun add(p: ProductInCatalog) { products.add(p) }

    fun byCategory(category: Category): List<ProductInCatalog> =
        products.filter { it.category == category }

    fun averagePrice(): Double =
        if (products.isEmpty()) 0.0
        else products.sumOf { it.price } / products.size

    fun cheapest(): ProductInCatalog? =
        products.minByOrNull { it.price }

    fun count(): Int = products.size
}

// ============================================================
// Задание 10. Мини-программа: геометрическая коллекция
// ============================================================

sealed class Figure {
    abstract fun area(): Double
}

class CircleFigure(val radius: Double) : Figure() {
    override fun area() = PI * radius * radius
    override fun toString() = "Circle(radius=$radius)"
}

class Rectangle(val w: Double, val h: Double) : Figure() {
    override fun area() = w * h
    override fun toString() = "Rectangle(w=$w, h=$h)"
}

class TriangleFigure(val a: Double, val b: Double, val c: Double) : Figure() {
    override fun area(): Double {
        val p = (a + b + c) / 2
        return sqrt(p * (p - a) * (p - b) * (p - c))
    }
    override fun toString() = "Triangle(a=$a, b=$b, c=$c)"
}

class FigureCollection {
    private val figures = mutableListOf<Figure>()

    fun add(f: Figure) { figures.add(f) }

    fun totalArea(): Double = figures.sumOf { it.area() }

    fun largest(): Figure? = figures.maxByOrNull { it.area() }

    fun count(): Int = figures.size
}

// ============================================================
// main
// ============================================================

fun main() {

    // ---------- Задание 3 ----------
    println("=== Задание 3: Иерархия Animal ===")
    val animals: List<Animal> = listOf(
        Dog("Рекс"),
        Cat("Мурка"),
        Dog("Шарик"),
        Cat("Барсик")
    )
    animals.forEach { a ->
        println("${a.name}: ${a.sound()} — ${a.description}")
    }

    // ---------- Задание 4 ----------
    println("\n=== Задание 4: Абстрактная фигура ===")
    val shapes: List<Shape> = listOf(
        Circle(2.0),
        Square(3.0),
        Triangle(3.0, 4.0, 5.0)
    )
    shapes.forEach { println(it.info()) }

    // ---------- Задание 5 ----------
    println("\n=== Задание 5: data class + copy ===")
    val p1 = Product(1, "Кофе", 599.0)
    val p2 = Product(1, "Кофе", 599.0)
    val p3 = Product(2, "Чай", 499.0)

    println("p1 == p2     → ${p1 == p2}")
    println("p1 == p3     → ${p1 == p3}")

    val copy = p1.copy(price = 699.0)
    println("копия         → $copy")

    val (id, name, price) = p1
    println("unpack        → id=$id, name=$name, price=$price")

    // ---------- Задание 6 ----------
    println("\n=== Задание 6: Синглтон + companion ===")
    Settings.theme = "dark"
    println("theme = ${Settings.theme}")
    println(Formatter.describe(16))

    // ---------- Задание 7 ----------
    println("\n=== Задание 7: Валидация в init ===")
    val valid = Email("anna@example.com")
    println("domain → ${valid.domain}")
    try {
        Email("bad")
    } catch (e: IllegalArgumentException) {
        println("Ошибка: ${e.message}")
    }

    // ---------- Задание 8 ----------
    println("\n=== Задание 8: Полиморфизм: платежи ===")
    val payments: List<Payment> = listOf(
        CardPayment("1234567890121234"),
        CashPayment()
    )
    payments.forEach { p ->
        println("${p.name}: ${p.pay(100.0)}")
    }

    // ---------- Задание 9 ----------
    println("\n=== Задание 9: Каталог товаров ===")
    val drinks = Category(1, "Напитки")
    val food = Category(2, "Еда")

    val catalog = Catalog()
    catalog.add(ProductInCatalog(1, "Кофе", 599.0, drinks))
    catalog.add(ProductInCatalog(2, "Чай", 99.0, drinks))
    catalog.add(ProductInCatalog(3, "Хлеб", 45.0, food))
    catalog.add(ProductInCatalog(4, "Сыр", 350.0, food))

    println("Всего товаров: ${catalog.count()}")
    println("В категории Напитки: ${catalog.byCategory(drinks).size}")
    println("Средняя цена: %.2f".format(catalog.averagePrice()))
    val cheap = catalog.cheapest()
    println("Самый дешёвый: ${cheap?.name} (${"%.2f".format(cheap?.price)})")

    // ---------- Задание 10 ----------
    println("\n=== Задание 10: Геометрическая коллекция ===")
    val collection = FigureCollection()
    collection.add(CircleFigure(5.0))
    collection.add(Rectangle(4.0, 6.0))
    collection.add(TriangleFigure(3.0, 4.0, 5.0))
    collection.add(CircleFigure(2.0))
    collection.add(Rectangle(2.0, 2.0))

    println("Фигур: ${collection.count()}")
    println("Суммарная площадь: %.2f".format(collection.totalArea()))
    println("Самая большая: ${collection.largest()}")
}
