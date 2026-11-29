package survey;

/**
 * Інтерфейс сховища опитувань.
 *
 * <p>GRASP: <b>Pure Fabrication</b> - штучний клас, якого немає в предметній
 * області; <b>Indirection</b> - посередник між контролером і способом
 * зберігання; <b>Protected Variations</b> - заміна сховища не зачепить
 * контролер.</p>
 */
public interface SurveyRepository {
    /**
     * Зберігає опитування.
     * @param survey опитування
     */
    void save(Survey survey);

    /**
     * @param surveyId ідентифікатор опитування
     * @return знайдене опитування
     */
    Survey get(int surveyId);

    /** @return новий унікальний ідентифікатор опитування */
    int nextId();
}
