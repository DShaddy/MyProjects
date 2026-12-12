import java.util.Scanner
import kotlin.math.min
import kotlin.random.Random

val scanner = Scanner(System.`in`)

// ==========================================
// КЛАССЫ ПРЕДМЕТНОЙ ОБЛАСТИ (ООП)
// ==========================================

/**
 * Класс, описывающий направление (маршрут) поезда.
 */
data class Route(val departure: String, val destination: String) {
    override fun toString(): String = "$departure - $destination"
}

/**
 * Класс, описывающий паровоз (локомотив).
 */
class Locomotive(val model: String = "ТЭП70", val powerHp: Int = 4000) {
    override fun toString(): String = "Локомотив $model ($powerHp л.с.)"
}

/**
 * Класс, описывающий пассажирский вагон.
 */
class Wagon(val number: Int, val capacity: Int) {
    var passengersCount: Int = 0
        private set

    fun boardPassengers(availablePassengers: Int): Int {
        val boarded = min(capacity, availablePassengers)
        passengersCount = boarded
        return boarded
    }

    override fun toString(): String {
        return "Вагон №$number: вместимость — $capacity мест, занято пассажирами — $passengersCount"
    }
}

/**
 * Класс, описывающий сформированный поезд (паровоз + вагоны + маршрут).
 */
class Train(val route: Route, val locomotive: Locomotive) {
    private val wagons = mutableListOf<Wagon>()

    val wagonCount: Int
        get() = wagons.size

    fun addWagon(wagon: Wagon) {
        wagons.add(wagon)
    }

    fun getWagonsInfo(): List<Wagon> = wagons.toList()
}

// ==========================================
// ОСНОВНАЯ ЛОГИКА ПРОГРАММЫ
// ==========================================

val CITIES = listOf(
    "Москва", "Санкт-Петербург", "Новосибирск", "Екатеринбург", "Казань",
    "Нижний Новгород", "Челябинск", "Самара", "Омск", "Ростов-на-Дону",
    "Уфа", "Красноярск", "Воронеж", "Пермь", "Волгоград", "Бийск", "Барнаул"
)

fun main() {
    println("=== СИСТЕМА ПЛАНИРОВАНИЯ ОТПРАВКИ ПОЕЗДОВ ===")

    while (true) {
        println("\nВведите любую команду или нажмите Enter, чтобы составить поезд.")
        println("Для завершения работы введите EXIT:")
        print("> ")

        val command = scanner.nextLine().trim()
        if (command.equals("EXIT", ignoreCase = true)) {
            println("Работа программы завершена. До свидания!")
            break
        }

        runTrainPlanningCycle()
    }
}

fun runTrainPlanningCycle() {
    var currentRoute: Route? = null
    var ticketsSold: Int? = null
    var currentTrain: Train? = null

    println("\n--- Начинаем составление плана поезда ---")


    waitForStepConfirmation("Шаг 1. Нажмите Enter, чтобы создать направление...")
    currentRoute = createRandomRoute()
    println("[Этап 1 выполнен] Создано направление: $currentRoute")


    waitForStepConfirmation("\nШаг 2. Нажмите Enter, чтобы открыть кассу и продать билеты...")
    ticketsSold = Random.nextInt(5, 202) // от 5 до 201 включительно
    println("[Этап 2 выполнен] Продано билетов на направление «$currentRoute»: $ticketsSold шт.")


    waitForStepConfirmation("\nШаг 3. Нажмите Enter, чтобы сформировать состав (прицепить паровоз и вагоны)...")
    currentTrain = buildTrain(currentRoute, ticketsSold)
    println("[Этап 3 выполнен] Состав сформирован! Прицеплен ${currentTrain.locomotive} и ${currentTrain.wagonCount} вагон(ов).")


    waitForStepConfirmation("\nШаг 4. Нажмите Enter, чтобы отправить поезд в рейс...")
    dispatchTrain(currentTrain)
}

/**
 * Ожидание подтверждения перехода к следующему шагу (защита от случайного ввода и поддержка EXIT).
 */
fun waitForStepConfirmation(prompt: String) {
    while (true) {
        println(prompt)
        print("> ")
        val input = scanner.nextLine().trim()
        if (input.equals("EXIT", ignoreCase = true)) {
            println("Экстренное завершение работы программы.")
            System.exit(0)
        }

        return
    }
}

/**
 * Шаг 1: Случайный выбор двух разных городов из списка (17 городов).
 */
fun createRandomRoute(): Route {
    val selectedCities = CITIES.shuffled().take(2)
    return Route(selectedCities[0], selectedCities[1])
}

/**
 * Шаг 3: Создание паровоза и добавление вагонов вместимостью от 5 до 25,
 * пока не разместятся все пассажиры.
 */
fun buildTrain(route: Route, totalPassengers: Int): Train {
    val locomotive = Locomotive()
    val train = Train(route, locomotive)

    var remainingPassengers = totalPassengers
    var wagonNumber = 1

    while (remainingPassengers > 0) {
        val capacity = Random.nextInt(5, 26) // 
        val wagon = Wagon(wagonNumber, capacity)
        val boarded = wagon.boardPassengers(remainingPassengers)

        train.addWagon(wagon)
        remainingPassengers -= boarded
        wagonNumber++
    }

    return train
}

/**
 * Шаг 4: Отправка поезда и вывод подробного отчета по каждому вагону.
 */
fun dispatchTrain(train: Train) {
    println("\n==========================================")
    println("Поезд «${train.route}», состоящий из ${train.wagonCount} вагонов, отправлен!")
    println("В голове состава: ${train.locomotive}")
    println("Детализация по вагонам:")
    for (wagon in train.getWagonsInfo()) {
        println("  • $wagon")
    }
    println("==========================================")
}