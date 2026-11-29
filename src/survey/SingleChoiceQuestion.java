package survey;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Запитання з вибором однієї відповіді зі списку.
 *
 * <p>GRASP: <b>Polymorphism</b> - конкретна реалізація {@link Question}.</p>
 */
public class SingleChoiceQuestion extends Question {
    /** Допустимі варіанти відповіді. */
    private final List<String> options;

    /**
     * @param questionId ідентифікатор
     * @param text текст запитання
     * @param options допустимі варіанти
     * @param required чи обов'язкове запитання
     */
    public SingleChoiceQuestion(int questionId, String text, List<String> options, boolean required) {
        super(questionId, text, required);
        this.options = options;
    }

    /** Допустимий лише один із варіантів списку. */
    @Override
    public boolean validate(Object value) {
        return value instanceof String && options.contains(value);
    }

    /** Кількість голосів за кожен варіант. */
    @Override
    public Map<String, Object> summarize(List<Object> values) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (String option : options) {
            long count = values.stream().filter(option::equals).count();
            result.put(option, count);
        }
        return result;
    }
}
