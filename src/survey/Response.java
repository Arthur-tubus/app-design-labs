package survey;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Заповнена анкета одного респондента; агрегує {@link Answer}.
 *
 * <p>GRASP: <b>Creator</b> - {@link #addAnswer(int, Object)} створює
 * {@link Answer}, бо Response їх агрегує. <b>Information Expert</b> -
 * Response знає свої відповіді.</p>
 */
public class Response {
    private final int responseId;
    private final int surveyId;
    private final Respondent respondent;
    private final Map<Integer, Answer> answers = new LinkedHashMap<>();

    /**
     * @param responseId ідентифікатор відповіді-сесії
     * @param surveyId ідентифікатор опитування
     * @param respondent респондент
     */
    public Response(int responseId, int surveyId, Respondent respondent) {
        this.responseId = responseId;
        this.surveyId = surveyId;
        this.respondent = respondent;
    }

    /**
     * Створює й зберігає відповідь на запитання.
     * @param questionId ідентифікатор запитання
     * @param value значення відповіді
     * @return створена відповідь
     */
    public Answer addAnswer(int questionId, Object value) {
        Answer answer = new Answer(questionId, value);
        answers.put(questionId, answer);
        return answer;
    }

    /**
     * @param questionId ідентифікатор запитання
     * @return значення відповіді або {@code null}, якщо відповіді немає
     */
    public Object getValue(int questionId) {
        Answer answer = answers.get(questionId);
        return answer == null ? null : answer.getValue();
    }

    /** @return ідентифікатор відповіді-сесії */
    public int getResponseId() { return responseId; }

    /** @return ідентифікатор опитування */
    public int getSurveyId() { return surveyId; }

    /** @return респондент */
    public Respondent getRespondent() { return respondent; }
}
