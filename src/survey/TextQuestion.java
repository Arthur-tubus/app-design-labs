package survey;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Запитання з вільною текстовою відповіддю.
 *
 * <p>GRASP: <b>Polymorphism</b> - конкретна реалізація {@link Question}.
 * Prototype (ЛР3): <b>ConcretePrototype</b>.</p>
 */
public class TextQuestion extends Question {
    /** Максимальна довжина відповіді. */
    private final int maxLength;

    /**
     * @param questionId ідентифікатор
     * @param text текст запитання
     * @param maxLength максимальна довжина відповіді
     * @param required чи обов'язкове запитання
     */
    public TextQuestion(int questionId, String text, int maxLength, boolean required) {
        super(questionId, text, required);
        this.maxLength = maxLength;
    }

    /** Допустимий непорожній рядок не довший за максимум. */
    @Override
    public boolean validate(Object value) {
        return value instanceof String && !((String) value).isEmpty()
                && ((String) value).length() <= maxLength;
    }

    /** Кількість текстових відповідей. */
    @Override
    public Map<String, Object> summarize(List<Object> values) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("count", values.size());
        return result;
    }

    /** Копія з тим самим обмеженням довжини. */
    @Override
    public Question copyWithId(int newQuestionId) {
        return new TextQuestion(newQuestionId, text, maxLength, required);
    }
}
