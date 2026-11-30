package survey;

/**
 * Творець запитань «так / ні».
 *
 * <p>Factory Method: роль <em>ConcreteCreator</em>; продукт -
 * {@link YesNoQuestion}.</p>
 */
public class YesNoQuestionCreator extends QuestionCreator {
    /**
     * @param text текст запитання
     * @param required чи обов'язкове запитання
     */
    public YesNoQuestionCreator(String text, boolean required) {
        super(text, required);
    }

    @Override
    protected Question createQuestion(int questionId) {
        return new YesNoQuestion(questionId, text, required);
    }
}
