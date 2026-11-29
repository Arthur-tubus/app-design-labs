package survey;

/**
 * Інтерфейс сповіщення респондента чи автора опитування.
 *
 * <p>GRASP: <b>Protected Variations</b> - нестабільна точка (канал
 * сповіщення) прихована за стабільним інтерфейсом; <b>Polymorphism</b> -
 * різні канали по-різному реалізують {@link #notify(String, String)}.</p>
 */
public interface Notifier {
    /**
     * Надсилає повідомлення.
     * @param recipient адресат
     * @param message текст повідомлення
     */
    void notify(String recipient, String message);
}
