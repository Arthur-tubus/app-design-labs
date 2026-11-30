package survey;

/**
 * Творець запитань-оцінок.
 *
 * <p>Factory Method: роль <em>ConcreteCreator</em>; продукт -
 * {@link RatingQuestion}. Якщо шкала не задана, береться зі спільних
 * налаштувань {@link SurveySettings}.</p>
 */
public class RatingQuestionCreator extends QuestionCreator {
    private final int min;
    private final int max;

    /**
     * Творець зі шкалою за замовчуванням з {@link SurveySettings}.
     * @param text текст запитання
     * @param required чи обов'язкове запитання
     */
    public RatingQuestionCreator(String text, boolean required) {
        this(text, SurveySettings.getInstance().getRatingMin(),
                SurveySettings.getInstance().getRatingMax(), required);
    }

    /**
     * @param text текст запитання
     * @param min мінімальна оцінка
     * @param max максимальна оцінка
     * @param required чи обов'язкове запитання
     */
    public RatingQuestionCreator(String text, int min, int max, boolean required) {
        super(text, required);
        this.min = min;
        this.max = max;
    }

    @Override
    protected Question createQuestion(int questionId) {
        return new RatingQuestion(questionId, text, min, max, required);
    }
}
