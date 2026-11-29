package survey;

/**
 * Надсилання листа електронною поштою (заглушка з виводом у консоль).
 *
 * <p>GRASP: <b>Polymorphism</b> - реалізація {@link Notifier}.</p>
 */
public class EmailNotifier implements Notifier {
    @Override
    public void notify(String recipient, String message) {
        System.out.println("[EmailNotifier] notify(recipient='" + recipient
                + "', message='" + message + "')");
    }
}
