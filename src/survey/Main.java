package survey;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Демонстрація роботи системи «Опитування та анкетування» (варіант 11)
 * після рефакторингу під принципи SOLID (ЛР2).
 *
 * <p>Це точка складання (composition root) - <b>єдине місце</b>, де
 * створюються конкретні класи й передаються іншим через конструктори
 * (SOLID: <b>DIP</b>). Тут видно й <b>OCP</b>: нові типи запитань, формати
 * звітів і канали сповіщень підключаються без змін в існуючих класах.</p>
 */
public class Main {
    /**
     * Проходить повний сценарій і демонструє кожен принцип SOLID.
     * @param args аргументи командного рядка (не використовуються)
     * @throws java.io.UnsupportedEncodingException якщо UTF-8 недоступне
     */
    public static void main(String[] args) throws java.io.UnsupportedEncodingException {
        System.setOut(new java.io.PrintStream(System.out, true, "UTF-8")); // коректна кирилиця в консолі

        // ---- Складання залежностей (DIP) ----
        SurveyRepository repository = new InMemorySurveyRepository();
        Map<String, ResultExporter> exporters = new LinkedHashMap<>();
        exporters.put("json", new JsonExporter());
        exporters.put("csv", new CsvExporter());
        exporters.put("md", new MarkdownExporter()); // OCP: новий формат без змін у ReportService
        ReportService reports = new ReportService(repository, new StatisticsService(), exporters);
        ResponseValidator validator = new DefaultResponseValidator();
        SurveyController controller =
                new SurveyController(repository, new EmailNotifier(), validator, reports);

        System.out.println("\n=== 1. Створення опитування (OCP: addQuestion + фабрики) ===");
        Survey survey = controller.createSurvey("Задоволеність навчальним процесом");
        survey.addQuestion(id -> new SingleChoiceQuestion(id, "Ваш курс?",
                Arrays.asList("1", "2", "3", "4"), true));
        survey.addQuestion(id -> new MultipleChoiceQuestion(id, "Що покращити?",
                Arrays.asList("Розклад", "Аудиторії", "Матеріали"), true));
        survey.addQuestion(id -> new RatingQuestion(id, "Оцініть якість викладання", 1, 5, true));
        survey.addQuestion(id -> new TextQuestion(id, "Ваші побажання", 500, false));
        survey.addQuestion(id -> new YesNoQuestion(id, "Порекомендуєте курс іншим?", true)); // новий тип
        survey.getQuestions().forEach(q -> System.out.println(q.describe()));

        System.out.println("\n=== 2. LSP: усі підтипи Question підставні ===");
        QuestionContractVerifier verifier = new QuestionContractVerifier();
        for (Question q : survey.getQuestions()) {
            verifier.verify(q);
        }

        System.out.println("\n=== 3. Публікація ===");
        controller.publishSurvey(survey.getSurveyId(), "author@univ.edu");

        System.out.println("\n=== 4. Проходження опитування (SRP: перевірку виконує Validator) ===");
        Respondent[] people = {
            new Respondent(1, "Олена", "olena@univ.edu"),
            new Respondent(2, "Іван", "ivan@univ.edu"),
            new Respondent(3, "Марія", "maria@univ.edu")
        };
        Object[][] answers = {
            {"2", Arrays.asList("Розклад"), 5, "Все чудово", true},
            {"3", Arrays.asList("Розклад", "Матеріали"), 4, null, false},
            {"2", Arrays.asList("Аудиторії"), 9, null, true} // некоректна оцінка
        };
        submitAll(controller, survey, people, answers);

        System.out.println("\n=== 5. LSP/OCP: заміна каналу сповіщень на SMS без змін коду ===");
        SurveyController smsController =
                new SurveyController(repository, new SmsNotifier(), validator, reports);
        submitAll(smsController, survey,
                new Respondent[] { new Respondent(4, "Богдан", "+380501112233") },
                new Object[][] { {"1", Arrays.asList("Матеріали"), 3, null, true} });

        System.out.println("\n=== 6. Звіти (OCP: формат md додано без змін ReportService) ===");
        System.out.println(controller.getReport(survey.getSurveyId(), "json"));
        System.out.println(controller.getReport(survey.getSurveyId(), "md"));
        try {
            controller.getReport(survey.getSurveyId(), "pdf");
        } catch (IllegalArgumentException e) {
            System.out.println("Очікувана помилка: " + e.getMessage());
        }
    }

    private static void submitAll(SurveyController controller, Survey survey,
                                  Respondent[] people, Object[][] answers) {
        for (int i = 0; i < people.length; i++) {
            Response response = controller.beginResponse(survey.getSurveyId(), people[i]);
            for (int q = 0; q < answers[i].length; q++) {
                if (answers[i][q] != null) {
                    controller.answer(response, survey.getQuestions().get(q).getQuestionId(), answers[i][q]);
                }
            }
            List<String> problems = controller.submitResponse(response);
            System.out.println("Результат для " + people[i].getName() + ": "
                    + (problems.isEmpty() ? "OK" : problems));
        }
    }
}
