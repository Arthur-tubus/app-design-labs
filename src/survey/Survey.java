package survey;

import java.util.ArrayList;
import java.util.List;

/**
 * Опитування: набір запитань і зібраних відповідей.
 *
 * <p>GRASP (ЛР1): <b>Creator</b>, <b>Information Expert</b>.
 * Prototype (ЛР3): див. {@link #copyAs(int, String)}.</p>
 *
 * <p>SOLID (ЛР2):</p>
 * <ul>
 *   <li><b>SRP</b> - клас лише зберігає склад опитування й керує його станом.
 *       Перевірка анкет винесена в {@link ResponseValidator}.</li>
 *   <li><b>OCP</b> - замість окремих методів {@code addSingleChoice},
 *       {@code addRating} тощо (кожен новий тип запитання вимагав змінювати цей
 *       клас) є один {@link #addQuestion(QuestionFactory)}. Клас закритий для
 *       змін і відкритий для нових типів запитань.</li>
 *   <li><b>DIP</b> - залежить від абстракцій {@link Question} і
 *       {@link QuestionFactory}, а не від конкретних типів запитань.</li>
 * </ul>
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

    /**
     * Додає запитання довільного типу (OCP).
     * @param factory фабрика, що створює запитання за виданим ідентифікатором
     * @return створене й додане запитання
     */
    public Question addQuestion(QuestionFactory factory) {
        Question question = factory.create(nextQuestionId++);
        questions.add(question);
        return question;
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

    /**
     * Створює нове опитування-копію: ті самі запитання (глибоко скопійовані
     * через {@link Question#copyWithId(int)}), але з новим ідентифікатором і
     * назвою. Відповіді респондентів і стан публікації <b>не</b> копіюються.
     *
     * <p>Шаблон <b>Prototype</b>: опитування виступає прототипом. Метод не
     * знає конкретних типів запитань, тому працює з будь-якими, зокрема з
     * тими, що з'являться пізніше (OCP).</p>
     *
     * @param newSurveyId ідентифікатор копії
     * @param newTitle назва копії
     * @return незалежне неопубліковане опитування без відповідей
     */
    public Survey copyAs(int newSurveyId, String newTitle) {
        Survey copy = new Survey(newSurveyId, newTitle);
        for (Question q : questions) {
            copy.addQuestion(q::copyWithId);
        }
        return copy;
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
