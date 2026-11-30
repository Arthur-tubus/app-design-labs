package survey;

/**
 * Лише читання опитувань зі сховища.
 *
 * <p>SOLID: <b>ISP</b> - вузький інтерфейс для клієнтів, яким потрібне тільки
 * читання (наприклад, {@link ReportService}). Вони не залежать від методів
 * запису, які їм не потрібні.</p>
 */
public interface SurveyReader {
    /**
     * @param surveyId ідентифікатор опитування
     * @return знайдене опитування
     */
    Survey get(int surveyId);
}
