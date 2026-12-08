package survey;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Фабрика пристосуванців: видає один спільний {@link Choice} на кожен
 * унікальний варіант відповіді.
 *
 * <p>Шаблон <b>Flyweight</b>, роль: <em>FlyweightFactory</em>. Тримає кеш
 * {@code ключ → Choice}: при першому запиті створює об'єкт, при наступних
 * повертає той самий. Для порівняння ведуться лічильники запитів і реально
 * створених об'єктів.</p>
 *
 * <p>Потокобезпечна: {@link ConcurrentHashMap#computeIfAbsent} гарантує, що для
 * одного ключа об'єкт створиться один раз навіть при одночасних запитах.</p>
 */
public class ChoiceFactory {
    private final Map<String, Choice> cache = new ConcurrentHashMap<>();
    private final AtomicInteger requests = new AtomicInteger();
    private final AtomicInteger created = new AtomicInteger();

    /**
     * Повертає спільний об'єкт для варіанта відповіді. Варіанти, що
     * відрізняються лише пробілами й регістром, вважаються однаковими.
     * @param label текст варіанта
     * @return спільний {@link Choice}
     */
    public Choice get(String label) {
        requests.incrementAndGet();
        String key = label.trim().toLowerCase();
        return cache.computeIfAbsent(key, k -> {
            created.incrementAndGet();
            System.out.println("[ChoiceFactory] створено Choice '" + label.trim() + "'");
            return new Choice(label.trim(), k);
        });
    }

    /** @return скільки разів просили об'єкт */
    public int getRequestCount() { return requests.get(); }

    /** @return скільки різних об'єктів реально створено */
    public int getCreatedCount() { return created.get(); }
}
