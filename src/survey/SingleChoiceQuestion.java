package survey;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Запитання з вибором однієї відповіді зі списку.
 *
 * <p>GRASP: <b>Polymorphism</b>. Prototype (ЛР3): роль <em>ConcretePrototype</em>;
 * список варіантів копіюється, а не розділяється з оригіналом.</p>
 */
public class SingleChoiceQuestion extends Question {
    /** Допустимі варіанти відповіді (власний список запитання). */
    private final List<String> options;

    /**
     * @param questionId ідентифікатор
     * @param text текст запитання
     * @param options допустимі варіанти (список копіюється)
     * @param required чи обов'язкове запитання
     */
    public SingleChoiceQuestion(int questionId, String text, List<String> options, boolean required) {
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

    /** Глибока копія: новий список варіантів. */
    @Override
    public Question copyWithId(int newQuestionId) {
        return new SingleChoiceQuestion(newQuestionId, text, options, required);
    }
}
