package survey;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Запитання «так / ні».
 *
 * <p>SOLID: <b>OCP</b> - новий тип запитання, доданий <em>без жодної зміни</em>
 * в {@link Survey}, {@link DefaultResponseValidator}, {@link StatisticsService}
 * чи {@link SurveyController}. <b>LSP</b> - повністю замінює базовий
 * {@link Question}, дотримуючись його контракту.</p>
 */
public class YesNoQuestion extends Question {
    /**
     * @param questionId ідентифікатор
     * @param text текст запитання
     * @param required чи обов'язкове запитання
     */
    public YesNoQuestion(int questionId, String text, boolean required) {
        super(questionId, text, required);
    }

    /** Допустиме лише значення типу {@link Boolean}. */
    @Override
    public boolean validate(Object value) {
        return value instanceof Boolean;
    }

    /** Кількість відповідей «так» і «ні». */
    @Override
    public Map<String, Object> summarize(List<Object> values) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("yes", values.stream().filter(Boolean.TRUE::equals).count());
        result.put("no", values.stream().filter(Boolean.FALSE::equals).count());
        return result;
    }

    /** Копія запитання «так / ні». */
    @Override
    public Question copyWithId(int newQuestionId) {
        return new YesNoQuestion(newQuestionId, text, required);
    }
}
