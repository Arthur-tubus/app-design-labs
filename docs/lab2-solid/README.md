# Лабораторна робота №2. Принципи SOLID

**Варіант 11:** Опитування та анкетування
Система з ЛР1 (GRASP) доповнена й перероблена за принципами SOLID.

## Що додано в цій роботі

### Нові файли
| Файл | Призначення |
|---|---|
| `QuestionFactory` | Функціональний інтерфейс створення запитання (OCP, DIP) |
| `ResponseValidator`, `DefaultResponseValidator` | Перевірка анкет, винесена зі `Survey` (SRP, DIP) |
| `SurveyReader`, `SurveyWriter` | Вузькі інтерфейси сховища (ISP) |
| `StatisticsProvider` | Абстракція джерела підсумків (DIP) |
| `ReportService` | Формування звітів, винесене з контролера (SRP, ISP, DIP) |
| `YesNoQuestion` | Новий тип запитання без змін у наявному коді (OCP, LSP) |
| `MarkdownExporter` | Новий формат звіту без змін у наявному коді (OCP, LSP) |
| `SmsNotifier` | Новий канал сповіщень без змін у наявному коді (OCP, LSP) |
| `QuestionContractVerifier` | Перевірка контракту підтипів `Question` (LSP) |

### Змінені файли
| Файл | Що змінилося |
|---|---|
| `Survey` | Прибрано `findProblems` та методи `addSingleChoice`, `addRating` тощо; додано `addQuestion(QuestionFactory)` |
| `SurveyController` | Прибрано формування звітів; залежності: `SurveyRepository`, `Notifier`, `ResponseValidator`, `ReportService` |
| `SurveyRepository` | Тепер лише поєднує `SurveyReader` і `SurveyWriter` |
| `StatisticsService` | Реалізує `StatisticsProvider` |
| `Question` | Додано опис контракту для LSP |
| `Main` | Нове складання залежностей і демонстрація всіх принципів |

## Принципи SOLID: що було, що зроблено

| Принцип | Проблема в ЛР1 | Рішення в ЛР2 | Де |
|---|---|---|---|
| **SRP** | `Survey` складав склад опитування й перевіряв анкети; контролер ще й формував звіти | Перевірку винесено в `ResponseValidator`, звіти в `ReportService`; `Survey` лишився агрегатом даних, контролер лише координує | `DefaultResponseValidator`, `ReportService` |
| **OCP** | Кожен новий тип запитання вимагав нового методу `add*` у `Survey` | Єдиний `addQuestion(QuestionFactory)`; нові типи, формати й канали додаються новими класами | `YesNoQuestion`, `MarkdownExporter`, `SmsNotifier` |
| **LSP** | Контракт підтипів `Question` не був зафіксований | Контракт описано в `Question` і перевіряється для кожного підтипу; будь-який підтип, експортер чи канал підставляється замість іншого | `QuestionContractVerifier`, демо-сценарій 5 |
| **ISP** | `SurveyRepository` був єдиним інтерфейсом із читанням, записом і генерацією id | Розділено на `SurveyReader` та `SurveyWriter`; `ReportService` залежить лише від читання | `SurveyReader`, `SurveyWriter`, `ReportService` |
| **DIP** | `Survey` створював конкретні типи запитань; контролер залежав від конкретних `StatisticsService` та експортерів | Усі високорівневі класи залежать від інтерфейсів і отримують залежності через конструктор; `new` конкретних класів лише в `Main` | `Main`, `SurveyController`, `ReportService` |

## Як перевірити

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out survey.Main
doxygen Doxyfile
```

У виводі шукайте розділи: `LSP: усі підтипи Question підставні` (п'ять рядків «контракт дотримано»), `заміна каналу сповіщень на SMS` (рядок `[SmsNotifier]` замість `[EmailNotifier]`) і звіт у форматі `md`.

## Висновки

Рефакторинг показав, що система після ЛР1 уже мала інтерфейси для ключових точок змін, але дві ділянки порушували SOLID: `Survey` брав на себе зайві обов'язки та залежав від конкретних типів запитань, а сховище було «товстим» інтерфейсом. Після виправлень додавання нового типу запитання, формату звіту чи каналу сповіщення зводиться до нового класу й одного рядка в `Main`.
