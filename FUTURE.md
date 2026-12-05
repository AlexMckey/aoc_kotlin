# FUTURE

Наброски следующих ломок API. Не делать «заодно» в текущих днях.

- Отдельный тип `Dir`, не typealias `PosXY` — снимет коллизию `of<PosXY>` / `Parse.pos` / `@Fmt` field.
- Index-окна без `substring` на горячем пути.

KSP сознательно не используем: в Kotlin нет `derives Parse` / given-scope, процессор не заменяет type-driven Layer 1 и не чинит семантику листьев. Runtime derivation + язык `Sep`. Checker без codegen — только после стабилизации шаблона, если IDE-ошибки реально понадобятся.
