# Puzzle Module — AoC Solution Framework

Новый фреймворк для решения задач Advent of Code. Заменяет устаревший `runner.SomeDay`.

## Быстрый старт

### Структура решения

```kotlin
package year2024.day01

import puzzle.core.*
import puzzle.runner.DayRunner

object Day01 : Day<List<Pair<Int, Int>>>(2024, 1, "Historian Hysteria") {
    
    // Ожидаемые результаты для реальных данных (опционально)
    override val expected = ExpectedResult(1151792, 21790168)
    
    // Тесты с sample input (опционально)
    override val tests = listOf(
        Test(
            "Official sample",
            """
            3   4
            4   3
            2   5
            1   3
            3   9
            3   3
            """.trimIndent(),
            expectedPart1 = 11,
            expectedPart2 = 31
        )
    )
    
    override fun parse(raw: String) = raw.parse<List<Pair<Int, Int>>>()
    override fun part1(input: List<Pair<Int, Int>>): Any? = TODO()
    override fun part2(input: List<Pair<Int, Int>>): Any? = TODO()
}

fun main() = DayRunner.runAndPrint(Day01)
```

### Запуск одного дня

```kotlin
fun main() = DayRunner.runAndPrint(Day01)
```

Вывод:
```
Year 2024 Day 01 : Historian Hysteria

  === TEST: Official sample ===
  [V] Part 1: [ 12ms | <1MB ]
  [V] Part 2: [ 8ms | <1MB ]

=== Running on Real Data ===
Year 2024 Day 01 : Historian Hysteria
  Parse : [ 45ms | 2.34MB ]
  [V] Part 1: [ 23ms | 1.12MB ]
          -> 1151792
  [V] Part 2: [ 15ms | 1.45MB ]
          -> 21790168
```

### Запуск всех дней за год

```kotlin
package year2024

import puzzle.core.Day
import puzzle.runner.YearRunner

object Year2024 {
    val days: List<Day<*>> = listOf(
        Day01, Day02, Day03, /* ... */ Day25
    )
}

fun main() = YearRunner.run(2024, Year2024.days)
```

Вывод (таблица):
```
*** Advent of Code 2024 - Tests summary ***
Solutions : 25
Tests     : 50/50 passed
Status    : [V] All tests passed

================================================================================

*** Advent of Code 2024 - Real data runs ***

| Day | Alt | Title                  | Correct | Total Time | Memory Used | Part1 Result | Part2 Result |
|-----|-----|------------------------|---------|------------|-------------|--------------|--------------|
| 01  |     | Historian Hysteria     | [V]     | 38ms       | 2.57MB      | 1151792      | 21790168     |
| 06  |     | Guard Gallivant        | [V]     | 4.21s      | 156.78MB    | 4580         | 1480         |
| 06  | alt | Guard Gallivant        | [V]     | 3.95s      | 142.33MB    | 4580         | 1480         |
```

## Альтернативные решения

Для дня можно создать несколько решений, используя параметр `alt`:

```kotlin
// Основное решение
object Day06 : Day<Board>(2024, 6, "Guard Gallivant") {
    override fun parse(raw: String): Board = raw.asBoard()
    override fun part1(input: Board): Any? = ...
    override fun part2(input: Board): Any? = ...
}

// Альтернативное решение
object Day06Alt : Day<Board>(2024, 6, "Guard Gallivant", alt = "alt") {
    override fun parse(raw: String): Board = raw.asBoard()
    override fun part1(input: Board): Any? = ...
    override fun part2(input: Board): Any? = ...
}
```

## Парсинг входа

Парсинг — в `parse(raw)`, не в частях. Раннер вызывает его один раз на каждый кусок текста.

Дефолт: `raw.parse<I>()` (`Parse.of<I>()`). Для `@Fmt` / `Board` / `List<Int>` override не нужен.

```kotlin
object Day05 : DayOf2024<Day05Input>(5, "Print Queue") {
    override fun part1(input: Day05Input) = ...
    override fun part2(input: Day05Input) = ...
}
```

Кастомный парсер — переопределить `parse`. `Day<String>` — **не** весь файл (`parse<String>()` это слово); пиши `parse = { it }`.

См. `parser/README.md` и `grid/README.md`.

## Статусы результатов

| Статус | Символ | Цвет | Описание |
|--------|--------|------|----------|
| `VERIFIED` | `[V]` | 🟢 Зелёный | Результат совпадает с ожидаемым |
| `FAILED` | `[X]` | 🔴 Красный | Результат не совпадает |
| `UNSOLVED` | `[?]` | ⚪ Серый | Часть не решена (вернул `null`) |
| `ERROR` | `[!]` | 🔴 Красный | Ошибка выполнения (таймаут, исключение) |

## Цветовая градация времени и памяти

### Время
| Диапазон | Цвет |
|----------|------|
| < 100мс | 🟢 Зелёный |
| 100мс – 1с | ⚪ Серый |
| 1с – 10с | 🟡 Жёлтый |
| > 10с |  Красный |

### Память
| Диапазон | Цвет |
|----------|------|
| < 10МБ |  Зелёный |
| 10МБ – 100МБ | ⚪ Серый |
| 100МБ – 500МБ | 🟡 Жёлтый |
| > 500МБ | 🔴 Красный |

## Типы ошибок

```kotlin
sealed interface SolError {
    data class Timeout(val ms: Long) : SolError
    data class RuntimeError(val exception: Throwable) : SolError
}
```

Ошибки отображаются в выводе:
```
[!] Part 1: [ 30.00s | <1MB ]
        error: Timeout after 30.00s
```

## Конфигурация

Путь к входным файлам определяется автоматически на основе ОС:

- **Linux:** `~/Devs/AoC/AoCInput/{year}/day{NN}.txt`
- **Windows:** `d:/YandexDisk/Devs/AoC/AoCInput/{year}/day{NN}.txt`

Для переопределения пути создайте `FileLoader` с custom root:

```kotlin
val loader = FileLoader("/custom/path/to/AoC")
```

## Миграция с SomeDay

**Было (SomeDay):**
```kotlin
object Day01 : DayOf2024(1, "Historian Hysteria") {
    private val inputs = data.allInts().chunked(2) { it.takePair }.unzip()
    
    override fun first(): Any? { ... }
    override fun second(): Any? { ... }
}

fun main() = SomeDay.mainify(Day01)
```

**Стало (Day):**
```kotlin
object Day01 : Day<List<Pair<Int, Int>>>(2024, 1, "Historian Hysteria") {
    override val expected = ExpectedResult(1151792, 21790168)
    
    override val tests = listOf(
        Test("Sample", sampleInput, 11, 31)
    )
    
    override fun parse(raw: String) = raw.parse<List<Pair<Int, Int>>>()
    override fun part1(input: List<Pair<Int, Int>>): Any? { ... }
    override fun part2(input: List<Pair<Int, Int>>): Any? { ... }
}

fun main() = DayRunner.runAndPrint(Day01)
```

### Ключевые изменения

1. `DayOf2024(day, title)` → `Day<I>(year, day, title)`
2. `first()` / `second()` → `parse` + `part1(input)` / `part2(input)`
3. `data` → `parse(raw)` один раз, части получают `I`
4. `SomeDay.mainify()` → `DayRunner.runAndPrint()`
5. Добавлены `expected` и `tests` для автоматической проверки

## Структура модуля

```
puzzle/
├── core/
│   ├── Day.kt              # Базовый класс решения
│   ├── Result.kt           # ExpectedResult, Test, PartResult, RunResult
│   └── Status.kt           # enum Status, SolError
├── util/
│   ├── Measurement.kt      # Измерение времени/памяти
│   └── Formatting.kt       # Форматирование и цветовая градация
├── loader/
│   └── FileLoader.kt       # Загрузка входных данных
├── output/
│   └── OutputFormatter.kt  # Цветной вывод результатов
── runner/
    ├── DayRunner.kt        # Запуск одного дня
    └── YearRunner.kt       # Запуск всех дней за год
```

## Примечание

Новые дни пишутся на API `Day` + `DayRunner` / `YearRunner`.
Парсинг и геометрия — в `parser`, `grid`, `pos` (не на `Day`).
