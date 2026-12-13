import java.util.Locale
import java.util.Scanner

val scanner = Scanner(System.`in`)

interface CheckPhoto {
    fun showCheckPhoto()
}

interface Drink {
    fun drinkSale(pizzaName: String)
}

interface Sauce {
    fun sauceSale()
}

abstract class PizzaCity(
    protected val neapolitanPizzaPrice: Double,
    protected val romanPizzaPrice: Double,
    protected val sicilianPizzaPrice: Double,
    protected val tyroleanPizzaPrice: Double
) {
    protected var neapolitanPizzaCount = 0
    protected var romanPizzaCount = 0
    protected var sicilianPizzaCount = 0
    protected var tyroleanPizzaCount = 0

    protected var checkPhotoShownCount = 0
    protected var checkPhotoDeclinedCount = 0
    protected var totalDiscountAmount = 0.0
    protected val discountPerCheck = 50.0

    protected var coffeeSoldCount = 0
    protected var coffeeDeclinedCount = 0
    protected var totalCoffeeRevenue = 0.0
    protected val coffeePrice = 200.0
    protected val coffeeByPizza = mutableMapOf(
        "Неаполитанская пицца" to 0,
        "Римская пицца" to 0,
        "Сицилийская пицца" to 0,
        "Тирольская пицца" to 0
    )

    protected var cheeseSauceCount = 0
    protected var bbqSauceCount = 0
    protected var sauceDeclinedCount = 0
    protected val cheeseSaucePrice = 60.0
    protected val bbqSaucePrice = 70.0

    abstract fun neapolitanPizzaSale()
    abstract fun romanPizzaSale()
    abstract fun sicilianPizzaSale()
    abstract fun tyroleanPizzaSale()

    open fun showStatistics() {
        println("\n================ СТАТИСТИКА ПИЦЦЕРИИ ================")
        println("Продано пицц:")
        println("  • Неаполитанская: $neapolitanPizzaCount шт.")
        println("  • Римская: $romanPizzaCount шт.")
        println("  • Сицилийская: $sicilianPizzaCount шт.")
        println("  • Тирольская: $tyroleanPizzaCount шт.")

        val pizzaRevenue = neapolitanPizzaCount * neapolitanPizzaPrice +
                romanPizzaCount * romanPizzaPrice +
                sicilianPizzaCount * sicilianPizzaPrice +
                tyroleanPizzaCount * tyroleanPizzaPrice

        if (this is CheckPhoto) {
            val totalCheckPrompts = checkPhotoShownCount + checkPhotoDeclinedCount
            println("\n--- Фотография чека ---")
            println("Показано чеков: $checkPhotoShownCount шт. | Общая сумма скидок: ${formatMoney(totalDiscountAmount)} руб.")
            if (totalCheckPrompts > 0) {
                val shownPercent = checkPhotoShownCount * 100.0 / totalCheckPrompts
                val declinedPercent = checkPhotoDeclinedCount * 100.0 / totalCheckPrompts
                println(String.format(Locale.US, "Показывают чек: %.1f%% | Не показывают: %.1f%%", shownPercent, declinedPercent))
            } else {
                println("Данных по чекам пока нет.")
            }
        }

        if (this is Drink) {
            val totalCoffeePrompts = coffeeSoldCount + coffeeDeclinedCount
            println("\n--- Продажа кофе ---")
            println("Продано кофе: $coffeeSoldCount шт. | Выручка за кофе: ${formatMoney(totalCoffeeRevenue)} руб.")
            if (totalCoffeePrompts > 0) {
                val boughtPercent = coffeeSoldCount * 100.0 / totalCoffeePrompts
                val declinedPercent = coffeeDeclinedCount * 100.0 / totalCoffeePrompts
                println(String.format(Locale.US, "Покупают кофе: %.1f%% | Отказываются: %.1f%%", boughtPercent, declinedPercent))
            }

            if (coffeeSoldCount > 0) {
                println("Статистика покупки кофе к конкретным пиццам:")
                for ((pizzaName, count) in coffeeByPizza) {
                    val sharePercent = count * 100.0 / coffeeSoldCount
                    println(String.format(Locale.US, "  • %s: %d шт. (%.1f%%)", pizzaName, count, sharePercent))
                }
                val topEntry = coffeeByPizza.maxByOrNull { it.value }
                if (topEntry != null && topEntry.value > 0) {
                    val topPercent = topEntry.value * 100.0 / coffeeSoldCount
                    println(String.format(Locale.US, "Чаще всего кофе берут к пицце: «%s» (%d шт., %.1f%%)", topEntry.key, topEntry.value, topPercent))
                }
            } else {
                println("Кофе ещё ни разу не покупали.")
            }
        }

        var totalSauceRevenue = 0.0
        if (this is Sauce) {
            val cheeseRevenue = cheeseSauceCount * cheeseSaucePrice
            val bbqRevenue = bbqSauceCount * bbqSaucePrice
            totalSauceRevenue = cheeseRevenue + bbqRevenue

            println("\n--- Продажа соусов ---")
            println("  • Сырный соус: $cheeseSauceCount шт. — выручка: ${formatMoney(cheeseRevenue)} руб.")
            println("  • Соус Барбекю: $bbqSauceCount шт. — выручка: ${formatMoney(bbqRevenue)} руб.")
            println("Всего продано соусов: ${cheeseSauceCount + bbqSauceCount} шт. | Отказов: $sauceDeclinedCount")
        }

        val finalRevenue = pizzaRevenue + totalCoffeeRevenue + totalSauceRevenue - totalDiscountAmount
        println("\n-----------------------------------------------------")
        println("ИТОГОВАЯ ВЫРУЧКА ПИЦЦЕРИИ: ${formatMoney(finalRevenue)} руб.")
        println("=====================================================\n")
    }

    protected fun formatMoney(value: Double): String = String.format(Locale.US, "%.2f", value)
}
class PizzaMoscow(
    neapolitanPizzaPrice: Double,
    romanPizzaPrice: Double,
    sicilianPizzaPrice: Double,
    tyroleanPizzaPrice: Double
) : PizzaCity(neapolitanPizzaPrice, romanPizzaPrice, sicilianPizzaPrice, tyroleanPizzaPrice), CheckPhoto {

    override fun showCheckPhoto() {
        println("У вас есть фотография чека? (Скидка ${formatMoney(discountPerCheck)} руб.)")
        println("1. Да\n2. Нет")
        if (readInt("Ваш выбор: ", 1, 2) == 1) {
            checkPhotoShownCount++
            totalDiscountAmount += discountPerCheck
            println("Вам будет сделана скидка ${formatMoney(discountPerCheck)} рублей.")
        } else {
            checkPhotoDeclinedCount++
        }
    }

    override fun neapolitanPizzaSale() {
        neapolitanPizzaCount++
        println("Спасибо за покупку неаполитанской пиццы в Москве!")
    }

    override fun romanPizzaSale() {
        romanPizzaCount++
        println("Спасибо за покупку римской пиццы в Москве!")
    }

    override fun sicilianPizzaSale() {
        sicilianPizzaCount++
        println("Спасибо за покупку сицилийской пиццы в Москве!")
    }

    override fun tyroleanPizzaSale() {
        tyroleanPizzaCount++
        println("Спасибо за покупку тирольской пиццы в Москве!")
    }
}

class PizzaPeter(
    neapolitanPizzaPrice: Double,
    romanPizzaPrice: Double,
    sicilianPizzaPrice: Double,
    tyroleanPizzaPrice: Double
) : PizzaCity(neapolitanPizzaPrice, romanPizzaPrice, sicilianPizzaPrice, tyroleanPizzaPrice), Drink {

    override fun drinkSale(pizzaName: String) {
        println("Вы будете кофе? (Цена: ${formatMoney(coffeePrice)} руб.)")
        println("1. Да\n2. Нет")
        if (readInt("Ваш выбор: ", 1, 2) == 1) {
            coffeeSoldCount++
            totalCoffeeRevenue += coffeePrice
            coffeeByPizza[pizzaName] = coffeeByPizza.getOrDefault(pizzaName, 0) + 1
            println("С вас ${formatMoney(coffeePrice)} рублей за кофе.")
        } else {
            coffeeDeclinedCount++
        }
    }

    override fun neapolitanPizzaSale() {
        neapolitanPizzaCount++
        println("Спасибо за покупку неаполитанской пиццы в Санкт-Петербурге!")
    }

    override fun romanPizzaSale() {
        romanPizzaCount++
        println("Спасибо за покупку римской пиццы в Санкт-Петербурге!")
    }

    override fun sicilianPizzaSale() {
        sicilianPizzaCount++
        println("Спасибо за покупку сицилийской пиццы в Санкт-Петербурге!")
    }

    override fun tyroleanPizzaSale() {
        tyroleanPizzaCount++
        println("Спасибо за покупку тирольской пиццы в Санкт-Петербурге!")
    }
}
class PizzaKazan(
    neapolitanPizzaPrice: Double,
    romanPizzaPrice: Double,
    sicilianPizzaPrice: Double,
    tyroleanPizzaPrice: Double
) : PizzaCity(neapolitanPizzaPrice, romanPizzaPrice, sicilianPizzaPrice, tyroleanPizzaPrice),
    CheckPhoto, Drink, Sauce {

    override fun showCheckPhoto() {
        println("У вас есть фотография чека? (Скидка ${formatMoney(discountPerCheck)} руб.)")
        println("1. Да\n2. Нет")
        if (readInt("Ваш выбор: ", 1, 2) == 1) {
            checkPhotoShownCount++
            totalDiscountAmount += discountPerCheck
            println("Вам будет сделана скидка ${formatMoney(discountPerCheck)} рублей.")
        } else {
            checkPhotoDeclinedCount++
        }
    }

    override fun drinkSale(pizzaName: String) {
        println("Вы будете кофе? (Цена: ${formatMoney(coffeePrice)} руб.)")
        println("1. Да\n2. Нет")
        if (readInt("Ваш выбор: ", 1, 2) == 1) {
            coffeeSoldCount++
            totalCoffeeRevenue += coffeePrice
            coffeeByPizza[pizzaName] = coffeeByPizza.getOrDefault(pizzaName, 0) + 1
            println("С вас ${formatMoney(coffeePrice)} рублей за кофе.")
        } else {
            coffeeDeclinedCount++
        }
    }

    override fun sauceSale() {
        println("Желаете добавить соус к пицце?")
        println("1. Сырный соус (${formatMoney(cheeseSaucePrice)} руб.)")
        println("2. Соус Барбекю (${formatMoney(bbqSaucePrice)} руб.)")
        println("3. Без соуса")
        when (readInt("Ваш выбор: ", 1, 3)) {
            1 -> {
                cheeseSauceCount++
                println("Добавлен Сырный соус (${formatMoney(cheeseSaucePrice)} руб.).")
            }
            2 -> {
                bbqSauceCount++
                println("Добавлен соус Барбекю (${formatMoney(bbqSaucePrice)} руб.).")
            }
            3 -> {
                sauceDeclinedCount++
                println("Без соуса.")
            }
        }
    }

    override fun neapolitanPizzaSale() {
        neapolitanPizzaCount++
        println("Спасибо за покупку неаполитанской пиццы в Казани!")
    }

    override fun romanPizzaSale() {
        romanPizzaCount++
        println("Спасибо за покупку римской пиццы в Казани!")
    }

    override fun sicilianPizzaSale() {
        sicilianPizzaCount++
        println("Спасибо за покупку сицилийской пиццы в Казани!")
    }

    override fun tyroleanPizzaSale() {
        tyroleanPizzaCount++
        println("Спасибо за покупку тирольской пиццы в Казани!")
    }
}

fun main() {
    val pizzaPeter = PizzaPeter(175.0, 241.5, 167.5, 215.0)
    val pizzaMoscow = PizzaMoscow(215.0, 250.5, 180.5, 240.0)
    val pizzaKazan = PizzaKazan(190.0, 235.0, 175.0, 220.0)

    while (true) {
        println("\nДобрый день! Выберите город:")
        println("1. Москва")
        println("2. Санкт-Петербург")
        println("3. Казань")
        println("0. Выход из программы")

        val currentPizzaCity: PizzaCity = when (readInt("Ваш выбор: ", 0, 3)) {
            1 -> pizzaMoscow
            2 -> pizzaPeter
            3 -> pizzaKazan
            0 -> {
                println("Работа программы завершена.")
                return
            }
            else -> continue
        }

        println("\nВыберите пиццу:")
        println("1. Неаполитанская пицца")
        println("2. Римская пицца")
        println("3. Сицилийская пицца")
        println("4. Тирольская пицца")
        println("0. Показать статистику по выбранной пиццерии")

        val pizzaChoice = readInt("Ваш выбор: ", 0, 4)
        if (pizzaChoice == 0) {
            currentPizzaCity.showStatistics()
            continue
        }

        val selectedPizzaName = when (pizzaChoice) {
            1 -> {
                currentPizzaCity.neapolitanPizzaSale()
                "Неаполитанская пицца"
            }
            2 -> {
                currentPizzaCity.romanPizzaSale()
                "Римская пицца"
            }
            3 -> {
                currentPizzaCity.sicilianPizzaSale()
                "Сицилийская пицца"
            }
            4 -> {
                currentPizzaCity.tyroleanPizzaSale()
                "Тирольская пицца"
            }
            else -> ""
        }

        if (currentPizzaCity is CheckPhoto) {
            currentPizzaCity.showCheckPhoto()
        }
        if (currentPizzaCity is Drink) {
            currentPizzaCity.drinkSale(selectedPizzaName)
        }
        if (currentPizzaCity is Sauce) {
            currentPizzaCity.sauceSale()
        }
    }
}

fun readInt(prompt: String, min: Int, max: Int): Int {
    while (true) {
        print(prompt)
        val num = scanner.nextLine().trim().toIntOrNull()
        if (num != null && num in min..max) return num
        println("Ошибка! Введите целое число от $min до $max.")
    }
}
