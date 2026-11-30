package survey;

/**
 * Творець запитань з вільною відповіддю.
 *
 * <p>Factory Method: роль <em>ConcreteCreator</em>; продукт -
 * {@link TextQuestion}. Максимальна довжина береться зі спільних налаштувань
 * {@link SurveySettings}.</p>
 */
public class TextQuestionCreator extends QuestionCreator {
    /**
     * @param text текст запитання
     * @param required чи обов'язкове запитання
     */
    public TextQuestionCreator(String text, boolean required) {
        super(text, required);
    }

    @Override
    protected Question createQuestion(int questionId) {
        return new TextQuestion(questionId, text,
                SurveySettings.getInstance().getDefaultMaxTextLength(), required);
    }
}
