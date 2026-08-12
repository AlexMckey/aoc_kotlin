# IntelliJ Live Templates — AoC

Group **AoC** with abbreviations:

| Abbreviation | Expands to |
|--------------|------------|
| `aocday` | Primary day skeleton |
| `aocalt` | Alternative day skeleton |

## Auto-filled from context

Values are derived from the file path and name (no prompts). All path parsing is done in Groovy (no chained `regularExpression` / `Integer.parseInt` on null — that produced `Cannot parse null string` in older templates):

| Variable | Source | Example |
|----------|--------|---------|
| **PKG** | package dirs under `year…/day…` | `year2024.day05`, `year2024.day05_alt` |
| **YEAR** | from `PKG` (`year2024`) | `2024` |
| **D** | day number from `PKG`, fallback from file name | `5` |
| **CLASS** | file name without extension | `Day05`, `Day05Alt` |
| **ALT** (`aocalt` only) | suffix after `DayNN` in file name, lowercased | `Day01Alt` → `alt`, `Day03Bfs` → `bfs` |

**TITLE** is the only field you edit (Tab). Skeleton includes `expected` and a sample `Test` with `null` answers and body `ToDo` (replace later).

## Install (Windows)

Copy `AoC.xml` into the IDE templates directory (create if missing):

```
%APPDATA%\JetBrains\IntelliJIdea<version>\templates\AoC.xml
```

Example for 2026.2:

```powershell
Copy-Item ide\liveTemplates\AoC.xml "$env:APPDATA\JetBrains\IntelliJIdea2026.2\templates\AoC.xml"
```

Then restart IntelliJ (or reopen Settings → Editor → Live Templates after restart).

## Usage

1. Create file in the right package, e.g. `src/year2024/day06/Day06.kt` or `src/year2024/day06_alt/Day06Alt.kt`
2. In the empty Kotlin file type `aocday` or `aocalt` and press **Tab**
3. Enter **TITLE**, then Tab to the first `TODO()`

Remember to register the day in `Year{YYYY}.kt` → `allDays`.

## Alternative: paste import

Settings → Editor → Live Templates → select any group → Ctrl+V after copying a `<template>...</template>` block from `AoC.xml`.
