package survey;

/**
 * Сповіщення електронною поштою через пул з'єднань.
 *
 * <p>Object Pool: роль <em>Client</em>. Для кожного сповіщення бере з'єднання
 * з {@link ObjectPool} і <b>завжди</b> повертає його в блоці
 * {@code finally}, навіть якщо надсилання завершилось помилкою, тож
 * з'єднання не «протікають».</p>
 *
 * <p>Реалізує {@link Notifier}, тому підставляється замість будь-якого
 * іншого каналу без змін у {@link SurveyController} (LSP і DIP з ЛР2).</p>
 */
public class PooledEmailNotifier implements Notifier {
    private static final long WAIT_MILLIS = 2000;
    private final ObjectPool<SmtpConnection> pool;

    /**
     * @param pool пул з'єднань із поштовим сервером
     */
    public PooledEmailNotifier(ObjectPool<SmtpConnection> pool) {
        this.pool = pool;
    }

    @Override
    public void notify(String recipient, String message) {
        SmtpConnection connection;
        try {
            connection = pool.acquire(WAIT_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Очікування з'єднання перервано", e);
        }
        try {
            connection.send(SurveySettings.getInstance().getSenderName(), recipient, message);
        } finally {
            pool.release(connection);
        }
    }
}
