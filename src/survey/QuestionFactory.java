package survey;

/**
 * Фабрика запитання: створює запитання за виданим опитуванням ідентифікатором.
 *
 * <p>SOLID: <b>OCP</b> - {@link Survey#addQuestion(QuestionFactory)} приймає
 * будь-яку фабрику, тому новий тип запитання додається без зміни класу
 * {@link Survey}. <b>DIP</b> - {@link Survey} залежить від цієї абстракції, а не
 * від конкретних класів запитань.</p>
 *
 * <p>Інтерфейс функціональний, тож фабрику можна задавати лямбдою:
 * {@code id -> new RatingQuestion(id, "Оцінка", 1, 5, true)}.</p>
 */
@FunctionalInterface
public interface QuestionFactory {
    /**
     * Створює запитання.
     * @param questionId ідентифікатор, який призначає опитування
     * @return нове запитання
     */
    Question create(int questionId);
}
