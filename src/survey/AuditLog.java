package survey;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Журнал подій системи (публікація, прийняття анкет, створення з шаблону).
 *
 * <p>Шаблон <b>Singleton</b>, реалізація через {@code enum}: єдиний елемент
 * {@link #INSTANCE}. Це найпростіший спосіб, який Java гарантує сам:
 * екземпляр єдиний навіть при серіалізації й рефлексії, а створення
 * безпечне для потоків.</p>
 *
 * <p>Разом із {@link SurveySettings} показує два різні способи реалізації
 * одного шаблону.</p>
 */
public enum AuditLog {
    /** Єдиний екземпляр журналу. */
    INSTANCE;

    private final List<String> events = new CopyOnWriteArrayList<>();

    /**
     * Записує подію (заглушка з виводом у консоль).
     * @param event опис події
     */
    public void record(String event) {
        System.out.println("[AuditLog] record(event='" + event + "')");
        events.add(event);
    }

    /** @return незмінний перелік записаних подій */
    public List<String> getEvents() {
        return Collections.unmodifiableList(events);
    }
}
