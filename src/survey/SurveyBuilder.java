package survey;

/**
 * Інтерфейс будівельника опитування: кроки покрокового складання.
 *
 * <p>Шаблон <b>Builder</b>, роль: <em>Builder</em>. Оголошує кроки
 * ({@link #title(String)}, {@link #question(QuestionFactory)}) і завершальний
 * {@link #build()}. Інтерфейс узагальнений за типом результату {@code R}, тому
 * <em>той самий процес</em> складання дає різні подання: готове
 * {@link Survey} ({@link StandardSurveyBuilder}) або текстовий конспект
 * ({@link OutlineSurveyBuilder}).</p>
 *
 * <p>Кроки повертають будівельника, тож їх можна ланцюжити (fluent-стиль).
 * Послідовністю кроків керує {@link SurveyDirector}.</p>
 *
 * @param <R> тип результату складання
 */
public interface SurveyBuilder<R> {
    /**
     * Задає назву опитування.
     * @param title назва
     * @return цей будівельник
     */
    SurveyBuilder<R> title(String title);

    /**
     * Додає запитання, створюване фабрикою (див. {@link QuestionCreator}).
     * @param factory фабрика запитання
     * @return цей будівельник
     */
    SurveyBuilder<R> question(QuestionFactory factory);

    /**
     * Завершує складання, перевіряє коректність і повертає результат.
     * Після виклику будівельник готовий до нового складання.
     * @return готовий результат
     * @throws IllegalStateException якщо не задано назву або немає запитань
     */
    R build();
}
