package survey;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Демонстрація системи «Опитування та анкетування» (варіант 11) зі
 * структурними шаблонами ЛР7: <b>Composite</b> і <b>Flyweight</b>.
 */
public class Main {
    /**
     * Проходить сценарій: Composite (дерево секцій, розгортання в опитування),
     * потім Flyweight (спільні варіанти відповідей в архіві).
     * @param args аргументи командного рядка (не використовуються)
     * @throws java.io.UnsupportedEncodingException якщо UTF-8 недоступне
     */
    public static void main(String[] args) throws java.io.UnsupportedEncodingException {
        System.setOut(new java.io.PrintStream(System.out, true, "UTF-8")); // коректна кирилиця в консолі

        System.out.println("\n=== 1. Composite: дерево секцій і запитань ===");
        SectionNode root = new SectionNode("Відгук про семестр");
        SectionNode general = new SectionNode("Загальне");
        general.add(new QuestionNode(new SingleChoiceQuestion(0, "Ваш курс?", Arrays.asList("1", "2", "3", "4"), true), 10))
               .add(new QuestionNode(new YesNoQuestion(0, "Порекомендуєте курс іншим?", true), 5));
        SectionNode teaching = new SectionNode("Викладання");
        teaching.add(new QuestionNode(new RatingQuestion(0, "Оцініть якість викладання", 1, 5, true), 8));
        SectionNode materials = new SectionNode("Матеріали"); // вкладена секція
        materials.add(new QuestionNode(new MultipleChoiceQuestion(0, "Що покращити?",
                        Arrays.asList("Розклад", "Аудиторії", "Матеріали"), true), 20))
                 .add(new QuestionNode(new TextQuestion(0, "Ваші побажання", 500, false), 90));
        teaching.add(materials);
        root.add(general).add(teaching);

        root.print(0);
        System.out.println("Усього запитань: " + root.countQuestions() + ", орієнтовний час: "
                + root.estimateSeconds() + " с");
        System.out.println("Лише секція «Матеріали»: запитань " + materials.countQuestions() + ", ≈ "
                + materials.estimateSeconds() + " с (та сама операція на піддереві)");
        try {
            materials.add(root); // root уже містить materials: вийшов би цикл
        } catch (IllegalArgumentException e) {
            System.out.println("Очікувана помилка: " + e.getMessage());
        }

        System.out.println("\n=== 2. Composite: дерево розгортається в звичайне опитування ===");
        SurveyRepository repository = new InMemorySurveyRepository();
        Map<String, ResultExporter> exporters = new LinkedHashMap<>();
        exporters.put("md", new MarkdownExporter());
        ReportService reports = new ReportService(repository, new StatisticsService(), exporters);
        SurveyController controller = new SurveyController(repository, new EmailNotifier(),
                new DefaultResponseValidator(), reports, new SurveyTemplateRegistry());

        Survey survey = controller.createSurvey(root.getTitle());
        root.addTo(survey);
        survey.getQuestions().forEach(q -> System.out.println(q.describe()));
        controller.publishSurvey(survey.getSurveyId(), "author@univ.edu");
        Response r1 = new ResponseBuilder(survey, new Respondent(1, "Олена", "olena@univ.edu"))
                .answer(1, "2").answer(2, true).answer(3, 5).answer(4, Arrays.asList("Розклад")).build();
        Response r2 = new ResponseBuilder(survey, new Respondent(2, "Іван", "ivan@univ.edu"))
                .answer(1, "3").answer(2, false).answer(3, 4).answer(4, Arrays.asList("Розклад", "Матеріали"))
                .answer(5, "Більше практики").build();
        System.out.println("Результат для Олена: " + controller.submitResponse(r1));
        System.out.println("Результат для Іван: " + controller.submitResponse(r2));
        System.out.println(controller.getReport(survey.getSurveyId(), "md"));

        System.out.println("\n=== 3. Flyweight: спільні варіанти відповідей ===");
        ChoiceFactory choices = new ChoiceFactory();
        AnswerArchive archive = new AnswerArchive(choices);
        System.out.println("Перенесено з опитування: " + archive.importFrom(survey, 1) + " записи");
        Choice a = choices.get("Розклад");
        Choice b = choices.get("  РОЗКЛАД ");
        System.out.println("«Розклад» і «  РОЗКЛАД » це один об'єкт: " + (a == b));
        System.out.println(a.render(7, 4) + "  (зовнішній стан передано параметрами)");

        System.out.println("\n=== 4. Flyweight: 100 000 записів в архіві ===");
        String[] labels = { "Розклад", "Аудиторії", "Матеріали", "Інше" };
        int total = 100_000;
        for (int i = 0; i < total; i++) {
            String label = labels[i % labels.length];
            if (i % 5 == 0 && i % 4 == 0) {
                label = "  розклад "; // той самий варіант, інший запис
            }
            archive.add(1000 + i, 99, label);
        }
        System.out.println("Записів в архіві: " + archive.size());
        System.out.println("Запитів до фабрики: " + choices.getRequestCount()
                + ", створено різних Choice: " + choices.getCreatedCount());
        System.out.println("Без Flyweight було б " + choices.getRequestCount() + " окремих об'єктів Choice");
        System.out.println("Підсумок запитання 99: " + archive.summarize(99));
    }
}
