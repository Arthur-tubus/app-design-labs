package survey;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Універсальний пул об'єктів обмеженого розміру.
 *
 * <p>Шаблон <b>Object Pool</b>, роль: <em>ReusablePool</em>. Навіщо:
 * створення об'єкта (наприклад, з'єднання з поштовим сервером) дороге, тож
 * замість створення на кожну потребу об'єкти беруться з пулу й повертаються
 * назад.</p>
 *
 * <p>Особливості реалізації:</p>
 * <ul>
 *   <li><b>ліниве створення</b>: нові об'єкти створюються лише тоді, коли
 *       вільних немає і ліміт {@code maxSize} не вичерпано;</li>
 *   <li><b>обмеження розміру</b>: коли всі об'єкти зайняті, клієнт чекає
 *       звільнення до таймауту, а потім отримує
 *       {@link IllegalStateException};</li>
 *   <li><b>потокобезпечність</b>: усі операції синхронізовано, очікування
 *       реалізовано через {@code wait/notifyAll};</li>
 *   <li><b>захист від помилок</b>: повернути в пул можна лише об'єкт, узятий
 *       із цього пулу, і лише один раз; перед поверненням викликається
 *       {@link Poolable#reset()}.</li>
 * </ul>
 *
 * @param <T> тип об'єктів пулу
 */
public class ObjectPool<T extends Poolable> {
    private final Supplier<T> factory;
    private final int maxSize;
    private final Deque<T> idle = new ArrayDeque<>();
    private final Set<T> inUse = Collections.newSetFromMap(new IdentityHashMap<>());
    private int created = 0;

    /**
     * @param factory спосіб створення нового об'єкта
     * @param maxSize максимальна кількість об'єктів у пулі
     */
    public ObjectPool(Supplier<T> factory, int maxSize) {
        this.factory = factory;
        this.maxSize = maxSize;
    }

    /**
     * Бере об'єкт із пулу: вільний, новий або (за браком місця) чекає.
     * @param timeoutMillis скільки мілісекунд чекати на вільний об'єкт
     * @return об'єкт, що належить викликачеві до виклику {@link #release(Poolable)}
     * @throws InterruptedException якщо потік перервали під час очікування
     * @throws IllegalStateException якщо за таймаут жоден об'єкт не звільнився
     */
    public synchronized T acquire(long timeoutMillis) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutMillis;
        while (true) {
            if (!idle.isEmpty()) {
                T item = idle.pop();
                inUse.add(item);
                System.out.println("[ObjectPool] acquire -> " + item + " (повторне використання, "
                        + stats() + ")");
                return item;
            }
            if (created < maxSize) {
                T item = factory.get();
                created++;
                inUse.add(item);
                System.out.println("[ObjectPool] acquire -> " + item + " (нове, " + stats() + ")");
                return item;
            }
            long left = deadline - System.currentTimeMillis();
            if (left <= 0) {
                throw new IllegalStateException("Пул вичерпано: усі " + maxSize
                        + " об'єкти зайняті (" + stats() + ")");
            }
            wait(left);
        }
    }

    /**
     * Повертає об'єкт у пул і будить тих, хто чекає.
     * @param item об'єкт, узятий із цього пулу
     * @throws IllegalArgumentException якщо об'єкт не з цього пулу або вже повернутий
     */
    public synchronized void release(T item) {
        if (!inUse.remove(item)) {
            throw new IllegalArgumentException("Об'єкт не належить цьому пулу або вже повернутий: " + item);
        }
        item.reset();
        idle.push(item);
        System.out.println("[ObjectPool] release <- " + item + " (" + stats() + ")");
        notifyAll();
    }

    /** @return кількість об'єктів, створених за весь час (не більше {@code maxSize}) */
    public synchronized int getCreatedCount() { return created; }

    private String stats() {
        return "вільних=" + idle.size() + ", зайнятих=" + inUse.size() + ", створено=" + created;
    }
}
