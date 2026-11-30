package survey;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Імітація дорогого з'єднання з поштовим сервером.
 *
 * <p>Object Pool: роль <em>Reusable</em> (реалізує {@link Poolable}).
 * Відкриття з'єднання вважається дорогою операцією, тому об'єкти беруться з
 * {@link ObjectPool}. Це заглушка: замість справжнього SMTP метод
 * {@link #send(String, String, String)} лише виводить інформацію в консоль.</p>
 */
public class SmtpConnection implements Poolable {
    private static final AtomicInteger COUNTER = new AtomicInteger();
    private final int id = COUNTER.incrementAndGet();
    private String lastRecipient;

    /** Створює з'єднання (дорога операція). */
    public SmtpConnection() {
        System.out.println("[SmtpConnection] відкрито з'єднання #" + id + " (дорога операція)");
    }

    /**
     * Надсилає лист через це з'єднання (заглушка з імітацією затримки).
     * @param sender ім'я відправника
     * @param recipient адресат
     * @param message текст листа
     */
    public void send(String sender, String recipient, String message) {
        lastRecipient = recipient;
        System.out.println("[SmtpConnection#" + id + "] send(sender='" + sender + "', recipient='"
                + recipient + "', message='" + message + "')");
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Забуває дані попереднього використання. */
    @Override
    public void reset() {
        lastRecipient = null;
    }

    @Override
    public String toString() {
        return "SmtpConnection#" + id;
    }
}
