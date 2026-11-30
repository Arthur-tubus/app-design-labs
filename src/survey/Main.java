package survey;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Демонстрація системи «Опитування та анкетування» (варіант 11) з
 * породжувальними шаблонами ЛР5: <b>Builder</b> і <b>Object Pool</b>.
 *
 * <p>Це точка складання (composition root): тут створюються конкретні
 * об'єкти й передаються контролеру через конструктор (DIP, ЛР2).</p>
 */
public class Main {
    /**
     * Проходить сценарій: Builder (опитування, конспект, анкета), потім
     * Object Pool (з'єднання, помилка вичерпання, паралельні сповіщення).
     * @param args аргументи командного рядка (не використовуються)
     * @throws Exception якщо потік демонстрації було перервано
     */
    public static void main(String[] args) throws Exception {
        System.setOut(new java.io.PrintStream(System.out, true, "UTF-8")); // коректна кирилиця в консолі

        // ---- Складання залежностей: пул з'єднань на 2 об'єкти ----
        ObjectPool<SmtpConnection> pool = new ObjectPool<>(SmtpConnection::new, 2);
        SurveyRepository repository = new InMemorySurveyRepository();
        Map<String, ResultExporter> exporters = new LinkedHashMap<>();
        exporters.put("md", new MarkdownExporter());
        ReportService reports = new ReportService(repository, new StatisticsService(), exporters);
        SurveyController controller = new SurveyController(repository, new PooledEmailNotifier(pool),
                new DefaultResponseValidator(), reports, new SurveyTemplateRegistry());

        System.out.println("\n=== 1. Builder: Director + два конкретні будівельники ===");
        SurveyDirector director = new SurveyDirector();
        StandardSurveyBuilder surveyBuilder = new StandardSurveyBuilder(repository::nextId);
        director.buildCourseFeedback(surveyBuilder);
        Survey survey = controller.registerSurvey(surveyBuilder.build());

        OutlineSurveyBuilder outlineBuilder = new OutlineSurveyBuilder();
        director.buildQuickPoll(outlineBuilder);
        System.out.println(outlineBuilder.build());

        System.out.println("\n=== 2. Builder: fluent-складання без Director і перевірка інваріантів ===");
        Survey custom = new StandardSurveyBuilder(repository::nextId)
                .title("Мініопитування")
                .question(new YesNoQuestionCreator("Вам зручний розклад?", true))
                .build();
        System.out.println("Зібрано: " + custom.getTitle() + ", запитань: " + custom.getQuestions().size());
        try {
            new StandardSurveyBuilder(repository::nextId).title("Порожнє").build();
        } catch (IllegalStateException e) {
            System.out.println("Очікувана помилка: " + e.getMessage());
        }

        System.out.println("\n=== 3. Builder: анкета респондента ===");
        controller.publishSurvey(survey.getSurveyId(), "author@univ.edu");
        Response response = new ResponseBuilder(survey, new Respondent(1, "Олена", "olena@univ.edu"))
                .answer(1, "2")
                .answer(2, Arrays.asList("Розклад"))
                .answer(3, 5)
                .answer(5, true)
                .build();
        System.out.println("Результат для Олена: " + controller.submitResponse(response));
        try {
            new ResponseBuilder(survey, new Respondent(2, "Іван", "ivan@univ.edu")).answer(42, "?");
        } catch (IllegalArgumentException e) {
            System.out.println("Очікувана помилка: " + e.getMessage());
        }

        System.out.println("\n=== 4. Object Pool: повторне використання й вичерпання ===");
        ObjectPool<SmtpConnection> demoPool = new ObjectPool<>(SmtpConnection::new, 2);
        SmtpConnection a = demoPool.acquire(100);
        SmtpConnection b = demoPool.acquire(100);
        try {
            demoPool.acquire(200);
        } catch (IllegalStateException e) {
            System.out.println("Очікувана помилка: " + e.getMessage());
        }
        demoPool.release(a);
        SmtpConnection c = demoPool.acquire(100);
        System.out.println("Те саме з'єднання після повернення: " + (a == c));
        demoPool.release(b);
        demoPool.release(c);
        try {
            demoPool.release(c);
        } catch (IllegalArgumentException e) {
            System.out.println("Очікувана помилка: " + e.getMessage());
        }

        System.out.println("\n=== 5. Object Pool: 6 сповіщень паралельно через пул із 2 з'єднань ===");
        Notifier notifier = new PooledEmailNotifier(pool);
        Thread[] threads = new Thread[6];
        for (int i = 0; i < threads.length; i++) {
            final String recipient = "student" + (i + 1) + "@univ.edu";
            threads[i] = new Thread(() -> notifier.notify(recipient, "Нове опитування доступне"));
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        System.out.println("З'єднань створено за весь час: " + pool.getCreatedCount() + " (ліміт 2)");
    }
}
