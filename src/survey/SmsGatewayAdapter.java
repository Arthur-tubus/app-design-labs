package survey;

import survey.external.LegacySmsGateway;

/**
 * Адаптер сторонього SMS-шлюзу до інтерфейсу {@link Notifier}.
 *
 * <p>Шаблон <b>Adapter</b> (варіант «адаптер об'єкта»), ролі:</p>
 * <ul>
 *   <li><em>Target</em> - {@link Notifier}, який очікує система;</li>
 *   <li><em>Adaptee</em> - {@link LegacySmsGateway} з несумісним інтерфейсом;</li>
 *   <li><em>Adapter</em> - цей клас: реалізує Target і всередині викликає
 *       Adaptee (<b>композиція</b>, а не успадкування).</li>
 * </ul>
 *
 * <p>Що саме перетворює адаптер:</p>
 * <ul>
 *   <li>{@code notify(recipient, message)} у {@code dispatch(msisdn, body, flash)};</li>
 *   <li>номер {@code +380 50 111-22-33} у цифри {@code 380501112233};</li>
 *   <li>довгий текст у не довший за 160 символів (обрізає з «…»);</li>
 *   <li>код помилки шлюзу у виняток {@link IllegalStateException}.</li>
 * </ul>
 *
 * <p>Завдяки адаптеру {@link SurveyController} та {@link NotificationMessage}
 * використовують сторонній шлюз без жодних змін (OCP, DIP з ЛР2).</p>
 */
public class SmsGatewayAdapter implements Notifier {
    private static final int MAX_LENGTH = 160;
    private final LegacySmsGateway gateway;

    /**
     * @param gateway сторонній SMS-шлюз
     */
    public SmsGatewayAdapter(LegacySmsGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public void notify(String recipient, String message) {
        String msisdn = recipient.replaceAll("[^0-9]", "");
        if (msisdn.length() < 10) {
            throw new IllegalArgumentException("Некоректний номер телефону: " + recipient);
        }
        String body = message.length() > MAX_LENGTH
                ? message.substring(0, MAX_LENGTH - 1) + "…" : message;
        int code = gateway.dispatch(msisdn, body, false);
        if (code != LegacySmsGateway.OK) {
            throw new IllegalStateException("SMS-шлюз повернув код помилки " + code);
        }
    }
}
