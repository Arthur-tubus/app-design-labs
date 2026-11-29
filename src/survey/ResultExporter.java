package survey;

import java.util.Map;

/**
 * Інтерфейс експорту підсумків опитування.
 *
 * <p>GRASP: <b>Protected Variations</b> - формат експорту прихований за
 * інтерфейсом, новий формат - це новий клас; <b>Pure Fabrication</b> -
 * експорт не є відповідальністю {@link Survey}.</p>
 */
public interface ResultExporter {
    /**
     * Формує звіт.
     * @param title назва опитування
     * @param summary підсумки: запитання - показники
     * @return текст звіту у відповідному форматі
     */
    String export(String title, Map<String, Map<String, Object>> summary);
}
