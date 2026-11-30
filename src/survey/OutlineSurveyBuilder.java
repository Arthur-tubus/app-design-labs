package survey;

import java.util.ArrayList;
import java.util.List;

/**
 * Будівельник, що замість опитування видає його текстовий конспект.
 *
 * <p>Builder: роль <em>ConcreteBuilder</em> з іншим продуктом
 * ({@link String}). Показує головну ідею шаблону: {@link SurveyDirector} і
 * процес складання ті самі, а подання результату інше.</p>
 */
public class OutlineSurveyBuilder implements SurveyBuilder<String> {
    private String title;
    private final List<QuestionFactory> questions = new ArrayList<>();

    @Override
    public SurveyBuilder<String> title(String title) {
        System.out.println("[OutlineSurveyBuilder] title(title='" + title + "')");
        this.title = title;
        return this;
    }

    @Override
    public SurveyBuilder<String> question(QuestionFactory factory) {
        System.out.println("[OutlineSurveyBuilder] question(" + factory.getClass().getSimpleName() + ")");
        questions.add(factory);
        return this;
    }

    @Override
    public String build() {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalStateException("Не задано назву опитування");
        }
        if (questions.isEmpty()) {
            throw new IllegalStateException("Опитування має містити хоча б одне запитання");
        }
        StringBuilder sb = new StringBuilder("Опитування «").append(title).append("»");
        int id = 1;
        for (QuestionFactory factory : questions) {
            sb.append("\n  ").append(factory.create(id++).describe());
        }
        title = null;
        questions.clear();
        return sb.toString();
    }
}
