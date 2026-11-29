# Лабораторна робота №1. Принципи GRASP

**Дисципліна:** Архітектура та проєктування програмного забезпечення
**Варіант 11:** Опитування та анкетування
**Мова:** Java (JDK 8+)

## Збірка та запуск

```bash
mkdir out
javac -encoding UTF-8 -d out src/survey/*.java
java -cp out survey.Main
```

## Документація (Doxygen)

```bash
doxygen Doxyfile      # результат: docs/html/index.html
```

Для діаграм класів потрібен Graphviz (`HAVE_DOT = YES`); без нього змініть значення на `NO`.

## Класи предметної області

`Survey`, `Question` (+ `SingleChoiceQuestion`, `MultipleChoiceQuestion`, `RatingQuestion`, `TextQuestion`), `Respondent`, `Response`, `Answer`.

Зв'язки: `Survey` ◆— `Question` та `Response` (агрегація), `Response` ◆— `Answer`, `Response` — `Respondent` (асоціація), `Question` ◁— чотири підкласи (наслідування).

## Відповідність принципам GRASP

| Принцип | Де застосовано | Обґрунтування |
|---|---|---|
| Information Expert | `Survey.findProblems`, `Survey.collectValues`, `Question.validate`, `Response.getValue` | Відповідальність у класу, який має потрібні дані |
| Creator | `Survey.add*`, `Survey.startResponse`, `Response.addAnswer` | Створює той, хто агрегує створюваний об'єкт |
| Controller | `SurveyController` | Координує сценарії, не містить доменної логіки |
| Low Coupling | Конструктор `SurveyController` приймає лише інтерфейси | Зміна реалізацій не зачіпає контролер |
| High Cohesion | Окремі класи для запитань, сховища, сповіщень, експорту, статистики | Один клас - одна задача |
| Polymorphism | `Question.validate/summarize` у чотирьох підкласах; `Notifier`, `ResultExporter` | Варіативна поведінка без перевірки типів |
| Pure Fabrication | `SurveyRepository`, `StatisticsService` | Штучні класи, що знімають обов'язки з `Survey` |
| Indirection | `SurveyController`, `SurveyRepository` | Посередники між UI, доменом і сховищем |
| Protected Variations | Інтерфейси `Notifier`, `ResultExporter`, `SurveyRepository` | Точки нестабільності сховано за стабільними інтерфейсами |

## Заглушки

Збереження, надсилання листів, експорт і публікація виводять у консоль назву методу та його аргументи.
