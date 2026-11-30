package survey;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Демонстрація системи «Опитування та анкетування» (варіант 11) з
 * породжувальними шаблонами ЛР3: <b>Singleton</b> і <b>Prototype</b>.
 *
 * <p>Це точка складання (composition root, DIP з ЛР2): тут створюються
 * конкретні об'єкти й передаються контролеру через конструктор.</p>
 */
public class Main {
    /**
     * Проходить сценарій: Singleton (налаштування, журнал), потім Prototype
     * (копіювання запитань, шаблони опитувань).
     * @param args аргументи командного рядка (не використовуються)
     * @throws Exception якщо потік демонстрації було перервано
     */
    public static void main(String[] args) throws Exception {
        System.setOut(new java.io.PrintStream(System.out, true, "UTF-8")); // коректна кирилиця в консолі

        System.out.println("\n=== 1. Singleton: єдиний екземпляр ===");
        SurveySettings s1 = SurveySettings.getInstance();
        SurveySettings s2 = SurveySettings.getInstance();
        System.out.println("SurveySettings: s1 == s2 -> " + (s1 == s2));
        System.out.println("AuditLog: INSTANCE == INSTANCE -> " + (AuditLog.INSTANCE == AuditLog.INSTANCE));

        Set<SurveySettings> seen = ConcurrentHashMap.newKeySet();
        Thread[] threads = new Thread[8];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> seen.add(SurveySettings.getInstance()));
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        System.out.println("8 потоків одночасно -> різних екземплярів: " + seen.size());

        // ---- Складання залежностей ----
        SurveyRepository repository = new InMemorySurveyRepository();
        Map<String, ResultExporter> exporters = new LinkedHashMap<>();
        exporters.put("json", new JsonExporter());
        exporters.put("md", new MarkdownExporter());
        ReportService reports = new ReportService(repository, new StatisticsService(), exporters);
        SurveyController controller = new SurveyController(repository, new EmailNotifier(),
                new DefaultResponseValidator(), reports, new SurveyTemplateRegistry());

        System.out.println("\n=== 2. Singleton: налаштування діють глобально ===");
        SurveySettings.getInstance().setSenderName("Деканат ФІТ");
        Survey survey = controller.createSurvey("Задоволеність навчальним процесом");
        SurveySettings settings = SurveySettings.getInstance();
        survey.addQuestion(id -> new SingleChoiceQuestion(id, "Ваш курс?",
                Arrays.asList("1", "2", "3", "4"), true));
        survey.addQuestion(id -> new MultipleChoiceQuestion(id, "Що покращити?",
                Arrays.asList("Розклад", "Аудиторії", "Матеріали"), true));
        survey.addQuestion(id -> new RatingQuestion(id, "Оцініть якість викладання",
                settings.getRatingMin(), settings.getRatingMax(), true));
        survey.addQuestion(id -> new TextQuestion(id, "Ваші побажання",
                settings.getDefaultMaxTextLength(), false));
        survey.addQuestion(id -> new YesNoQuestion(id, "Порекомендуєте курс іншим?", true));
        survey.getQuestions().forEach(q -> System.out.println(q.describe()));

        controller.publishSurvey(survey.getSurveyId(), "author@univ.edu");
        Respondent olena = new Respondent(1, "Олена", "olena@univ.edu");
        Response r = controller.beginResponse(survey.getSurveyId(), olena);
        controller.answer(r, 1, "2");
        controller.answer(r, 2, Arrays.asList("Розклад"));
        controller.answer(r, 3, 5);
        controller.answer(r, 5, true);
        System.out.println("Результат для Олена: " + controller.submitResponse(r));

        System.out.println("\n=== 3. Prototype: копіювання одного запитання ===");
        SingleChoiceQuestion original = (SingleChoiceQuestion) survey.getQuestions().get(0);
        SingleChoiceQuestion clone = (SingleChoiceQuestion) original.copyWithId(100);
        clone.addOption("5");
        System.out.println("Оригінал: " + original.describe() + " варіанти=" + original.getOptions());
        System.out.println("Копія:    " + clone.describe() + " варіанти=" + clone.getOptions());
        System.out.println("original == clone -> " + (original == clone)
                + "; тип копії: " + clone.getClass().getSimpleName());

        System.out.println("\n=== 4. Prototype: реєстр шаблонів ===");
        SurveyTemplateRegistry registry = new SurveyTemplateRegistry();
        registry.register("course-feedback", survey);
        SurveyController templateController = new SurveyController(repository, new EmailNotifier(),
                new DefaultResponseValidator(), reports, registry);
        Survey spring = templateController.createSurveyFromTemplate("course-feedback", "Відгук про курс, весна");
        Survey autumn = templateController.createSurveyFromTemplate("course-feedback", "Відгук про курс, осінь");
        ((SingleChoiceQuestion) autumn.getQuestions().get(0)).addOption("5");
        System.out.println("Запитань у весняному: " + spring.getQuestions().size()
                + ", відповідей: " + spring.getResponses().size()
                + ", опубліковано: " + spring.isPublished());
        System.out.println("Курси весна:  " + ((SingleChoiceQuestion) spring.getQuestions().get(0)).getOptions());
        System.out.println("Курси осінь:  " + ((SingleChoiceQuestion) autumn.getQuestions().get(0)).getOptions());
        System.out.println("Вихідне опитування: " + original.getOptions()
                + ", відповідей: " + survey.getResponses().size());
        try {
            registry.instantiate("unknown", 99, "x");
        } catch (IllegalArgumentException e) {
            System.out.println("Очікувана помилка: " + e.getMessage());
        }

        System.out.println("\n=== 5. Журнал подій (Singleton AuditLog) ===");
        List<String> events = AuditLog.INSTANCE.getEvents();
        for (int i = 0; i < events.size(); i++) {
            System.out.println((i + 1) + ". " + events.get(i));
        }
    }
}
