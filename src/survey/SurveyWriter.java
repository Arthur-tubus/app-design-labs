package survey;

/**
 * Лише запис опитувань у сховище та видача ідентифікаторів.
 *
 * <p>SOLID: <b>ISP</b> - вузький інтерфейс для клієнтів, яким потрібен тільки
 * запис.</p>
 */
public interface SurveyWriter {
    /**
     * Зберігає опитування.
     * @param survey опитування
     */
    void save(Survey survey);

    /** @return новий унікальний ідентифікатор опитування */
    int nextId();
}
