# Лабораторна робота №4. Породжувальні шаблони: Factory Method і Abstract Factory

**Варіант 11:** Опитування та анкетування
Система з ЛР1-3 доповнена двома фабричними шаблонами.

## Що додано в цій роботі

### Factory Method (Фабричний метод)
Проблема: код, що збирає опитування, не повинен залежати від конкретних класів запитань і розмножувати `new`.

| Клас | Роль у шаблоні |
|---|---|
| `Question` | Product |
| `QuestionCreator` | Creator: фінальний `create(int)` виконує спільні кроки й викликає фабричний метод `createQuestion(int)`; реалізує `QuestionFactory` з ЛР2 |
| `SingleChoiceQuestionCreator`, `MultipleChoiceQuestionCreator`, `RatingQuestionCreator`, `TextQuestionCreator`, `YesNoQuestionCreator` | ConcreteCreator: кожен вирішує, який клас запитання створити |

Творці передаються в `Survey.addQuestion(...)` без змін у `Survey`. Клієнтський код перебирає `List<QuestionCreator>` і не знає про типи запитань.

### Abstract Factory (Абстрактна фабрика)
Проблема: канали доставки мають **родини** узгоджених продуктів (сповіщення + формат звіту). Їх не можна змішувати: SMS не підходить для довгого звіту.

| Роль | Класи |
|---|---|
| AbstractFactory | `ChannelFactory` |
| ConcreteFactory | `EmailChannelFactory`, `SmsChannelFactory`, `WebhookChannelFactory` |
| AbstractProduct | `Notifier`, `ResultExporter` (з ЛР1) |
| ConcreteProduct | email: `EmailNotifier` + `MarkdownExporter`; sms: `SmsNotifier` + `CompactExporter`; webhook: `WebhookNotifier` + `JsonExporter` |

Заміна каналу в `Main.runWithChannel` це заміна однієї фабрики: обидва продукти беруться з неї.

### Нові файли
`QuestionCreator`, `SingleChoiceQuestionCreator`, `MultipleChoiceQuestionCreator`, `RatingQuestionCreator`, `TextQuestionCreator`, `YesNoQuestionCreator`, `ChannelFactory`, `EmailChannelFactory`, `SmsChannelFactory`, `WebhookChannelFactory`, `WebhookNotifier`, `CompactExporter`.

### Змінені файли
Лише `Main`. Усі наявні класи залишилися без змін, що підтверджує OCP з ЛР2.

## Відмінність шаблонів

| | Factory Method | Abstract Factory |
|---|---|---|
| Створює | один продукт | родину пов'язаних продуктів |
| Механізм | успадкування (підклас творця) | композиція (об'єкт-фабрика) |
| Тут | типи запитань | канали доставки |

## Зв'язок з попередніми роботами
- **OCP/DIP (ЛР2):** `QuestionCreator` реалізує `QuestionFactory`, тож творці вбудовуються в `Survey` без змін; контролер отримує продукти родини через конструктор.
- **Singleton (ЛР3):** `RatingQuestionCreator` і `TextQuestionCreator` беруть значення за замовчуванням із `SurveySettings`.

## Як перевірити

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out survey.Main
doxygen Doxyfile
```

У виводі: розділ 1 показує по рядку `[...Creator] create(...) -> ...Question` для кожного типу; розділ 2 три рази проходить той самий сценарій, і в кожному каналі збігаються пара сповіщення й формат звіту (`EmailNotifier` з Markdown, `SmsNotifier` зі стислим рядком, `WebhookNotifier` з JSON).

## Висновки

Factory Method виносить вибір конкретного класу в підкласи творця: додати новий тип запитання означає написати новий клас-творець, а не змінювати `Survey`. Abstract Factory гарантує сумісність продуктів: застосунок збирається з однієї родини, і неузгоджене поєднання каналу та формату звіту стає неможливим на рівні структури коду. Недолік Abstract Factory: щоб додати третій вид продукту (наприклад, форматувальник запрошень), доведеться змінити інтерфейс `ChannelFactory` і всі три фабрики.
