import java.util.Locale
import java.util.Scanner
import kotlin.math.max

val scanner = Scanner(System.`in`)

data class Product(
    val name: String,
    val price: Double
)

data class PromoCode(
    val name: String,
    val discountPercent: Int
)

class Cart {
    val products: MutableList<Product> = mutableListOf()

    val totalCost: Double
        get() = products.sumOf { it.price }

    val sumDiscountPercent: Int
        get() = when {
            totalCost < 5000.0 -> 0
            totalCost < 15000.0 -> 5
            totalCost <= 50000.0 -> 10
            else -> 15
        }

    var finalDiscountPercent: Int = 0
        private set

    var promoDiscount: Int = 0
        set(value) {
            field = value
            finalDiscountPercent = max(sumDiscountPercent, value)
        }

    val activeDiscountPercent: Int
        get() = if (finalDiscountPercent > 0) finalDiscountPercent else sumDiscountPercent

    val discountAmount: Double
        get() = totalCost * activeDiscountPercent / 100.0

    val finalPrice: Double
        get() = totalCost - discountAmount

    fun addProduct(product: Product, quantity: Int) {
        repeat(quantity) {
            products.add(product)
        }
    }

    fun removeProduct(product: Product, quantityToRemove: Int): Int {
        var removed = 0
        val iterator = products.iterator()
        while (iterator.hasNext() && removed < quantityToRemove) {
            if (iterator.next() == product) {
                iterator.remove()
                removed++
            }
        }
        return removed
    }

    fun getQuantity(product: Product): Int {
        return products.count { it == product }
    }

    fun isEmpty(): Boolean = products.isEmpty()
}

val STORE_CATALOG = listOf(
    Product("Беспроводная мышь Logitech", 2000.0),
    Product("Механическая клавиатура", 3500.0),
    Product("Игровой монитор 27\"", 20000.0),
    Product("Игровой ноутбук ASUS ROG", 85000.0),
    Product("Наушники Sony WH-1000XM5", 28000.0),
    Product("Веб-камера FullHD", 4200.0),
    Product("Микрофон студийный USB", 6500.0),
    Product("Внешний SSD 1 ТБ", 8900.0),
    Product("Флеш-накопитель 128 ГБ", 1200.0),
    Product("Wi-Fi роутер гигабитный", 4800.0),
    Product("Смартфон Samsung Galaxy", 45000.0),
    Product("Умные часы", 14500.0),
    Product("Планшет 11\"", 32000.0),
    Product("Портативная колонка JBL", 7500.0),
    Product("Зарядное устройство GaN 65W", 2900.0),
    Product("Коврик для мыши XL", 1100.0)
)

fun generateSessionPromoCodes(): List<PromoCode> {
    val promoNames = listOf("PROMO1", "PROMO2", "PROMO3", "PROMO4", "PROMO5")
    val discounts = listOf(5, 10, 15, 20, 25).shuffled()
    return promoNames.mapIndexed { index, name ->
        PromoCode(name, discounts[index])
    }
}

fun main() {
    val cart = Cart()
    val sessionPromoCodes = generateSessionPromoCodes()

    println("=== ДОБРО ПОЖАЛОВАТЬ В МАГАЗИН ЭЛЕКТРОНИКИ ===")

    while (true) {
        printCatalog()
        printMenu()

        when (readInt("Выберите действие (1-3): ", 1, 3)) {
            1 -> {
                handleAddProduct(cart)
                printCartSummary(cart, isFinal = false)
            }
            2 -> {
                if (cart.isEmpty()) {
                    println("\nКорзина пуста. Удалять нечего.")
                } else {
                    handleRemoveProduct(cart)
                    printCartSummary(cart, isFinal = false)
                }
            }
            3 -> {
                if (!cart.isEmpty()) {
                    handlePromoCodeSelection(cart, sessionPromoCodes)
                } else {
                    cart.promoDiscount = 0
                }

                println("\n=======================================================")
                println("ПОКУПКА ЗАВЕРШЕНА. ИТОГОВЫЙ ЧЕК:")
                printCartSummary(cart, isFinal = true)
                println("Спасибо за покупку! До свидания!")
                break
            }
        }
    }
}

fun handlePromoCodeSelection(cart: Cart, promoCodes: List<PromoCode>) {
    println("\n--- ВЫБОР ПРОМОКОДА ---")
    println("Вам доступен один из секретных промокодов (проценты скрыты):")
    promoCodes.forEachIndexed { index, promo ->
        println("${index + 1}. ${promo.name}")
    }
    println("0. Отказаться от использования промокода")

    val choice = readInt("Введите номер промокода (1-${promoCodes.size}) или 0 для отказа: ", 0, promoCodes.size)

    if (choice == 0) {
        println("Вы отказались от промокода.")
        cart.promoDiscount = 0
    } else {
        val selectedPromo = promoCodes[choice - 1]
        val sumDiscountBefore = cart.sumDiscountPercent
        cart.promoDiscount = selectedPromo.discountPercent

        println("\nВы выбрали промокод «${selectedPromo.name}» — его номинал: ${selectedPromo.discountPercent}%.")
        println("Ваша скидка от суммы покупки составляла: $sumDiscountBefore%.")
        if (selectedPromo.discountPercent > sumDiscountBefore) {
            println("Применена скидка по промокоду как наибольшая: ${cart.finalDiscountPercent}%!")
        } else if (selectedPromo.discountPercent < sumDiscountBefore) {
            println("Скидка от суммы покупки оказалась выше. Сохранена наибольшая скидка: ${cart.finalDiscountPercent}%!")
        } else {
            println("Скидки совпали! Итоговая скидка: ${cart.finalDiscountPercent}%.")
        }
    }
}

fun printCatalog() {
    println("\n--- КАТАЛОГ ТОВАРОВ ---")
    STORE_CATALOG.forEachIndexed { index, product ->
        println(String.format(Locale.US, "%2d. %-30s — %.2f руб.", index + 1, product.name, product.price))
    }
}

fun printMenu() {
    println("\n--- МЕНЮ ДЕЙСТВИЙ ---")
    println("1. Добавить товар в корзину")
    println("2. Удалить товар из корзины")
    println("3. Закончить покупку")
}

fun handleAddProduct(cart: Cart) {
    while (true) {
        print("\nВведите номер товара и количество через пробел (например: 1 2): ")
        val parts = scanner.nextLine().trim().split("\\s+".toRegex())

        if (parts.size != 2) {
            println("Ошибка! Укажите ровно два числа через пробел: [номер товара] [количество].")
            continue
        }

        val itemNumber = parts[0].toIntOrNull()
        val quantity = parts[1].toIntOrNull()

        if (itemNumber == null || itemNumber !in 1..STORE_CATALOG.size) {
            println("Ошибка! Номер товара должен быть от 1 до ${STORE_CATALOG.size}.")
            continue
        }
        if (quantity == null || quantity <= 0) {
            println("Ошибка! Количество должно быть положительным целым числом.")
            continue
        }

        val selectedProduct = STORE_CATALOG[itemNumber - 1]
        cart.addProduct(selectedProduct, quantity)
        println("В корзину добавлено: «${selectedProduct.name}» ($quantity шт.).")
        break
    }
}

fun handleRemoveProduct(cart: Cart) {
    println("\nТекущие позиции в корзине (номера соответствуют каталогу):")
    STORE_CATALOG.forEachIndexed { index, product ->
        val qty = cart.getQuantity(product)
        if (qty > 0) {
            println("  №${index + 1}. ${product.name} — в корзине: $qty шт.")
        }
    }

    while (true) {
        print("\nВведите номер позиции из каталога и количество для удаления через пробел (например: 1 1): ")
        val parts = scanner.nextLine().trim().split("\\s+".toRegex())

        if (parts.size != 2) {
            println("Ошибка! Введите два числа через пробел: [номер позиции] [количество].")
            continue
        }

        val itemNumber = parts[0].toIntOrNull()
        val qtyToRemove = parts[1].toIntOrNull()

        if (itemNumber == null || itemNumber !in 1..STORE_CATALOG.size) {
            println("Ошибка! Некорректный номер товара.")
            continue
        }

        val product = STORE_CATALOG[itemNumber - 1]
        val currentQty = cart.getQuantity(product)

        if (currentQty == 0) {
            println("Ошибка! Товара «${product.name}» нет в вашей корзине.")
            continue
        }
        if (qtyToRemove == null || qtyToRemove <= 0) {
            println("Ошибка! Количество для удаления должно быть больше 0.")
            continue
        }
        if (qtyToRemove > currentQty) {
            println("Ошибка! В корзине только $currentQty шт. этого товара. Нельзя удалить $qtyToRemove шт.")
            continue
        }

        cart.removeProduct(product, qtyToRemove)
        println("Удалено из корзины: «${product.name}» ($qtyToRemove шт.).")
        break
    }
}

fun printCartSummary(cart: Cart, isFinal: Boolean) {
    println("\n--- СОСТОЯНИЕ КОРЗИНЫ ---")
    if (cart.isEmpty()) {
        println("Корзина пуста.")
        println("Общая сумма: 0.00 руб. | Скидка: 0% | Итого к оплате: 0.00 руб.")
        return
    }

    val discount = cart.activeDiscountPercent
    var uniquePositionsCount = 0

    STORE_CATALOG.forEachIndexed { index, product ->
        val qty = cart.getQuantity(product)
        if (qty > 0) {
            uniquePositionsCount++
            val priceWithoutDiscount = product.price * qty
            val priceWithDiscount = priceWithoutDiscount * (100 - discount) / 100.0

            println(
                String.format(
                    Locale.US,
                    "[№%d] %s (%d шт.) — цена без скидки: %.2f руб. — скидка: %d%% — цена со скидкой: %.2f руб.",
                    index + 1,
                    product.name,
                    qty,
                    priceWithoutDiscount,
                    discount,
                    priceWithDiscount
                )
            )
        }
    }

    println("-------------------------------------------------------")
    if (isFinal) {
        println("Количество уникальных позиций в заказе: $uniquePositionsCount (всего единиц товара: ${cart.products.size})")
    }
    println(String.format(Locale.US, "Общая сумма без скидки: %.2f руб.", cart.totalCost))
    println(String.format(Locale.US, "Конечный процент скидки: %d%% (Сумма скидки: %.2f руб.)", discount, cart.discountAmount))
    println(String.format(Locale.US, "Итоговый результат к оплате: %.2f руб.", cart.finalPrice))
}

fun readInt(prompt: String, min: Int, max: Int): Int {
    while (true) {
        print(prompt)
        val num = scanner.nextLine().trim().toIntOrNull()
        if (num != null && num in min..max) return num
        println("Ошибка! Введите целое число от $min до $max.")
    }
}

