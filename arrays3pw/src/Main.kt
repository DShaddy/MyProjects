import java.util.Scanner

val scanner = Scanner(System.`in`)

fun main() {
    while (true) {
        println("\n=== МЕНЮ ЗАДАЧ ===")
        println("1. Подсчет различных цифр в двумерном массиве")
        println("2. Проверка симметричности матрицы 5x5")
        println("3. Шифрование текста по таблице и ключевому слову")
        println("4. Пересечение двух массивов с учетом повторений")
        println("5. Группировка анаграмм (слов из одинаковых букв)")
        println("0. Выход")

        when (readInt("Выберите номер задачи (0-5): ", 0, 5)) {
            1 -> task1()
            2 -> task2()
            3 -> task3()
            4 -> task4()
            5 -> task5()
            0 -> {
                println("Программа завершена.")
                return
            }
        }
    }
}


fun readInt(prompt: String, min: Int = Int.MIN_VALUE, max: Int = Int.MAX_VALUE): Int {
    while (true) {
        print(prompt)
        val input = scanner.nextLine().trim()
        val number = input.toIntOrNull()
        if (number != null && number in min..max) {
            return number
        }
        println("Ошибка! Введите целое число в диапазоне от $min до $max.")
    }
}

fun readThreeDigitInt(prompt: String): Int {
    while (true) {
        print(prompt)
        val input = scanner.nextLine().trim()
        val number = input.toIntOrNull()
        if (number != null && kotlin.math.abs(number) in 100..999) {
            return number
        }
        println("Ошибка! Нужно ввести именно трехзначное число (от 100 до 999 или от -999 до -100).")
    }
}

fun readIntArray(prompt: String): IntArray {
    while (true) {
        print(prompt)
        val input = scanner.nextLine().trim()
        if (input.isEmpty()) {
            println("Ошибка! Ввод не может быть пустым.")
            continue
        }
        val parts = input.split("\\s+".toRegex())
        val result = IntArray(parts.size)
        var isValid = true

        for (i in parts.indices) {
            val num = parts[i].toIntOrNull()
            if (num == null) {
                println("Ошибка! '${parts[i]}' не является целым числом. Повторите ввод всего массива.")
                isValid = false
                break
            }
            result[i] = num
        }
        if (isValid) return result
    }
}

// --- ЗАДАЧА 1 ---
fun task1() {
    println("\n--- Задача 1 ---")
    val rows = readInt("Введите количество строк (от 1 до 20): ", 1, 20)
    val cols = readInt("Введите количество столбцов (от 1 до 20): ", 1, 20)

    val matrix = Array(rows) { IntArray(cols) }
    val uniqueDigits = mutableSetOf<Char>()

    for (i in 0 until rows) {
        for (j in 0 until cols) {
            val num = readThreeDigitInt("Элемент [${i + 1}][${j + 1}]: ")
            matrix[i][j] = num
            for (ch in kotlin.math.abs(num).toString()) {
                uniqueDigits.add(ch)
            }
        }
    }

    println("\nПолученный массив:")
    for (row in matrix) {
        println(row.joinToString("\t"))
    }
    println("В массиве использовано ${uniqueDigits.size} различных цифр.")
}

// --- ЗАДАЧА 2 ---
fun task2() {
    println("\n--- Задача 2 ---")
    val size = 5
    val matrix = Array(size) { IntArray(size) }

    println("Введите элементы матрицы 5x5 (по 5 целых чисел в каждой строке через пробел):")
    for (i in 0 until size) {
        while (true) {
            val row = readIntArray("Строка ${i + 1}: ")
            if (row.size == size) {
                matrix[i] = row
                break
            }
            println("Ошибка! В строке должно быть ровно $size чисел (сейчас ${row.size}).")
        }
    }

    var isSymmetric = true
    for (i in 0 until size) {
        for (j in i + 1 until size) {
            if (matrix[i][j] != matrix[j][i]) {
                isSymmetric = false
                break
            }
        }
        if (!isSymmetric) break
    }

    println("\nВведенная матрица:")
    for (row in matrix) {
        println(row.joinToString("\t"))
    }

    if (isSymmetric) {
        println("Результат: Массив СИММЕТРИЧЕН относительно главной диагонали.")
    } else {
        println("Результат: Массив НЕ симметричен относительно главной диагонали.")
    }
}

// --- ЗАДАЧА 3 ---
fun task3() {
    println("\n--- Задача 3 ---")
    // Массив алфавита согласно условию (индекс 0 соответствует номеру 1, индекс 32 -> номеру 33)
    val orderedAlphabet = arrayOfNulls<Char>(33)
    val rawMapping = listOf(
        'А' to 21, 'Б' to 13, 'В' to 4,  'Г' to 20, 'Д' to 22, 'Е' to 1,  'Ё' to 25,
        'Ж' to 12, 'З' to 24, 'И' to 14, 'Й' to 2,  'К' to 28, 'Л' to 9,  'М' to 23,
        'Н' to 3,  'О' to 29, 'П' to 6,  'Р' to 16, 'С' to 15, 'Т' to 11, 'У' to 26,
        'Ф' to 5,  'Х' to 30, 'Ц' to 27, 'Ч' to 8,  'Ш' to 18, 'Щ' to 10, 'Ь' to 33,
        'Ы' to 31, 'Ъ' to 32, 'Э' to 19, 'Ю' to 7,  'Я' to 17
    )

    val charToNumber = mutableMapOf<Char, Int>()
    for ((char, num) in rawMapping) {
        orderedAlphabet[num - 1] = char
        charToNumber[char] = num
    }
    val alphabetArray = orderedAlphabet.filterNotNull().toTypedArray()

    fun readRussianWord(prompt: String): String {
        while (true) {
            print(prompt)
            val input = scanner.nextLine().trim().uppercase()
            if (input.isEmpty()) {
                println("Ошибка! Строка не должна быть пустой.")
                continue
            }
            if (input.all { it in charToNumber }) {
                return input
            }
            println("Ошибка! Допускаются только буквы русского алфавита без пробелов и знаков препинания.")
        }
    }

    val key = readRussianWord("Введите ключевое слово (например, ПОЛЕ): ")
    val text = readRussianWord("Введите исходный текст (например, СООБЩЕНИЕ): ")

    val encrypted = StringBuilder()
    for (i in text.indices) {
        val textChar = text[i]
        val keyChar = key[i % key.length]

        val currentIndex = alphabetArray.indexOf(textChar) // Индекс от 0 до 32
        val shift = charToNumber[keyChar]!! // Сдвиг от 1 до 33

        // Закольцованный сдвиг по массиву длиной 33
        val newIndex = (currentIndex + shift) % 33
        encrypted.append(alphabetArray[newIndex])
    }

    println("Зашифрованный текст: $encrypted")
}

// --- ЗАДАЧА 4 ---
fun task4() {
    println("\n--- Задача 4 ---")
    val array1 = readIntArray("Введите первый массив целых чисел через пробел: ")
    val array2 = readIntArray("Введите второй массив целых чисел через пробел: ")

    val countMap = mutableMapOf<Int, Int>()
    for (num in array1) {
        countMap[num] = countMap.getOrDefault(num, 0) + 1
    }

    val intersection = mutableListOf<Int>()
    for (num in array2) {
        val count = countMap.getOrDefault(num, 0)
        if (count > 0) {
            intersection.add(num)
            countMap[num] = count - 1
        }
    }

    intersection.sort()
    println("Пересечение массивов: $intersection")
}

// --- ЗАДАЧА 5 ---
fun task5() {
    println("\n--- Задача 5 ---")
    var words: List<String>
    while (true) {
        print("Введите слова через пробел (например: eat tea tan ate nat bat): ")
        val input = scanner.nextLine().trim()
        if (input.isEmpty()) {
            println("Ошибка! Введите хотя бы одно слово.")
            continue
        }
        words = input.split("\\s+".toRegex())
        if (words.all { word -> word.all { it.isLetter() } }) {
            break
        }
        println("Ошибка! Слова должны состоять только из букв.")
    }

    val groups = words.groupBy { word ->
        word.lowercase().toCharArray().sorted().joinToString("")
    }

    println("\nГруппы слов из одинаковых букв:")
    for ((_, group) in groups) {
        println(group.joinToString(", ") { "\"$it\"" })
    }
}