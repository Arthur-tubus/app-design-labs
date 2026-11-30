package survey;

import java.util.Arrays;

/**
 * Розпорядник: знає готові «рецепти» опитувань і керує послідовністю кроків
 * будівельника.
 *
 * <p>Builder: роль <em>Director</em>. Працює лише з інтерфейсом
 * {@link SurveyBuilder}, тому не знає, що саме будується (опитування чи
 * конспект). Новий рецепт додається методом тут, а новий вид результату -
 * новим будівельником; обидва без змін в іншому коді (OCP).</p>
 */
public class SurveyDirector {
    /**
     * Рецепт «відгук про курс».
     * @param builder будь-який будівельник опитування
     */
    public void buildCourseFeedback(SurveyBuilder<?> builder) {
        builder.title("Відгук про курс")
                .question(new SingleChoiceQuestionCreator("Ваш курс?", Arrays.asList("1", "2", "3", "4"), true))
                .question(new MultipleChoiceQuestionCreator("Що покращити?",
                        Arrays.asList("Розклад", "Аудиторії", "Матеріали"), true))
                .question(new RatingQuestionCreator("Оцініть якість викладання", true))
                .question(new TextQuestionCreator("Ваші побажання", false))
                .question(new YesNoQuestionCreator("Порекомендуєте курс іншим?", true));
    }

    /**
     * Рецепт «експрес-опитування» з двох запитань.
     * @param builder будь-який будівельник опитування
     */
    public void buildQuickPoll(SurveyBuilder<?> builder) {
        builder.title("Експрес-опитування")
                .question(new YesNoQuestionCreator("Чи зрозуміла сьогоднішня тема?", true))
                .question(new RatingQuestionCreator("Оцініть темп заняття", true));
    }
}
