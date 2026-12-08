package survey;

/**
 * Повідомлення респондентові: <b>абстракція</b> у шаблоні Bridge.
 *
 * <p>Шаблон <b>Bridge</b> розділяє дві незалежні осі змін на дві ієрархії,
 * з'єднані «мостом» (поле {@link #channel}):</p>
 * <ul>
 *   <li><b>що</b> надсилаємо: {@link InvitationMessage}, {@link ReminderMessage},
 *       {@link ThankYouMessage} (цей клас і його нащадки);</li>
 *   <li><b>чим</b> надсилаємо: {@link Notifier} з реалізаціями
 *       {@link EmailNotifier}, {@link SmsNotifier}, {@link WebhookNotifier},
 *       {@link SmsGatewayAdapter} (ієрархія реалізацій).</li>
 * </ul>
 *
 * <p>Ролі: <em>Abstraction</em> - цей клас; <em>RefinedAbstraction</em> -
 * його підкласи; <em>Implementor</em> - {@link Notifier};
 * <em>ConcreteImplementor</em> - канали.</p>
 *
 * <p>Навіщо: без моста для 3 видів повідомлень і 3 каналів довелося б писати
 * 3 × 3 = 9 класів (на кшталт {@code EmailInvitation}); з мостом їх 3 + 3 = 6,
 * а новий канал чи вид повідомлення додається одним класом. Канал можна
 * змінити під час роботи ({@link #setChannel(Notifier)}).</p>
 */
public abstract class NotificationMessage {
    /** «Міст» до реалізації: канал, яким надсилається повідомлення. */
    protected Notifier channel;
    /** Опитування, якого стосується повідомлення. */
    protected final Survey survey;

    /**
     * @param channel канал доставки
     * @param survey опитування, якого стосується повідомлення
     */
    protected NotificationMessage(Notifier channel, Survey survey) {
        this.channel = channel;
        this.survey = survey;
    }

    /**
     * Складає текст повідомлення; кожен вид повідомлення робить це по-своєму.
     * @param respondentName ім'я адресата
     * @return текст повідомлення
     */
    protected abstract String compose(String respondentName);

    /**
     * Надсилає повідомлення: текст складає абстракція, доставляє реалізація.
     * @param address адреса в форматі каналу (пошта, телефон тощо)
     * @param respondentName ім'я адресата
     */
    public void send(String address, String respondentName) {
        String text = compose(respondentName);
        System.out.println("[" + getClass().getSimpleName() + "] через "
                + channel.getClass().getSimpleName());
        channel.notify(address, text);
    }

    /**
     * Підміняє канал доставки без зміни виду повідомлення.
     * @param channel новий канал
     */
    public void setChannel(Notifier channel) {
        this.channel = channel;
    }
}
