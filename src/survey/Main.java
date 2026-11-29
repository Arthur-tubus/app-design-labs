package survey;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Демонстрація роботи системи «Опитування та анкетування» (варіант 11).
 *
 * <p>Це точка складання (composition root): єдине місце, де створюються
 * конкретні реалізації й передаються контролеру.</p>
 */
public class Main {
    /**
     * Проходить повний сценарій: створення, публікація, відповіді, звіти.
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) throws java.io.UnsupportedEncodingException {
        System.setOut(new java.io.PrintStream(System.out, true, "UTF-8")); // коректна кирилиця в консолі
        Map<String, ResultExporter> exporters = new LinkedHashMap<>();
        exporters.put("json", new JsonExporter());
        exporters.put("csv", new CsvExporter());
        SurveyController controller = new SurveyController(
                new InMemorySurveyRepository(), new EmailNotifier(), new StatisticsService(), exporters);

        System.out.println("\n=== 1. Створення опитування ===");
        Survey survey = controller.createSurvey("Задоволеність навчальним процесом");
        survey.addSingleChoice("Ваш курс?", true, "1", "2", "3", "4");
        survey.addMultipleChoice("Що покращити?", true, "Розклад", "Аудиторії", "Матеріали");
        survey.addRating("Оцініть якість викладання", 1, 5, true);
        survey.addText("Ваші побажання", 500, false);
        survey.getQuestions().forEach(q -> System.out.println(q.describe()));

        System.out.println("\n=== 2. Публікація ===");
        controller.publishSurvey(survey.getSurveyId(), "author@univ.edu");

        System.out.println("\n=== 3. Проходження опитування ===");
        Respondent[] people = {
            new Respondent(1, "Олена", "olena@univ.edu"),
            new Respondent(2, "Іван", "ivan@univ.edu"),
            new Respondent(3, "Марія", "maria@univ.edu")
        };
        Object[][] answers = {
            {"2", Arrays.asList("Розклад"), 5, "Все чудово"},
            {"3", Arrays.asList("Розклад", "Матеріали"), 4, null},
            {"2", Arrays.asList("Аудиторії"), 9, null} // некоректна оцінка
        };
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

        System.out.println("\n=== 4. Звіти ===");
        System.out.println(controller.getReport(survey.getSurveyId(), "json"));
        System.out.println(controller.getReport(survey.getSurveyId(), "csv"));
    }
}
