import java.util.Scanner
import kotlin.random.Random

val scanner = Scanner(System.`in`)


val PORTA_ALPHABET = listOf(
    "А", "Б", "В", "Г", "Д", "Е", "Ж", "З", "И", "К",
    "Л", "М", "Н", "О", "П", "Р", "С", "Т", "У", "Ф",
    "Х", "Ц", "Ч", "Ш", "Щ", "Ъ", "Ы", "Ь", "Э", "Ю", "Я"
)

fun main() {
    while (true) {
        println("\n=== ГЛАВНОЕ МЕНЮ ===")
        println("1. Игра «Камень-Ножницы-Бумага»")
        println("2. Биграммный шифр Порты (шифрование и расшифровка)")
        println("0. Выход")

        when (readInt("Выберите пункт (0-2): ", 0, 2)) {
            1 -> playRockPaperScissors()
            2 -> runPortaCipher()
            0 -> {
                println("Выход из программы.")
                return
            }
        }
    }
}

fun readInt(prompt: String, min: Int, max: Int): Int {
    while (true) {
        print(prompt)
        val input = scanner.nextLine().trim()
        val num = input.toIntOrNull()
        if (num != null && num in min..max) {
            return num
        }
        println("Ошибка! Введите целое число от $min до $max.")
    }
}

// ==========================================
// ЗАДАЧА 1: КАМЕНЬ-НОЖНИЦЫ-БУМАГА
// ==========================================
fun playRockPaperScissors() {
    println("\n--- Игра «Камень-Ножницы-Бумага» ---")
    val choices = mapOf(1 to "Камень", 2 to "Ножницы", 3 to "Бумага")

    while (true) {
        println("\nСделайте ваш выбор: 1 - Камень, 2 - Ножницы, 3 - Бумага")
        val playerChoice = readInt("Ваш ход (1-3): ", 1, 3)
        val computerChoice = Random.nextInt(1, 4)

        println("Вы выбрали: ${choices[playerChoice]}")
        println("Компьютер выбрал: ${choices[computerChoice]}")

        if (playerChoice == computerChoice) {
            println("Ничья! Оба игрока выбрали «${choices[playerChoice]}». Игра переигрывается...")
            continue
        }

        val playerWins = when {
            playerChoice == 1 && computerChoice == 2 -> {
                println("Победа! Камень затупляет или ломает ножницы.")
                true
            }
            playerChoice == 2 && computerChoice == 3 -> {
                println("Победа! Ножницы разрезают бумагу.")
                true
            }
            playerChoice == 3 && computerChoice == 1 -> {
                println("Победа! Бумага обёртывает камень.")
                true
            }
            else -> {
                val reason = when {
                    computerChoice == 1 && playerChoice == 2 -> "Камень затупляет или ломает ножницы."
                    computerChoice == 2 && playerChoice == 3 -> "Ножницы разрезают бумагу."
                    else -> "Бумага обёртывает камень."
                }
                println("Вы проиграли! $reason")
                false
            }
        }
        break
    }
}

// ==========================================
// ЗАДАЧА 2: БИГРАММНЫЙ ШИФР ПОРТЫ
// ==========================================
fun normalizeChar(ch: Char): String? {
    return when (val up = ch.uppercaseChar()) {
        'Ё' -> "Е"
        'Й' -> "И"
        else -> if (up.toString() in PORTA_ALPHABET) up.toString() else null
    }
}

fun generatePortaTable(isRandom: Boolean): Array<Array<String>> {
    val size = PORTA_ALPHABET.size // 31
    val numbers: List<Int> = if (isRandom) {
        (1..999).shuffled().take(size * size)
    } else {
        (1..(size * size)).toList()
    }

    var index = 0
    return Array(size) {
        Array(size) {
            String.format("%03d", numbers[index++])
        }
    }
}

fun printPortaTable(table: Array<Array<String>>) {
    println("\nШифровальная таблица Порты:")
    print("    ")
    for (colChar in PORTA_ALPHABET) {
        val header = when (colChar) {
            "Е" -> "Е(Ё)"
            "И" -> "И(Й)"
            else -> " $colChar  "
        }
        print(header.padEnd(5))
    }
    println()

    for (r in PORTA_ALPHABET.indices) {
        val rowHeader = when (PORTA_ALPHABET[r]) {
            "Е" -> "Е(Ё)"
            "И" -> "И(Й)"
            else -> " ${PORTA_ALPHABET[r]}  "
        }
        print(rowHeader.padEnd(5))
        for (c in PORTA_ALPHABET.indices) {
            print("${table[r][c]}  ")
        }
        println()
    }
}

fun readValidRussianText(prompt: String, allowEmpty: Boolean = false): String {
    while (true) {
        print(prompt)
        val raw = scanner.nextLine().trim()
        if (raw.isEmpty() && !allowEmpty) {
            println("Ошибка! Текст не должен быть пустым.")
            continue
        }
        val normalized = StringBuilder()
        var hasInvalid = false
        for (ch in raw) {
            if (ch.isWhitespace()) continue
            val norm = normalizeChar(ch)
            if (norm == null) {
                println("Ошибка! Символ '$ch' не входит в русский алфавит таблицы.")
                hasInvalid = true
                break
            }
            normalized.append(norm)
        }
        if (!hasInvalid && normalized.isNotEmpty()) {
            return normalized.toString()
        }
    }
}

fun readFillerChar(): String {
    while (true) {
        print("Введите вспомогательный символ (одну русскую букву, например, Х или Ъ): ")
        val input = scanner.nextLine().trim()
        if (input.length == 1) {
            val norm = normalizeChar(input[0])
            if (norm != null) return norm
        }
        println("Ошибка! Нужно ввести ровно одну букву русского алфавита.")
    }
}

fun runPortaCipher() {
    println("\n--- Биграммный шифр Порты ---")
    println("Выберите режим работы:")
    println("1. Зашифровать сообщение")
    println("2. Расшифровать сообщение")
    val mode = readInt("Ваш выбор (1-2): ", 1, 2)

    println("\nКакую таблицу использовать?")
    println("1. Типовая таблица (001..961 по порядку)")
    println("2. Случайная таблица (уникальные числа от 001 до 999)")
    val tableChoice = readInt("Ваш выбор (1-2): ", 1, 2)

    val table = generatePortaTable(isRandom = (tableChoice == 2))

    if (mode == 1) {

        val rawText = readValidRussianText("Введите исходное сообщение: ")
        val filler = readFillerChar()

        val preparedText = if (rawText.length % 2 != 0) rawText + filler else rawText
        val bigrams = preparedText.chunked(2)
        val encryptedGroups = mutableListOf<String>()

        for (pair in bigrams) {
            val rowIdx = PORTA_ALPHABET.indexOf(pair[0].toString())
            val colIdx = PORTA_ALPHABET.indexOf(pair[1].toString())
            encryptedGroups.add(table[rowIdx][colIdx])
        }


        val formattedBigrams = bigrams.joinToString(" ") { "$it " }
        val formattedCipher = encryptedGroups.joinToString(" ")

        println("\nРезультат шифрования:")
        println("Исходный текст (биграммы):  $formattedBigrams")
        println("Зашифрованное сообщение:    $formattedCipher")

        printPortaTable(table)

    } else {


        if (tableChoice == 2) {
            println("Внимание: при генерации новой случайной таблицы расшифровка текста из другого сеанса не совпадёт с оригиналом.")
            printPortaTable(table)
        }

        val reverseMap = mutableMapOf<String, String>()
        for (r in PORTA_ALPHABET.indices) {
            for (c in PORTA_ALPHABET.indices) {
                reverseMap[table[r][c]] = PORTA_ALPHABET[r] + PORTA_ALPHABET[c]
            }
        }

        var cipherGroups: List<String>
        while (true) {
            print("\nВведите зашифрованное сообщение (группы из 3 цифр через пробел, например: 015 342): ")
            val input = scanner.nextLine().trim()
            if (input.isEmpty()) {
                println("Ошибка! Ввод не может быть пустым.")
                continue
            }
            val parts = input.split("\\s+".toRegex())
            if (parts.all { it.length == 3 && it.all { ch -> ch.isDigit() } && it in reverseMap }) {
                cipherGroups = parts
                break
            }
            println("Ошибка! Все группы должны состоять из 3 цифр и присутствовать в текущей таблице.")
        }

        val decryptedBigrams = cipherGroups.map { reverseMap[it]!! }
        println("\nРезультат расшифровки:")
        println("Шифротекст:          ${cipherGroups.joinToString(" ")}")
        println("Расшифровка (пары):  ${decryptedBigrams.joinToString(" ") { "$it " }}")
        println("Слитный текст:       ${decryptedBigrams.joinToString("")}")
    }
}