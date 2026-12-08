package survey;

/**
 * Інтерфейс сповіщення респондента чи автора опитування.
 *
 * <p>GRASP: <b>Protected Variations</b> - нестабільна точка (канал
 * сповіщення) прихована за стабільним інтерфейсом; <b>Polymorphism</b> -
 * різні канали по-різному реалізують {@link #notify(String, String)}.</p>
 *
 * <p>Структурні шаблони (ЛР6): у <b>Bridge</b> цей інтерфейс - <em>Implementor</em>
 * для ієрархії {@link NotificationMessage}; у <b>Adapter</b> - <em>Target</em>,
 * до якого {@link SmsGatewayAdapter} приводить сторонній SMS-шлюз.</p>
 */
public interface Notifier {
    /**
     * Надсилає повідомлення.
     * @param recipient адресат
     * @param message текст повідомлення
     */
    void notify(String recipient, String message);
}
