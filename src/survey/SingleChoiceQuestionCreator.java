package survey;

import java.util.List;

/**
 * Творець запитань з однією відповіддю.
 *
 * <p>Factory Method: роль <em>ConcreteCreator</em>; продукт -
 * {@link SingleChoiceQuestion}.</p>
 */
public class SingleChoiceQuestionCreator extends QuestionCreator {
    private final List<String> options;

    /**
     * @param text текст запитання
     * @param options варіанти відповіді
     * @param required чи обов'язкове запитання
     */
    public SingleChoiceQuestionCreator(String text, List<String> options, boolean required) {
        super(text, required);
        this.options = options;
    }

    @Override
    protected Question createQuestion(int questionId) {
        return new SingleChoiceQuestion(questionId, text, options, required);
    }
}
