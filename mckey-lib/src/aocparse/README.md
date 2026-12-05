# aocparse

Declarative AoC input parsing, aligned with Scala `Parse`.
This is the recommended parsing framework; `parser.*` is soft-deprecated.

Production day parsers assume valid puzzle input.

```kotlin
import aocparse.*

"12\n14\n1969".parse<List<Int>>()
```

There is no `Parse<String>`. Use [Word], [Line], or [Rest]. There is no `Parse<A?>`; use `.opt` at Layer 3.
There is no `Parse<Unit>` in `of<>` — template `~` is [Parse.softWs].

## Layers

| Layer | How | Role |
|---|---|---|
| **1** | type-driven [Parse.of] + separator ladder | `List<Int>`, `List<Pair<Int,Int>>`, … |
| **2** | `@Fmt` + runtime derive | record templates `{field}` / `{field:spec}` |
| **3** | combinators | `sepBy`, `lines`, `blocks`, `glued`, `many`, `.opt`, `.attempt` |
| **4** | domain parsers next to the type | `Dir`, `PosXY`, `Board` |

Layers 1–2 desugar into Layer 3. The runtime is a zero-copy [Cursor] window `[pos, limit)` into a newline-normalized origin.

## Result

`Parsed` is `Ok(value)` / `Err(ParseError)` with `map` / `flatMap` / `getOrThrow`.

A failed parse prints line/column, optional field path, the source line, and a caret:

```text
parse error at 2:3 (cnt): expected Int
xx blue
  ^
```

`ParseError` stores an absolute offset and the source; line, column, and snippet
are computed only when the error is shown. A detached `ParseError("…")` has no
source and prints `parse error: …`, not a fake `1:1`. `or` and enum keep the
error with the largest offset; equal offsets merge “expected …” messages into
a flat `expected one of: A | B | C` (nested `one of` is flattened). A semantic
error is not merged into that list.

Leaves restore the cursor when no token is present. That is enough for
`opt` / `many` / `or`. A token that started and then failed is committed:
alternatives are not tried. Conversion failures after a token is recognized
(`Boolean` unknown word, `Int`/`Long` overflow) are committed — the cursor
stays past the token. Cursor position and commitment are separate:
`ParseError.committed` is the semantic flag; the cursor may still be restored.

`Char` is not a restoring leaf: a non-empty window always consumes one
character, so `.opt` / `or` cannot retreat from “the wrong letter”. Empty
input is the only empty failure.

`.sepBy1` / `.lines1` / `.blocks1` restore the mark when the collection is
empty, so they remain empty failures (same commit protocol as `.many1`).

Window-splitting combinators (`sepBy`, `lines`, `blocks`, Layer 1 lists)
split the whole window first, then parse independent ranges. If any element
fails, the outer cursor is restored to the start of the collection, but the
error is **committed** — the collection started. `or` / `.opt` will not treat
a malformed collection as absence. Wrap with `.attempt` to restore empty
failure (`list.attempt() or other`, `list.attempt().opt()`). `.cut` marks any
failure committed.

`{name?}` optional fields are not in `@Fmt`. Use Layer-3 `.opt` / `Parse.opt`.
`attempt` / `cut` are Layer 3 only — they are not `@Fmt` tokens.

## Newlines

Every parse path runs `Cursor.normalizeNewlines` once (`\r\n` / `\r` → `\n`).
The same conversion is applied to `@Fmt` templates, so a Windows source file with CRLF multiline strings still matches LF-normalized input.

Trailing newlines of a fragment are terminators, not empty elements — they are
stripped before the ladder and before splitting a field window.

`parse` allows leftover trailing newlines. `parseExact` means: after the parser
runs on **newline-normalized** input, the cursor window is empty. It is not a
byte-for-byte check of the original text.
`Parse.int.parseExact("42\n")` fails; `Parse.of<List<Int>>().parseExact("42\n")`
succeeds because Layer 1 eats the trailing LF.

## Whitespace

Leaves **do not** skip leading whitespace. Spacing in a template is exact.

| Token | Meaning |
|---|---|
| a space in the template | one required horizontal space |
| `~` | optional horizontal space (space / tab, not newline) |
| `~~` | literal `~` |
| a pure-whitespace literal (`\n`, two spaces, …) | exact match of those characters |
| `:hws` | collection split on a run of spaces / tabs |
| `:line` | newline separator, empty lines dropped |
| `:blocks` | blank-line separator, empty blocks dropped |
| `:glued` | no separator; repeat the element (newlines between items are skipped) |
| `:comma` | comma-separated chunks with optional spaces/tabs around every chunk, including the start and end of the collection |
| `,` `;` `->` … | exact separator; empty chunks are kept |
| `{xs:', '}` `{xs:", "}` `{xs:'\\n'}` `{xs:'}'}` | quoted exact separator (`'` or `"`; spaces preserved; `\\n` `\\t` `\\\\`; `\\r` is rejected; `{` / `}` must be quoted) |

There is no `~+`. Write a required space, and `~` after it if extra spaces may
follow (`" ~"`). There are no `\n` / `\n\n` template synonyms — put the actual
newline characters in the template (or in a quoted spec).

Do not use `:nl`, `:ws`, `:lines`, or `:blank`. Named specs are `:hws`, `:line`,
`:blocks`, `:glued`, `:comma`. `:blocks` is a **run** of two or more LFs; extra
blank lines are the separator, not empty elements, even with `Sep.Blank(false)`.
To keep empty lines or empty blocks, use an exact / quoted separator
(`{rows:'\n'}`, `{items:'\n\n'}`).

`{_}` is not in v1 — drop junk with a Word field or a combinator.

### Leaf parsers

| Parser | Leading skip | Notes |
|---|---|---|
| `Int`, `Long`, `BigInteger`, `Double`, `Digits`, `Bits` | none | Self-delimited. Optional `+`/`-` on numbers (`+123`). Overflow is a committed failure. An incomplete Double exponent (`1e`, `1e+`) is not consumed. |
| `Boolean` | none | `true` / `false` as a whole word (stops on whitespace). Not self-delimited — `{flag},{n}` isolates to the comma. Unknown word is a committed failure. |
| `Word` | none | Reads until the first whitespace |
| `Char` | none | One any character; no rollback on a non-empty window |
| `Dir` | none | Current character only; unknown char is an empty failure |
| `Line` | none | Current physical line, terminator consumed. An empty window is `""`, not an error. |
| `Rest`, `Board` | none | Remaining window, untrimmed |
| `~` / `Parse.softWs` | optional horizontal space | Always succeeds. There is no `Parse<Unit>` in `of<>`. |
| Template literal | none | Exact, including whitespace as written |

### `@Fmt` field windows

A collection **field** in a mixed `@Fmt` must have an explicit `:spec` — the
Layer-1 ladder is not used to guess that field's separator. The **element**
type may still be Layer 1: `{updates:line}` as `List<List<Int>>` splits
lines explicitly, then each line is `List<Int>` (comma vs hws).

A single-field data class whose only field is a collection may omit `@Fmt` —
that is Layer 1 on the whole fragment.

Bounded leaves parse in place. They are **not** sliced to the next literal
(`{from}-{to}` is `Int`, then `-`, then `Int`). A type is bounded when it has
[SelfDelimited] — numeric leaves, `Char`, `Digits`, `Bits`, `Dir`.
Presence of `Parse<A>` is not enough: `Boolean`, `Word`, derived word-matching
enums, and wrappers over `Word` isolate to the next literal (`{flag},{n}`,
`{color},{n}`, `{id}:{n}`). Self-delimited does not make adjacent fields
unambiguous when their tokens overlap: `{a}{b}` for two `Int`s is legal, but
`"12"` is one number. Derivation **warns** for known adjacent numeric pairs.
`{dir}{count}` is allowed without a warning. Put a literal between overlapping
numeric fields (`{a},{b}`). Custom leaves that truly stop on their own opt in:

```kotlin
Parse.register<HexId>(Parse.regex("[0-9a-fA-F]+".toRegex(), "hex id").map(::HexId))
SelfDelimited.register<HexId>()
```

Unbounded text (`Word`, `Rest`, `Line`, `Boolean`, `Board`) and collection
fields still run until the next **non-empty** literal. An empty stop
(`takeUntilWindow("")`, `{xs:''}`, `Sep.Exact("")`) is an error — use `:glued`
for no separator.

The next template item after an unbounded field must be that literal. `~` or
another field is not a boundary (`{text}~:{n}` and `{left}{right}` for two
`Word`s are derive errors).

## Layer 1 — type-driven

```kotlin
"12\n14\n1969".parse<List<Int>>()
"1,9,10,3".parse<List<Int>>()
"3   4\n1  2".parse<List<Pair<Int, Int>>>()
Parse.glued(Parse.dir).parse("^>v<")
"##.\n.#.".parse<Board>()
```

Separator ladder for `List<A>` / `Array` / `Set`:

```text
blocks  ≻  line  ≻  ","  ≻  hws  ≻  glued
```

A trailing newline (AoC files always have one) is ignored when choosing the
separator, so `"1,2,3\n"` stays comma-separated. **All** trailing LFs are
stripped before the choice, so `"1\n2\n3\n\n"` is still `line`, not `blocks`.
`blocks` wins only when a real `\n\n` remains **after** that strip.
The edge `"1\n\n"` (one block plus a trailing blank) becomes a single glued/line element.

The comma step trims optional spaces/tabs around each chunk, including the
start and end of the collection, so `"1, 2, 3"` and `"  1,2,3  "` still work
at Layer 1. Inside `@Fmt`, `{vals:,}` is strict — write `{vals:comma}` for
the same padded CSV as Layer 1, or `{vals:', '}` when the comma must be
followed by exactly one space.

Packed input with no whitespace (`^>v<`) falls through to `glued`. Leftover
non-element characters after a glued Layer-1 list are an error (`"^>v<x"`).

`pos.Dir` is a typealias of `PosXY`, so it is **not** in `of<>` — use `Parse.dir` / `Parse.pos`. A `@Fmt` field of that type is the one-character direction parser.

`Parse.explainSeparator(input)` prints the selected separator and which ladder candidates appear in the fragment.

Use **Layer 1** when the whole file is one homogeneous collection.
Use **`@Fmt`** as soon as the line has mixed literals or more than one collection.
Use **combinators** when you want a fixed separator and no guessing.

## Layer 2 — `@Fmt`

```kotlin
@Fmt("{from}-{to}")
data class IdRange(val from: Long, val to: Long)
```

| Token | Meaning |
|------|---------|
| `{name}` | field; a collection needs `:spec` |
| `{name:spec}` | collection field with [Sep] |
| `~` | optional horizontal whitespace |
| `~~` | literal `~` |
| `{{` / `}}` | literal braces |

A field name may appear once. Products with more than one field need `@Fmt`.
A single-field data class may omit it (`{name}` is implied).

### Multiline templates

```kotlin
@Fmt(
    """
    |Button A: X+{ax}, Y+{ay}
    |Button B: X+{bx}, Y+{by}
    |Prize: X={px}, Y={py}
    """,
    margin = true,
)
data class Machine(...)
```

Rules:

1. `\r\n` / `\r` in the template become `\n`.
2. `stripMargin` runs only when `@Fmt(..., margin = true)`. At least one line
   must then have optional whitespace followed by `|`. Without `margin = true`,
   a leading `|` is a literal character of the template.
3. One leading newline and one trailing newline of the template are stripped.
4. Every remaining character is significant, including spaces.

## Enums and sealed types

Unit enums / sealed objects try each case in declaration order from the same cursor mark (full rewind). Diagnostic offset and commit are separate: the error with the largest offset is kept, and the cursor is restored to how far a case actually consumed. A committed collection error keeps `committed = true` even if the outer cursor was restored, so public `or` will not recover unless the parser is wrapped in `.attempt`.

1. **Declaration order = try order.** Put the more specific case first.
2. **No `@Fmt`** — exact case-insensitive match of the case name. First-letter shortcuts (`"N"` → `North`) are not used. The match is a whitespace word, so the enum is **not** [SelfDelimited].
3. **`@Fmt` on the entry** — the template must consume at least one literal character (`@Fmt("")` and `@Fmt("~")` are errors). Fields on a singleton are an error.

Product cases use a **sealed** type (Kotlin enums cannot have per-case fields):

```kotlin
enum class Color { Red, Green, Blue }   // "red" / "Red" / "RED" — not "R"

enum class Cell {
    @Fmt("#") Wall,
    @Fmt(".") Open,
}

sealed interface Cmd {
    @Fmt("toggle x={x}, y={y}")
    data class Toggle(val x: Int, val y: Int) : Cmd
    @Fmt("don't()")
    data object Disable : Cmd
}
```

## Layer 3 — combinators

Everyday combinators: `sepBy` / `lines` / `blocks` / `glued` / `.words` /
`.csv` / `.opt` / `or` / `.attempt` / `.cut`, `flatMap` / `zip` / `thenKeep` /
`keepThen` / `between`, plus `Parse.int` / `Parse.long`, `Parse.ints`,
`Parse.longs`, `Parse.extract`, `Parse.regex`, `Parse.from` / `whole` /
`total`, `Parse.lit`.
`many` is the strict repeater (no skip between items); packed directions with
line wraps use `:glued` / `.glued`, not `Int.many()`. `.words` is `Sep.Hws`
(not the [Word] token). `.csv` is `Sep.comma`.

```kotlin
Parse.int.sepBy(", ").parse("1, 2, 3")
Parse.int.sepBy(Sep.Hws).parse("1  2")
Parse.int.words().lines().parse("1 2\n3 4")
Parse.int.csv().parse("1, 2, 3")
Parse.extract(Regex("""-?\d+"""), Parse.int).parse("x=-3 y=10")
```

The typed `.sepBy(Sep)` form is the main API. The `String` overload is a
short form and matches `@Fmt`. A bare unknown name is **exact**, not a spec
error (`sepBy("lin")` splits on the letters `lin`). Only the rejected aliases
(`nl` / `ws` / `lines` / `blank`) and an empty spec fail in `Sep.parseSpec`.

Prefer `.sepBy(Sep.Hws)` / `.sepBy(Sep.line)` / `.sepBy(Sep.blocks)` /
`.sepBy(Sep.comma)` / `.sepBy(Sep.Glued)` / `.sepBy(Sep.Exact("->"))` when
the separator is a named spec, or the short names `.words()` / `.csv()` /
`.glued()` / `.lines()` / `.blocks()`. Put `dropEmpty` on the `Sep` value
itself (`Sep.Exact(",", dropEmpty = true)`). The string overload
`.sepBy(",", dropEmpty = true)` remains.

`Parse.regex(pattern, expected)` is an anchored leaf: `Matcher.region` on the
cursor window and `lookingAt` at the current position. It does **not** search
the remainder (`extract` does that) and rejects a zero-width match.
`Parse.extract` also rejects a zero-width match.

`Parse.valueUntil(stop, p)` / `Parse.sepUntil(spec, stop, p)` isolate a fragment
up to `stop` and **consume the stop literal** even if the fragment parser
fails. That failure is committed: `or` will not try another format.

`.opt` is Layer 3 only. There is no `Parse<A?>` in `of<>`.

`zip` / `thenKeep` / `keepThen` / `between` insert **no** whitespace (`zip` is
not Layer-1 `Parse<Pair<A, B>>`, which requires hspace).

## Layer 4 — domain types

- `Parse.dir` — one character `N/U/^`, `S/D/v`, `E/R/>`, `W/L/<` at the current position (no leading skip). Self-delimited, so `"{dir}{count}"` is `R8`.
- `Parse.pos` — `"3,4"`, `"3 4"`, `"3;4"`, `"(3,4)"`. Not in `of<>` (Dir is the same type).
- `Parse.board` — remaining window as a rectangle; ragged rows are a `ParseError`. Not self-delimited.

## Tokens

| Type | Meaning |
|------|---------|
| `Boolean` | `true` / `false` (case-insensitive whole word, not self-delimited). An unknown word is a committed failure. Use `Bits` for `1`/`0`/`#`/`.`. |
| `Word` | `\S+` from the current character |
| `Line` | one physical line, interior spaces kept; empty window → empty line |
| `Rest` | remaining fragment |
| `Digits` | `"987"` → `List(9,8,7)` |
| `Bits` | `.#` / `10` → `List<Boolean>` |

`Lines<T>` / `Blocks<T>` force a specific break when the separator ladder would pick the wrong one.

There is no `Parse<String>`. Use `List<Line>`, `@Fmt`, `Parse.register`, or `override fun parse`.

## Performance & thread-safety

- `Cursor` is a `[pos, limit)` window into a newline-normalized origin.
- `FmtDerive` precompiles parse steps once per template.
- `Layer0` is thread-safe: lock-free cache hits (`ConcurrentHashMap`), builds and `register` serialized; cyclic type dependencies fail with a clear error.

KSP is not used: derivation is runtime (Kotlin has no `derives Parse` givens). Template errors surface on first `parse<T>()`.
