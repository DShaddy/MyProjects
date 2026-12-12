import java.util.Scanner

val scanner = Scanner(System.`in`)

fun main() {
    while (true) {
        println("\n=== МЕНЮ ЗАДАЧ ПО ОБРАБОТКЕ СЛОВ ===")
        println("1. Поиск палиндромных пар")
        println("2. Анализ цепочек слов (игра в слова)")
        println("3. Кодирование слов по шаблонам")
        println("4. Поиск максимального пересечения букв")
        println("5. Разбиение слов на слоги по упрощенным правилам")
        println("0. Выход")

        when (readInt("Выберите номер задачи (0-5): ", 0, 5)) {
            1 -> task1PalindromePairs()
            2 -> task2WordChains()
            3 -> task3WordPatterns()
            4 -> task4MaxLetterIntersection()
            5 -> task5SyllableDivision()
            0 -> {
                println("Программа завершена.")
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

fun readWordList(prompt: String, minWords: Int = 1): List<String> {
    while (true) {
        print(prompt)
        val input = scanner.nextLine().trim()
        if (input.isEmpty()) {
            println("Ошибка! Ввод не может быть пустым.")
            continue
        }

        val cleaned = input.replace("\"", "").replace(",", " ").trim()
        val words = cleaned.split("\\s+".toRegex()).filter { it.isNotEmpty() }

        if (words.size < minWords) {
            println("Ошибка! Нужно ввести минимум $minWords слов(а).")
            continue
        }
        if (words.all { word -> word.all { it.isLetter() } }) {
            return words
        }
        println("Ошибка! Слова должны состоять только из букв (без цифр и спецсимволов).")
    }
}

// ==========================================
// ЗАДАЧА 1: ПОИСК ПАЛИНДРОМНЫХ ПАР
// ==========================================
fun task1PalindromePairs() {
    println("\n--- Задача 1: Поиск палиндромных пар ---")
    val words = readWordList("Введите слова через пробел (например: кот ток лес сел мир): ", 2)

    val foundPairs = mutableListOf<String>()

    for (i in words.indices) {
        for (j in words.indices) {
            if (i == j) continue
            val combined = (words[i] + words[j]).lowercase()
            if (combined == combined.reversed()) {
                foundPairs.add("\"${words[i]}\", \"${words[j]}\" → \"${words[i]}${words[j]}\"")
            }
        }
    }

    println("\nРезультат:")
    if (foundPairs.isEmpty()) {
        println("Палиндромных пар не найдено.")
    } else {
        foundPairs.forEach { println(it) }
    }
}

// ==========================================
// ЗАДАЧА 2: АНАЛИЗ ЦЕПОЧЕК СЛОВ
// ==========================================
fun task2WordChains() {
    println("\n--- Задача 2: Анализ цепочек слов ---")
    val words = readWordList("Введите слова через пробел (например: кот торт рот ток): ", 2)

    val allChains = mutableListOf<List<String>>()
    val used = BooleanArray(words.size)

    fun dfs(currentChain: MutableList<String>) {
        if (currentChain.size >= 2) {
            allChains.add(currentChain.toList())
        }
        val lastChar = currentChain.last().lowercase().last()

        for (i in words.indices) {
            if (!used[i]) {
                val firstChar = words[i].lowercase().first()
                if (firstChar == lastChar) {
                    used[i] = true
                    currentChain.add(words[i])
                    dfs(currentChain)
                    currentChain.removeAt(currentChain.lastIndex)
                    used[i] = false
                }
            }
        }
    }

    for (i in words.indices) {
        used[i] = true
        dfs(mutableListOf(words[i]))
        used[i] = false
    }

    val maximalChains = allChains.filter { chain ->
        allChains.none { other ->
            other.size > chain.size && other.subList(0, chain.size) == chain
        }
    }.distinct()

    println("\nПостроенные цепочки слов:")
    if (maximalChains.isEmpty()) {
        println("Не удалось построить ни одной цепочки.")
    } else {
        println(maximalChains.joinToString(", ", prefix = "[", postfix = "]") { chain ->
            chain.joinToString(", ", prefix = "[", postfix = "]") { "\"$it\"" }
        })
    }
}

// ==========================================
// ЗАДАЧА 3: КОДИРОВАНИЕ СЛОВ ПО ШАБЛОНАМ
// ==========================================
fun task3WordPatterns() {
    println("\n--- Задача 3: Кодирование слов по шаблонам ---")
    val words = readWordList("Введите слова через пробел (например: программа алгоритм): ", 1)

    println("\nРезультат кодирования:")
    for (word in words) {
        val charToIndex = mutableMapOf<Char, Int>()
        val pattern = StringBuilder()
        var nextCode = 0

        for (ch in word.lowercase()) {
            val code = charToIndex.getOrPut(ch) { nextCode++ }
            pattern.append(code)
        }
        println("\"$word\" → \"$pattern\"")
    }
}

// ==========================================
// ЗАДАЧА 4: МАКСИМАЛЬНОЕ ПЕРЕСЕЧЕНИЕ БУКВ
// ==========================================
fun task4MaxLetterIntersection() {
    println("\n--- Задача 4: Поиск максимального пересечения букв ---")
    val words = readWordList("Введите слова через пробел (например: программа грамм экран): ", 2)

    var bestPair: Pair<String, String>? = null
    var maxCommonLetters = emptyList<Char>()

    for (i in words.indices) {
        for (j in i + 1 until words.size) {
            val common = getCommonLetters(words[i], words[j])
            if (common.size > maxCommonLetters.size || bestPair == null) {
                maxCommonLetters = common
                bestPair = words[i] to words[j]
            }
        }
    }

    println("\nРезультат:")
    if (bestPair != null) {
        val lettersFormatted = maxCommonLetters.joinToString(", ") { "\"$it\"" }
        println("Пара слов: (\"${bestPair.first}\", \"${bestPair.second}\")")
        println("Количество общих букв: ${maxCommonLetters.size}")
        println("Общие буквы: [$lettersFormatted]")
    }
}

fun getCommonLetters(word1: String, word2: String): List<Char> {
    val freqMap = mutableMapOf<Char, Int>()
    for (ch in word1.lowercase()) {
        freqMap[ch] = freqMap.getOrDefault(ch, 0) + 1
    }
    val result = mutableListOf<Char>()
    for (ch in word2.lowercase()) {
        val count = freqMap.getOrDefault(ch, 0)
        if (count > 0) {
            result.add(ch)
            freqMap[ch] = count - 1
        }
    }
    return result
}

// ==========================================
// ЗАДАЧА 5: РАЗБИЕНИЕ НА СЛОГИ ПО ПРАВИЛАМ
// ==========================================
fun task5SyllableDivision() {
    println("\n--- Задача 5: Разбиение на слоги ---")
    val vowels = setOf('а', 'е', 'ё', 'и', 'о', 'у', 'ы', 'э', 'ю', 'я')
    val words = readWordList("Введите русские слова через пробел (например: молоко программа экран): ", 1)

    println("\nРезультат разбиения на слоги:")
    for (word in words) {
        val lower = word.lowercase()
        val vowelCount = lower.count { it in vowels }


        if (vowelCount <= 1) {
            println("$word → $word")
            continue
        }

        val syllables = mutableListOf<String>()
        val current = StringBuilder()
        var remainingVowels = vowelCount

        for (i in lower.indices) {
            val ch = word[i]
            val isVowel = lower[i] in vowels
            current.append(ch)

            if (isVowel) {
                remainingVowels--

                if (remainingVowels > 0) {

                    syllables.add(current.toString())
                    current.clear()
                }
            }
        }
        
        if (current.isNotEmpty()) {
            if (syllables.isNotEmpty() && current.none { it.lowercaseChar() in vowels }) {
                val last = syllables.removeAt(syllables.lastIndex)
                syllables.add(last + current.toString())
            } else {
                syllables.add(current.toString())
            }
        }

        println("$word → ${syllables.joinToString("-")}")
    }
}