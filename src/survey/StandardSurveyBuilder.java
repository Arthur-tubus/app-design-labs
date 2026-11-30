package survey;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;

/**
 * Будівельник, що збирає готове {@link Survey}.
 *
 * <p>Builder: роль <em>ConcreteBuilder</em>, продукт - {@link Survey}.
 * Особливості реалізації:</p>
 * <ul>
 *   <li>нічого не створює, доки не викликано {@link #build()}: кроки лише
 *       накопичують дані;</li>
 *   <li>{@link #build()} перевіряє інваріанти (непорожня назва, хоча б одне
 *       запитання), тож неповне опитування неможливо отримати;</li>
 *   <li>ідентифікатор опитування видає переданий {@link IntSupplier}
 *       (наприклад, {@code repository::nextId}), тому будівельник не залежить
 *       від конкретного сховища (DIP, ЛР2).</li>
 * </ul>
 */
public class StandardSurveyBuilder implements SurveyBuilder<Survey> {
    private final IntSupplier idSupplier;
    private String title;
    private final List<QuestionFactory> questions = new ArrayList<>();

    /**
     * @param idSupplier джерело ідентифікаторів опитувань
     */
    public StandardSurveyBuilder(IntSupplier idSupplier) {
        this.idSupplier = idSupplier;
    }

    @Override
    public SurveyBuilder<Survey> title(String title) {
        System.out.println("[StandardSurveyBuilder] title(title='" + title + "')");
        this.title = title;
        return this;
    }

    @Override
    public SurveyBuilder<Survey> question(QuestionFactory factory) {
        System.out.println("[StandardSurveyBuilder] question(" + factory.getClass().getSimpleName() + ")");
        questions.add(factory);
        return this;
    }

    @Override
    public Survey build() {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalStateException("Не задано назву опитування");
        }
        if (questions.isEmpty()) {
            throw new IllegalStateException("Опитування має містити хоча б одне запитання");
        }
        Survey survey = new Survey(idSupplier.getAsInt(), title);
        for (QuestionFactory factory : questions) {
            survey.addQuestion(factory);
        }
        System.out.println("[StandardSurveyBuilder] build() -> Survey '" + title + "', запитань: "
                + questions.size());
        title = null;
        questions.clear();
        return survey;
    }
}
