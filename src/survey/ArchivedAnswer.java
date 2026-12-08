package survey;

/**
 * Компактний запис відповіді в архіві.
 *
 * <p>Flyweight: роль <em>Context</em>. Зберігає <b>зовнішній стан</b>, унікальний
 * для кожного запису (респондент і запитання), та посилання на спільний
 * {@link Choice} замість власної копії тексту варіанта.</p>
 */
public class ArchivedAnswer {
    private final int respondentId;
    private final int questionId;
    private final Choice choice;

    /**
     * @param respondentId хто відповів
     * @param questionId на яке запитання
     * @param choice спільний об'єкт варіанта (не копія)
     */
    public ArchivedAnswer(int respondentId, int questionId, Choice choice) {
        this.respondentId = respondentId;
        this.questionId = questionId;
        this.choice = choice;
    }

    /** @return хто відповів */
    public int getRespondentId() { return respondentId; }

    /** @return на яке запитання */
    public int getQuestionId() { return questionId; }

    /** @return спільний об'єкт варіанта */
    public Choice getChoice() { return choice; }

    /** @return текстовий опис запису: зовнішній стан разом із внутрішнім */
    public String describe() {
        return choice.render(respondentId, questionId);
    }
}
