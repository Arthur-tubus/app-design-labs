package survey;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Fluent-будівельник анкети респондента.
 *
 * <p>Шаблон <b>Builder</b> (варіант без розпорядника): замість серії викликів
 * {@code controller.answer(...)} відповіді збираються ланцюжком, а
 * {@link #build()} створює {@link Response} за один раз.</p>
 *
 * <p>Особливості: {@link #answer(int, Object)} одразу відхиляє відповідь на
 * неіснуюче запитання, а {@link #build()} не дозволяє будувати анкету до
 * опублікованого опитування. Коректність самих значень, як і раніше,
 * перевіряє {@link ResponseValidator} (SRP, ЛР2).</p>
 */
public class ResponseBuilder {
    private final Survey survey;
    private final Respondent respondent;
    private final Map<Integer, Object> answers = new LinkedHashMap<>();

    /**
     * @param survey опитування, яке проходить респондент
     * @param respondent респондент
     */
    public ResponseBuilder(Survey survey, Respondent respondent) {
        this.survey = survey;
        this.respondent = respondent;
    }

    /**
     * Додає відповідь на запитання.
     * @param questionId ідентифікатор запитання
     * @param value значення відповіді
     * @return цей будівельник
     * @throws IllegalArgumentException якщо в опитуванні немає такого запитання
     */
    public ResponseBuilder answer(int questionId, Object value) {
        boolean exists = survey.getQuestions().stream().anyMatch(q -> q.getQuestionId() == questionId);
        if (!exists) {
            throw new IllegalArgumentException("У опитуванні немає запитання " + questionId);
        }
        answers.put(questionId, value);
        return this;
    }

    /**
     * Створює анкету з накопичених відповідей.
     * @return нова {@link Response}
     * @throws IllegalStateException якщо опитування не опубліковано
     */
    public Response build() {
        if (!survey.isPublished()) {
            throw new IllegalStateException("Опитування ще не опубліковано");
        }
        Response response = survey.startResponse(respondent);
        answers.forEach(response::addAnswer);
        System.out.println("[ResponseBuilder] build() -> Response для " + respondent.getName()
                + ", відповідей: " + answers.size());
        return response;
    }
}
