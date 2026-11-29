package survey;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Опитування: набір запитань і зібраних відповідей.
 *
 * <p>GRASP: <b>Creator</b> - Survey агрегує запитання й відповіді, тому
 * створює їх (методи {@code add*} та {@link #startResponse(Respondent)}).
 * <b>Information Expert</b> - Survey знає свої запитання, тому сам знаходить
 * проблеми у заповненій анкеті ({@link #findProblems(Response)}).</p>
 */
public class Survey {
    private final int surveyId;
    private final String title;
    private final List<Question> questions = new ArrayList<>();
    private final List<Response> responses = new ArrayList<>();
    private boolean published;
    private int nextQuestionId = 1;
    private int nextResponseId = 1;

    /**
     * @param surveyId ідентифікатор опитування
     * @param title назва опитування
     */
    public Survey(int surveyId, String title) {
        this.surveyId = surveyId;
        this.title = title;
    }

    private Question register(Question question) {
        questions.add(question);
        nextQuestionId++;
        return question;
    }

    /**
     * Створює й додає запитання з однією відповіддю.
     * @param text текст запитання
     * @param required чи обов'язкове
     * @param options варіанти відповіді
     * @return створене запитання
     */
    public Question addSingleChoice(String text, boolean required, String... options) {
        return register(new SingleChoiceQuestion(nextQuestionId, text, Arrays.asList(options), required));
    }

    /**
     * Створює й додає запитання з кількома відповідями.
     * @param text текст запитання
     * @param required чи обов'язкове
     * @param options варіанти відповіді
     * @return створене запитання
     */
    public Question addMultipleChoice(String text, boolean required, String... options) {
        return register(new MultipleChoiceQuestion(nextQuestionId, text, Arrays.asList(options), required));
    }

    /**
     * Створює й додає запитання-оцінку.
     * @param text текст запитання
     * @param min мінімальна оцінка
     * @param max максимальна оцінка
     * @param required чи обов'язкове
     * @return створене запитання
     */
    public Question addRating(String text, int min, int max, boolean required) {
        return register(new RatingQuestion(nextQuestionId, text, min, max, required));
    }

    /**
     * Створює й додає запитання з вільною відповіддю.
     * @param text текст запитання
     * @param maxLength максимальна довжина відповіді
     * @param required чи обов'язкове
     * @return створене запитання
     */
    public Question addText(String text, int maxLength, boolean required) {
        return register(new TextQuestion(nextQuestionId, text, maxLength, required));
    }

    /**
     * Створює нову анкету для респондента (Creator).
     * @param respondent респондент
     * @return нова порожня {@link Response}
     */
    public Response startResponse(Respondent respondent) {
        return new Response(nextResponseId++, surveyId, respondent);
    }

    /**
     * Знаходить пропущені обов'язкові та некоректні відповіді (Information Expert).
     * @param response заповнена анкета
     * @return перелік проблем; порожній, якщо все гаразд
     */
    public List<String> findProblems(Response response) {
        List<String> problems = new ArrayList<>();
        for (Question q : questions) {
            Object value = response.getValue(q.getQuestionId());
            if (value == null) {
                if (q.isRequired()) {
                    problems.add("Немає відповіді на обов'язкове запитання " + q.getQuestionId());
                }
            } else if (!q.validate(value)) { // поліморфний виклик
                problems.add("Некоректна відповідь на запитання " + q.getQuestionId());
            }
        }
        return problems;
    }

    /**
     * @param questionId ідентифікатор запитання
     * @return усі відповіді респондентів на це запитання
     */
    public List<Object> collectValues(int questionId) {
        List<Object> values = new ArrayList<>();
        for (Response r : responses) {
            Object v = r.getValue(questionId);
            if (v != null) {
                values.add(v);
            }
        }
        return values;
    }

    /** Робить опитування доступним для проходження (заглушка з виводом). */
    public void publish() {
        published = true;
        System.out.println("[Survey] publish(surveyId=" + surveyId + ") - опитування опубліковано");
    }

    /**
     * Додає перевірену анкету до опитування.
     * @param response прийнята анкета
     */
    public void accept(Response response) {
        responses.add(response);
    }

    /** @return ідентифікатор опитування */
    public int getSurveyId() { return surveyId; }

    /** @return назва опитування */
    public String getTitle() { return title; }

    /** @return {@code true}, якщо опитування опубліковано */
    public boolean isPublished() { return published; }

    /** @return список запитань */
    public List<Question> getQuestions() { return questions; }

    /** @return список зібраних анкет */
    public List<Response> getResponses() { return responses; }
}
