# Лабораторна робота №5. Породжувальні шаблони: Builder і Object Pool

**Варіант 11:** Опитування та анкетування
Система з ЛР1-4 доповнена шаблонами Builder і Object Pool.

## Що додано в цій роботі

### Builder (Будівельник)
Проблема: опитування складається з назви й довільного числа запитань різних типів. Збирати його конструктором або серією викликів незручно, а неповний об'єкт (без назви чи без запитань) легко випадково отримати.

| Роль | Класи |
|---|---|
| Builder | `SurveyBuilder<R>` (узагальнений за типом результату) |
| ConcreteBuilder | `StandardSurveyBuilder` → `Survey`; `OutlineSurveyBuilder` → текстовий конспект (`String`) |
| Director | `SurveyDirector`: рецепти `buildCourseFeedback`, `buildQuickPoll` |
| Product | `Survey` |

Особливості:
- той самий `SurveyDirector` працює з будь-яким будівельником: процес складання один, подання результату різні;
- `StandardSurveyBuilder.build()` перевіряє інваріанти (непорожня назва, хоча б одне запитання) і не дає отримати неповне опитування;
- ідентифікатор видає `IntSupplier` (`repository::nextId`), тож будівельник не залежить від сховища;
- кроки повертають будівельника, тому можна складати ланцюжком без Director (`Main`, розділ 2).

Додатково `ResponseBuilder`: fluent-складання анкети респондента без Director. Він відхиляє відповідь на неіснуюче запитання й не дає будувати анкету до публікації опитування.

### Object Pool (Пул об'єктів)
Проблема: відкривати з'єднання з поштовим сервером для кожного листа дорого, а необмежена кількість з'єднань вичерпує ресурси.

| Роль | Класи |
|---|---|
| Reusable | `SmtpConnection` (імітація дорогого з'єднання, реалізує `Poolable`) |
| ReusablePool | `ObjectPool<T extends Poolable>` |
| Client | `PooledEmailNotifier` |

Особливості `ObjectPool`:
- нові об'єкти створюються лише за потреби й не більше за `maxSize`;
- коли вільних немає, `acquire(timeout)` чекає звільнення (`wait/notifyAll`), а після таймауту кидає `IllegalStateException`;
- потокобезпечний (синхронізовані `acquire` і `release`);
- `release` перевіряє, що об'єкт належить пулу й не повернутий двічі, і викликає `Poolable.reset()`;
- `PooledEmailNotifier` повертає з'єднання в `finally`, тому воно не «протікає» навіть при помилці.

### Нові файли
`SurveyBuilder`, `StandardSurveyBuilder`, `OutlineSurveyBuilder`, `SurveyDirector`, `ResponseBuilder`, `Poolable`, `ObjectPool`, `SmtpConnection`, `PooledEmailNotifier`.

### Змінені файли
`SurveyController` (новий сценарій `registerSurvey(Survey)` для збереження зібраного опитування), `Main`.

## Зв'язок з попередніми роботами
- **Factory Method (ЛР4):** будівельник приймає `QuestionFactory`, а `SurveyDirector` передає в нього творців `QuestionCreator`.
- **SOLID (ЛР2):** `PooledEmailNotifier` реалізує `Notifier` і підставляється без змін у контролері (LSP, DIP); `SurveyDirector` працює з інтерфейсом `SurveyBuilder` (DIP, OCP).
- **Singleton (ЛР3):** `PooledEmailNotifier` бере ім'я відправника з `SurveySettings`.

## Як перевірити

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out survey.Main
doxygen Doxyfile
```

Що має бути у виводі:
- розділ 1: один `Director` дає і `Survey` (5 запитань), і текстовий конспект;
- розділ 2: помилка `Опитування має містити хоча б одне запитання`;
- розділ 3: `ResponseBuilder` збирає анкету, а відповідь на запитання 42 відхиляється;
- розділ 4: третє `acquire` дає `Пул вичерпано`, після `release` повертається те саме з'єднання (`true`), а повторний `release` відхиляється;
- розділ 5: шість паралельних сповіщень, а в кінці `З'єднань створено за весь час: 2 (ліміт 2)`.

## Висновки

Builder відокремлює складний процес створення опитування від його подання: нові рецепти й нові види результату додаються без змін в існуючому коді, а перевірка в `build()` гарантує коректність. Object Pool виправдовує себе для дорогих ресурсів: шість одночасних сповіщень використали лише два з'єднання. Ціна пулу: треба стежити за поверненням об'єктів (тому `finally`) і за станом, який лишається в об'єкті (тому `reset()`), інакше дані одного клієнта потраплять до іншого.
