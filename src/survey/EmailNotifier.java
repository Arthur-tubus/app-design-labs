package survey;

/**
 * Надсилання листа електронною поштою (заглушка з виводом у консоль).
 *
 * <p>GRASP: <b>Polymorphism</b> - реалізація {@link Notifier}.
 * Singleton (ЛР3): ім'я відправника береться з {@link SurveySettings}.</p>
 */
public class EmailNotifier implements Notifier {
    @Override
    public void notify(String recipient, String message) {
        System.out.println("[EmailNotifier] from='" + SurveySettings.getInstance().getSenderName()
                + "' notify(recipient='" + recipient + "', message='" + message + "')");
    }
}
