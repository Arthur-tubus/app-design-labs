package survey;

/**
 * Варіант відповіді, спільний для всіх анкет, які його обрали.
 *
 * <p>Шаблон <b>Flyweight</b>, роль: <em>Flyweight</em>. Об'єкт зберігає лише
 * <b>внутрішній (intrinsic) стан</b>, однаковий для всіх: текст варіанта й
 * його нормалізований ключ. Він незмінний, тому безпечно ділиться між
 * мільйонами записів і потоками.</p>
 *
 * <p><b>Зовнішній (extrinsic) стан</b> (хто і на яке запитання відповів) тут
 * не зберігається: його передають параметрами в {@link #render(int, int)}
 * або тримає контекст ({@link ArchivedAnswer}).</p>
 *
 * <p>Створює об'єкти лише {@link ChoiceFactory}: конструктор прихований у
 * межах пакета, щоб ніхто не обійшов спільний кеш.</p>
 */
public final class Choice {
    private final String label;
    private final String key;

    Choice(String label, String key) {
        this.label = label;
        this.key = key;
    }

    /** @return текст варіанта в тому вигляді, у якому його вперше запитали */
    public String getLabel() { return label; }

    /** @return нормалізований ключ (без зайвих пробілів, нижній регістр) */
    public String getKey() { return key; }

    /**
     * Описує відповідь, поєднуючи внутрішній стан зі зовнішнім.
     * @param respondentId хто відповів (зовнішній стан)
     * @param questionId на яке запитання (зовнішній стан)
     * @return текстовий опис відповіді
     */
    public String render(int respondentId, int questionId) {
        return "респондент " + respondentId + ", запитання " + questionId + ": «" + label + "»";
    }
}
