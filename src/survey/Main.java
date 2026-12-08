package survey;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import survey.external.LegacySmsGateway;

/**
 * Демонстрація системи «Опитування та анкетування» (варіант 11) зі
 * структурними шаблонами ЛР6: <b>Adapter</b> і <b>Bridge</b>.
 *
 * <p>Існуючі класи системи не змінювалися: сторонні інтерфейси підключено
 * адаптерами, а нові види повідомлень відокремлено від каналів мостом.</p>
 */
public class Main {
    /**
     * Проходить сценарій: Adapter (SMS-шлюз, XML-бібліотека), потім Bridge
     * (повідомлення × канали, підміна каналу).
     * @param args аргументи командного рядка (не використовуються)
     * @throws java.io.UnsupportedEncodingException якщо UTF-8 недоступне
     */
    public static void main(String[] args) throws java.io.UnsupportedEncodingException {
        System.setOut(new java.io.PrintStream(System.out, true, "UTF-8")); // коректна кирилиця в консолі

        System.out.println("\n=== 1. Adapter: сторонній SMS-шлюз як Notifier ===");
        LegacySmsGateway gateway = new LegacySmsGateway();
        System.out.println("Напряму шлюз несумісний: dispatch(msisdn, body, flash) повертає код, а не Notifier.");
        Notifier sms = new SmsGatewayAdapter(gateway); // далі працюємо лише з інтерфейсом Notifier
        sms.notify("+380 50 111-22-33", "Нове опитування доступне");
        String longText = "Дуже довгий текст. ".repeat(12);
        sms.notify("+380501112233", longText);
        try {
            sms.notify("olena@univ.edu", "Привіт");
        } catch (IllegalArgumentException e) {
            System.out.println("Очікувана помилка: " + e.getMessage());
        }

        // ---- Складання системи: новий формат xml підключено без змін у ReportService ----
        SurveyRepository repository = new InMemorySurveyRepository();
        Map<String, ResultExporter> exporters = new LinkedHashMap<>();
        exporters.put("json", new JsonExporter());
        exporters.put("xml", new XmlResultExporter());
        ReportService reports = new ReportService(repository, new StatisticsService(), exporters);
        SurveyController controller = new SurveyController(repository, new EmailNotifier(),
                new DefaultResponseValidator(), reports, new SurveyTemplateRegistry());

        StandardSurveyBuilder builder = new StandardSurveyBuilder(repository::nextId);
        new SurveyDirector().buildQuickPoll(builder);
        Survey survey = controller.registerSurvey(builder.build());
        controller.publishSurvey(survey.getSurveyId(), "author@univ.edu");
        Response r1 = new ResponseBuilder(survey, new Respondent(1, "Олена", "olena@univ.edu"))
                .answer(1, true).answer(2, 5).build();
        Response r2 = new ResponseBuilder(survey, new Respondent(2, "Іван", "ivan@univ.edu"))
                .answer(1, false).answer(2, 3).build();
        controller.submitResponse(r1);
        controller.submitResponse(r2);

        System.out.println("\n=== 2. Adapter: сторонній XML-писач як ResultExporter ===");
        System.out.println(controller.getReport(survey.getSurveyId(), "xml"));

        System.out.println("\n=== 3. Bridge: 3 види повідомлень × 3 канали (6 класів замість 9) ===");
        Notifier[] channels = { new EmailNotifier(), new SmsGatewayAdapter(gateway), new WebhookNotifier() };
        String[] addresses = { "olena@univ.edu", "+380501112233", "https://crm.univ.edu/hook" };
        for (int c = 0; c < channels.length; c++) {
            List<NotificationMessage> messages = Arrays.asList(
                    new InvitationMessage(channels[c], survey),
                    new ReminderMessage(channels[c], survey, 2),
                    new ThankYouMessage(channels[c], survey));
            for (NotificationMessage message : messages) {
                message.send(addresses[c], "Олена");
            }
        }

        System.out.println("\n=== 4. Bridge: підміна каналу під час роботи ===");
        InvitationMessage invitation = new InvitationMessage(new EmailNotifier(), survey);
        invitation.send("ivan@univ.edu", "Іван");
        invitation.setChannel(new SmsGatewayAdapter(gateway)); // той самий вид повідомлення, інший канал
        invitation.send("+380671234567", "Іван");
    }
}
