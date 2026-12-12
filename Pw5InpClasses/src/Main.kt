import java.util.Locale
import java.util.Scanner
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt

val scanner = Scanner(System.`in`)

// ==========================================
// ГЕОМЕТРИЧЕСКИЕ КЛАССЫ
// ==========================================

data class Point(val x: Double, val y: Double) {
    fun distanceTo(other: Point): Double {
        return hypot(this.x - other.x, this.y - other.y)
    }

    override fun toString(): String {
        return String.format(Locale.US, "(%.2f; %.2f)", x, y)
    }
}

data class Circle(val center: Point, val radius: Double) {
    override fun toString(): String {
        return String.format(Locale.US, "Центр: %s, Радиус: %.4f", center, radius)
    }
}

class Triangle(val a: Point, val b: Point, val c: Point) {
    val sideA: Double = b.distanceTo(c) // сторона напротив вершины A
    val sideB: Double = a.distanceTo(c) // сторона напротив вершины B
    val sideC: Double = a.distanceTo(b) // сторона напротив вершины C


    fun isValid(): Boolean {
        return area() > 1e-9
    }


    fun area(): Double {
        return abs((b.x - a.x) * (c.y - a.y) - (c.x - a.x) * (b.y - a.y)) / 2.0
    }

    // Задача 1: Проверка принадлежности точки треугольнику (метод площадей / барицентрический)
    fun containsPoint(p: Point): Boolean {
        val pab = Triangle(p, a, b).area()
        val pbc = Triangle(p, b, c).area()
        val pca = Triangle(p, c, a).area()
        return abs(area() - (pab + pbc + pca)) < 1e-7
    }

    // Задача 4: Описанная окружность
    fun getCircumcircle(): Circle {
        val d = 2.0 * (a.x * (b.y - c.y) + b.x * (c.y - a.y) + c.x * (a.y - b.y))
        val aSq = a.x * a.x + a.y * a.y
        val bSq = b.x * b.x + b.y * b.y
        val cSq = c.x * c.x + c.y * c.y

        val ux = (aSq * (b.y - c.y) + bSq * (c.y - a.y) + cSq * (a.y - b.y)) / d
        val uy = (aSq * (c.x - b.x) + bSq * (a.x - c.x) + cSq * (b.x - a.x)) / d

        val center = Point(ux, uy)
        val radius = center.distanceTo(a)
        return Circle(center, radius)
    }

    // Задача 5: Вписанная окружность
    fun getIncircle(): Circle {
        val perimeter = sideA + sideB + sideC
        val ix = (sideA * a.x + sideB * b.x + sideC * c.x) / perimeter
        val iy = (sideA * a.y + sideB * b.y + sideC * c.y) / perimeter

        val center = Point(ix, iy)
        val semiPerimeter = perimeter / 2.0
        val radius = area() / semiPerimeter
        return Circle(center, radius)
    }
}

// ==========================================
// ГЛАВНОЕ МЕНЮ И ВАЛИДАЦИЯ ВВОДА
// ==========================================

fun main() {
    while (true) {
        println("\n=== ГЕОМЕТРИЧЕСКИЕ ЗАДАЧИ (ООП) ===")
        println("1. Точка и треугольник (внутри или вне)")
        println("2. Расстояние между двумя точками")
        println("3. Минимальное и максимальное расстояние во множестве точек")
        println("4. Описанная вокруг треугольника окружность")
        println("5. Вписанная в треугольник окружность")
        println("0. Выход")

        when (readInt("Выберите задачу (0-5): ", 0, 5)) {
            1 -> task1PointInTriangle()
            2 -> task2DistanceBetweenTwoPoints()
            3 -> task3MinMaxDistances()
            4 -> task4Circumcircle()
            5 -> task5Incircle()
            0 -> {
                println("Выход из программы.")
                return
            }
        }
    }
}

fun readInt(prompt: String, min: Int, max: Int = Int.MAX_VALUE): Int {
    while (true) {
        print(prompt)
        val num = scanner.nextLine().trim().toIntOrNull()
        if (num != null && num in min..max) return num
        println("Ошибка! Введите целое число от $min до $max.")
    }
}

fun readPoint(name: String): Point {
    while (true) {
        print("Введите координаты точки $name (X и Y через пробел, например: 2.5 -4): ")
        val input = scanner.nextLine().trim().replace(',', '.')
        val parts = input.split("\\s+".toRegex())
        if (parts.size == 2) {
            val x = parts[0].toDoubleOrNull()
            val y = parts[1].toDoubleOrNull()
            if (x != null && y != null && x.isFinite() && y.isFinite()) {
                return Point(x, y)
            }
        }
        println("Ошибка! Введите ровно два корректных числа через пробел.")
    }
}

fun readValidTriangle(): Triangle {
    while (true) {
        println("Задайте вершины треугольника:")
        val a = readPoint("A")
        val b = readPoint("B")
        val c = readPoint("C")
        val triangle = Triangle(a, b, c)
        if (triangle.isValid()) {
            return triangle
        }
        println("Ошибка! Точки A, B и C лежат на одной прямой или совпадают. Треугольник не существует. Попробуйте снова.\n")
    }
}

// ==========================================
// РЕАЛИЗАЦИЯ ЗАДАЧ
// ==========================================

fun task1PointInTriangle() {
    println("\n--- Задача 1: Точка и треугольник ---")
    val triangle = readValidTriangle()
    val p = readPoint("P (проверяемая точка)")

    if (triangle.containsPoint(p)) {
        println("Результат: Точка $p находится ВНУТРИ треугольника (или на его границе).")
    } else {
        println("Результат: Точка $p находится ВНЕ треугольника.")
    }
}

fun task2DistanceBetweenTwoPoints() {
    println("\n--- Задача 2: Расстояние между точками ---")
    val p1 = readPoint("1")
    val p2 = readPoint("2")
    val dist = p1.distanceTo(p2)
    println(String.format(Locale.US, "Расстояние между точками %s и %s равно: %.4f", p1, p2, dist))
}

fun task3MinMaxDistances() {
    println("\n--- Задача 3: Наибольшее и наименьшее расстояния ---")
    val n = readInt("Введите количество точек (минимум 3): ", 3)
    val points = mutableListOf<Point>()

    while (points.size < n) {
        val p = readPoint("#${points.size + 1}")
        
        if (points.any { it.distanceTo(p) < 1e-9 }) {
            println("Ошибка! Точка с такими координатами уже введена. Введите другую точку.")
        } else {
            points.add(p)
        }
    }

    var minDist = Double.MAX_VALUE
    var maxDist = 0.0
    var minPair: Pair<Point, Point>? = null
    var maxPair: Pair<Point, Point>? = null

    for (i in points.indices) {
        for (j in i + 1 until points.size) {
            val d = points[i].distanceTo(points[j])
            if (d < minDist) {
                minDist = d
                minPair = points[i] to points[j]
            }
            if (d > maxDist) {
                maxDist = d
                maxPair = points[i] to points[j]
            }
        }
    }

    println("\nРезультат:")
    println(String.format(Locale.US, "Минимальное расстояние: %.4f между точками %s и %s", minDist, minPair?.first, minPair?.second))
    println(String.format(Locale.US, "Максимальное расстояние: %.4f между точками %s и %s", maxDist, maxPair?.first, maxPair?.second))
}

fun task4Circumcircle() {
    println("\n--- Задача 4: Описанная окружность ---")
    val triangle = readValidTriangle()
    val circle = triangle.getCircumcircle()
    println("Параметры описанной окружности: $circle")
}

fun task5Incircle() {
    println("\n--- Задача 5: Вписанная окружность ---")
    val triangle = readValidTriangle()
    val circle = triangle.getIncircle()
    println("Параметры вписанной окружности: $circle")
}