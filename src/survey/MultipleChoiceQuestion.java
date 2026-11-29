package survey;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Запитання з вибором кількох відповідей зі списку.
 *
 * <p>GRASP: <b>Polymorphism</b> - конкретна реалізація {@link Question}.</p>
 */
public class MultipleChoiceQuestion extends Question {
    /** Допустимі варіанти відповіді. */
    private final List<String> options;

    /**
     * @param questionId ідентифікатор
     * @param text текст запитання
     * @param options допустимі варіанти
     * @param required чи обов'язкове запитання
     */
    public MultipleChoiceQuestion(int questionId, String text, List<String> options, boolean required) {
        super(questionId, text, required);
        this.options = options;
    }

    /** Допустимий непорожній список, усі елементи якого є серед варіантів. */
    @Override
    public boolean validate(Object value) {
        if (!(value instanceof List)) {
            return false;
        }
        List<?> list = (List<?>) value;
        return !list.isEmpty() && options.containsAll(list);
    }

    /** Кількість виборів кожного варіанта. */
    @Override
    public Map<String, Object> summarize(List<Object> values) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (String option : options) {
            long count = values.stream().filter(v -> ((List<?>) v).contains(option)).count();
            result.put(option, count);
        }
        return result;
    }
}
