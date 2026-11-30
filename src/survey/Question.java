package survey;

import java.util.List;
import java.util.Map;

/**
 * Абстрактне запитання анкети - корінь ієрархії поліморфізму.
 *
 * <p>GRASP (ЛР1): <b>Polymorphism</b> - підкласи по-різному реалізують
 * {@link #validate(Object)} та {@link #summarize(List)};
 * <b>Information Expert</b> - запитання саме знає свої обмеження.</p>
 *
 * <p>SOLID (ЛР2): <b>OCP</b> - нові типи запитань додаються як нові підкласи.
 * <b>LSP</b> - {@code validate} ніколи не кидає винятків і повертає
 * {@code false} для {@code null} та значень чужого типу; {@code summarize}
 * повертає непорожній результат навіть для порожнього списку (перевіряє
 * {@link QuestionContractVerifier}).</p>
 *
 * <p>Шаблон <b>Prototype</b> (ЛР3): роль <em>Prototype</em>. Запитання
 * реалізує {@link Prototype} і вміє копіювати себе, не розкриваючи свого
 * конкретного типу. Кожен підклас реалізує
 * {@link #copyWithId(int)} як <b>глибоку</b> копію (власні списки варіантів
 * тощо), тож зміна копії не зачіпає оригінал.</p>
 */
public abstract class Question implements Prototype<Question> {
    /** Ідентифікатор запитання в межах опитування. */
    protected final int questionId;
    /** Текст запитання. */
    protected final String text;
    /** Чи є запитання обов'язковим. */
    protected final boolean required;

    /**
     * Створює запитання.
     * @param questionId ідентифікатор запитання
     * @param text текст запитання
     * @param required чи обов'язкове запитання
     */
    protected Question(int questionId, String text, boolean required) {
        this.questionId = questionId;
        this.text = text;
        this.required = required;
    }

    /**
     * Перевіряє допустимість відповіді.
     * @param value відповідь респондента
     * @return {@code true}, якщо відповідь коректна
     */
    public abstract boolean validate(Object value);

    /**
     * Будує підсумок за відповідями респондентів.
     * @param values список відповідей на це запитання
     * @return підсумок у вигляді пар «ключ - значення»
     */
    public abstract Map<String, Object> summarize(List<Object> values);

    /**
     * Створює глибоку копію запитання з новим ідентифікатором. Саме цей метод
     * підкласи реалізують для шаблону Prototype; він потрібен, бо
     * ідентифікатор запитання унікальний у межах опитування.
     * @param newQuestionId ідентифікатор копії
     * @return незалежна копія того ж типу
     */
    public abstract Question copyWithId(int newQuestionId);

    /**
     * Глибока копія з тим самим ідентифікатором.
     * @return незалежна копія того ж типу
     */
    @Override
    public Question copy() {
        return copyWithId(questionId);
    }

    /** @return ідентифікатор запитання */
    public int getQuestionId() { return questionId; }

    /** @return текст запитання */
    public String getText() { return text; }

    /** @return {@code true}, якщо запитання обов'язкове */
    public boolean isRequired() { return required; }

    /** @return короткий опис запитання для виводу в консоль */
    public String describe() {
        return "[" + questionId + (required ? "*" : "") + "] " + text
                + " (" + getClass().getSimpleName() + ")";
    }
}
