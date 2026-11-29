package survey;

/**
 * Відповідь респондента на одне запитання.
 *
 * <p>Створюється об'єктом {@link Response} (GRASP: <b>Creator</b>).</p>
 */
public class Answer {
    private final int questionId;
    private final Object value;

    /**
     * @param questionId ідентифікатор запитання
     * @param value значення відповіді
     */
    public Answer(int questionId, Object value) {
        this.questionId = questionId;
        this.value = value;
    }

    /** @return ідентифікатор запитання */
    public int getQuestionId() { return questionId; }

    /** @return значення відповіді */
    public Object getValue() { return value; }
}
