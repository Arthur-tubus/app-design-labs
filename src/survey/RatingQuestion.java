package survey;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Запитання з оцінкою за цілою шкалою (наприклад, 1-5).
 *
 * <p>GRASP: <b>Polymorphism</b> - конкретна реалізація {@link Question}.
 * Prototype (ЛР3): <b>ConcretePrototype</b>.</p>
 */
public class RatingQuestion extends Question {
    /** Мінімальна оцінка. */
    private final int min;
    /** Максимальна оцінка. */
    private final int max;

    /**
     * @param questionId ідентифікатор
     * @param text текст запитання
     * @param min мінімальна оцінка
     * @param max максимальна оцінка
     * @param required чи обов'язкове запитання
     */
    public RatingQuestion(int questionId, String text, int min, int max, boolean required) {
        super(questionId, text, required);
        this.min = min;
        this.max = max;
    }

    /** Допустиме ціле число в межах шкали. */
    @Override
    public boolean validate(Object value) {
        return value instanceof Integer && (Integer) value >= min && (Integer) value <= max;
    }

    /** Середня оцінка та кількість відповідей. */
    @Override
    public Map<String, Object> summarize(List<Object> values) {
        double avg = values.stream().mapToInt(v -> (Integer) v).average().orElse(0.0);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("average", Math.round(avg * 100.0) / 100.0);
        result.put("count", values.size());
        return result;
    }

    /** Копія зі своєю шкалою оцінок. */
    @Override
    public Question copyWithId(int newQuestionId) {
        return new RatingQuestion(newQuestionId, text, min, max, required);
    }
}
