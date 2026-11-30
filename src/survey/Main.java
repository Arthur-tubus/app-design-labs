package survey;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Демонстрація системи «Опитування та анкетування» (варіант 11) з
 * породжувальними шаблонами ЛР4: <b>Factory Method</b> і
 * <b>Abstract Factory</b>.
 *
 * <p>Жоден клас із попередніх робіт не змінено, окрім цього: нові шаблони
 * підключаються лише в точці складання (OCP і DIP з ЛР2).</p>
 */
public class Main {
    /**
     * Проходить сценарій: Factory Method (створення запитань творцями),
     * потім Abstract Factory (три канали доставки).
     * @param args аргументи командного рядка (не використовуються)
     * @throws java.io.UnsupportedEncodingException якщо UTF-8 недоступне
     */
    public static void main(String[] args) throws java.io.UnsupportedEncodingException {
        System.setOut(new java.io.PrintStream(System.out, true, "UTF-8")); // коректна кирилиця в консолі

        System.out.println("\n=== 1. Factory Method: творці запитань ===");
        List<QuestionCreator> creators = questionCreators();
        Survey demo = new Survey(0, "Демонстрація творців");
        for (QuestionCreator creator : creators) { // клієнт не знає конкретних типів
            demo.addQuestion(creator);
        }
        demo.getQuestions().forEach(q -> System.out.println(q.describe()));

        System.out.println("\n=== 2. Abstract Factory: три родини продуктів ===");
        List<ChannelFactory> channels =
                Arrays.asList(new EmailChannelFactory(), new SmsChannelFactory(), new WebhookChannelFactory());
        for (ChannelFactory channel : channels) {
            runWithChannel(channel);
        }
    }

    /** @return творці запитань для демонстраційного опитування */
    private static List<QuestionCreator> questionCreators() {
        return Arrays.asList(
                new SingleChoiceQuestionCreator("Ваш курс?", Arrays.asList("1", "2", "3", "4"), true),
                new MultipleChoiceQuestionCreator("Що покращити?",
                        Arrays.asList("Розклад", "Аудиторії", "Матеріали"), true),
                new RatingQuestionCreator("Оцініть якість викладання", true),
                new TextQuestionCreator("Ваші побажання", false),
                new YesNoQuestionCreator("Порекомендуєте курс іншим?", true));
    }

    /**
     * Збирає застосунок із продуктів однієї родини й проходить сценарій.
     * @param channel конкретна фабрика каналу доставки
     */
    private static void runWithChannel(ChannelFactory channel) {
        System.out.println("\n--- Канал: " + channel.name() + " ---");
        SurveyRepository repository = new InMemorySurveyRepository();
        Map<String, ResultExporter> exporters = new LinkedHashMap<>();
        exporters.put("report", channel.createExporter());          // продукт 1 родини
        ReportService reports = new ReportService(repository, new StatisticsService(), exporters);
        SurveyController controller = new SurveyController(repository,
                channel.createNotifier(),                            // продукт 2 родини
                new DefaultResponseValidator(), reports, new SurveyTemplateRegistry());

        Survey survey = controller.createSurvey("Відгук про курс");
        for (QuestionCreator creator : questionCreators()) {
            survey.addQuestion(creator);
        }
        controller.publishSurvey(survey.getSurveyId(), "author@univ.edu");

        Response r = controller.beginResponse(survey.getSurveyId(),
                new Respondent(1, "Олена", "olena@univ.edu"));
        controller.answer(r, 1, "2");
        controller.answer(r, 2, Arrays.asList("Розклад"));
        controller.answer(r, 3, 5);
        controller.answer(r, 5, true);
        System.out.println("Результат для Олена: " + controller.submitResponse(r));
        System.out.println(controller.getReport(survey.getSurveyId(), "report"));
    }
}
