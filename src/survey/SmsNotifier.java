package survey;

/**
 * Надсилання SMS (заглушка з виводом у консоль).
 *
 * <p>SOLID: <b>OCP</b> - новий канал сповіщень без змін у
 * {@link SurveyController}. <b>LSP</b> - підставляється замість будь-якого
 * іншого {@link Notifier}. <b>DIP</b> - контролер навіть не знає про цей клас.</p>
 */
public class SmsNotifier implements Notifier {
    @Override
    public void notify(String recipient, String message) {
        System.out.println("[SmsNotifier] notify(recipient='" + recipient
                + "', message='" + message + "')");
    }
}
