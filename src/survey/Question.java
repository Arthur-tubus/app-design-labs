package survey;

import java.util.List;
import java.util.Map;

/**
 * Абстрактне запитання анкети - корінь ієрархії поліморфізму.
 *
 * <p>GRASP: <b>Polymorphism</b> - підкласи по-різному реалізують
 * {@link #validate(Object)} та {@link #summarize(List)}.
 * <b>Information Expert</b> - запитання саме знає свої обмеження,
 * тому саме перевіряє відповідь.</p>
 *
 * <p>SOLID (ЛР2): <b>OCP</b> - нові типи запитань додаються як нові підкласи
 * без змін у решті системи (див. {@link YesNoQuestion}). <b>LSP</b> - контракт
 * для всіх підкласів: {@code validate} ніколи не кидає винятків і повертає
 * {@code false} для {@code null} та значень чужого типу; {@code summarize}
 * повертає непорожній результат навіть для порожнього списку. Дотримання
 * перевіряє {@link QuestionContractVerifier}.</p>
 */
public abstract class Question {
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
