package survey;

import java.util.Objects;

/**
 * Творець запитань: основа шаблону <b>Factory Method</b>.
 *
 * <p>Ролі в шаблоні:</p>
 * <ul>
 *   <li><em>Creator</em> - цей клас. Містить спільну логіку {@link #create(int)}
 *       і оголошує <b>фабричний метод</b> {@link #createQuestion(int)};</li>
 *   <li><em>ConcreteCreator</em> - підкласи ({@link SingleChoiceQuestionCreator},
 *       {@link RatingQuestionCreator} тощо), що вирішують, <em>який саме</em>
 *       клас запитання створити;</li>
 *   <li><em>Product</em> - {@link Question}.</li>
 * </ul>
 *
 * <p>Клас реалізує {@link QuestionFactory} з ЛР2, тому творця можна передати
 * прямо в {@link Survey#addQuestion(QuestionFactory)}. Так {@link Survey}
 * лишається незмінним (OCP): новий тип запитання потребує нового підкласу
 * творця, а не змін у наявному коді.</p>
 *
 * <p>Особливість реалізації: {@link #create(int)} фінальний і виконує спільні
 * кроки (перевірку результату, повідомлення), а підкласи відповідають лише за
 * вибір класу продукту.</p>
 */
public abstract class QuestionCreator implements QuestionFactory {
    /** Текст запитання, яке створюватиме цей творець. */
    protected final String text;
    /** Чи буде створене запитання обов'язковим. */
    protected final boolean required;

    /**
     * @param text текст запитання
     * @param required чи обов'язкове запитання
     */
    protected QuestionCreator(String text, boolean required) {
        this.text = text;
        this.required = required;
    }

    /**
     * <b>Фабричний метод</b>: створює конкретний тип запитання.
     * @param questionId ідентифікатор, виданий опитуванням
     * @return нове запитання; не може бути {@code null}
     */
    protected abstract Question createQuestion(int questionId);

    /**
     * Спільний алгоритм створення: викликає фабричний метод і виконує
     * однакові для всіх типів кроки.
     * @param questionId ідентифікатор запитання
     * @return створене запитання
     */
    @Override
    public final Question create(int questionId) {
        Question question = Objects.requireNonNull(createQuestion(questionId),
                "Фабричний метод не повинен повертати null");
        System.out.println("[" + getClass().getSimpleName() + "] create(questionId=" + questionId
                + ") -> " + question.getClass().getSimpleName());
        return question;
    }
}
