package survey;

/**
 * Окреме запитання як лист дерева.
 *
 * <p>Composite: роль <em>Leaf</em>. Не має нащадків, тому кожну операцію
 * виконує сам: рахує себе як одне запитання, повідомляє власний час.</p>
 *
 * <p>Розгортаючи дерево в опитування, лист додає <b>копію</b> свого запитання
 * через {@link Question#copyWithId(int)} (шаблон Prototype з ЛР3), тож
 * ідентифікатор призначає опитування, а дерево можна розгортати багато разів.</p>
 */
public class QuestionNode implements SurveyComponent {
    private static final int DEFAULT_SECONDS = 15;
    private final Question question;
    private final int seconds;

    /**
     * @param question запитання (його ідентифікатор буде замінено при розгортанні)
     * @param seconds орієнтовний час відповіді в секундах
     */
    public QuestionNode(Question question, int seconds) {
        this.question = question;
        this.seconds = seconds;
    }

    /**
     * Лист з часом відповіді за замовчуванням (15 с).
     * @param question запитання
     */
    public QuestionNode(Question question) {
        this(question, DEFAULT_SECONDS);
    }

    @Override
    public String getTitle() { return question.getText(); }

    @Override
    public int countQuestions() { return 1; }

    @Override
    public int estimateSeconds() { return seconds; }

    @Override
    public void addTo(Survey survey) {
        survey.addQuestion(question::copyWithId);
    }

    @Override
    public void print(int level) {
        System.out.println(indent(level) + "• " + question.getText() + " ("
                + question.getClass().getSimpleName() + ", " + seconds + " с)");
    }

    static String indent(int level) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < level; i++) {
            sb.append("  ");
        }
        return sb.toString();
    }
}
