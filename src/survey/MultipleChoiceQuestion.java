package survey;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Запитання з вибором кількох відповідей зі списку.
 *
 * <p>GRASP: <b>Polymorphism</b>. Prototype (ЛР3): роль <em>ConcretePrototype</em>;
 * список варіантів копіюється, а не розділяється з оригіналом.</p>
 */
public class MultipleChoiceQuestion extends Question {
    /** Допустимі варіанти відповіді (власний список запитання). */
    private final List<String> options;

    /**
     * @param questionId ідентифікатор
     * @param text текст запитання
     * @param options допустимі варіанти (список копіюється)
     * @param required чи обов'язкове запитання
     */
    public MultipleChoiceQuestion(int questionId, String text, List<String> options, boolean required) {
        super(questionId, text, required);
        this.options = new ArrayList<>(options);
    }

    /**
     * Додає варіант відповіді (наприклад, у копії шаблону).
     * @param option новий варіант
     */
    public void addOption(String option) {
        options.add(option);
    }

    /** @return незмінний перегляд варіантів відповіді */
    public List<String> getOptions() {
        return Collections.unmodifiableList(options);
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

    /** Глибока копія: новий список варіантів. */
    @Override
    public Question copyWithId(int newQuestionId) {
        return new MultipleChoiceQuestion(newQuestionId, text, options, required);
    }
}
