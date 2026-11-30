package survey;

import java.util.List;

/**
 * Творець запитань з кількома відповідями.
 *
 * <p>Factory Method: роль <em>ConcreteCreator</em>; продукт -
 * {@link MultipleChoiceQuestion}.</p>
 */
public class MultipleChoiceQuestionCreator extends QuestionCreator {
    private final List<String> options;

    /**
     * @param text текст запитання
     * @param options варіанти відповіді
     * @param required чи обов'язкове запитання
     */
    public MultipleChoiceQuestionCreator(String text, List<String> options, boolean required) {
        super(text, required);
        this.options = options;
    }

    @Override
    protected Question createQuestion(int questionId) {
        return new MultipleChoiceQuestion(questionId, text, options, required);
    }
}
