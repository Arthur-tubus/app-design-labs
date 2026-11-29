package survey;

import java.util.List;
import java.util.Map;

/**
 * Контролер сценаріїв використання «створити / пройти / проаналізувати».
 *
 * <p>GRASP: <b>Controller</b> - приймає зовнішні події й координує
 * виконання, не містячи доменної логіки. <b>Low Coupling</b> - залежить
 * лише від абстракцій, які отримує через конструктор. <b>Indirection</b> -
 * посередник між UI та доменом.</p>
 */
public class SurveyController {
    private final SurveyRepository repository;
    private final Notifier notifier;
    private final StatisticsService statistics;
    private final Map<String, ResultExporter> exporters;

    /**
     * @param repository сховище опитувань
     * @param notifier канал сповіщень
     * @param statistics сервіс статистики
     * @param exporters експортери за назвою формату
     */
    public SurveyController(SurveyRepository repository, Notifier notifier,
                            StatisticsService statistics, Map<String, ResultExporter> exporters) {
        this.repository = repository;
        this.notifier = notifier;
        this.statistics = statistics;
        this.exporters = exporters;
    }

    /**
     * Сценарій: створити нове опитування.
     * @param title назва опитування
     * @return створене опитування
     */
    public Survey createSurvey(String title) {
        Survey survey = new Survey(repository.nextId(), title);
        repository.save(survey);
        return survey;
    }

    /**
     * Сценарій: опублікувати опитування й повідомити автора.
     * @param surveyId ідентифікатор опитування
     * @param authorEmail адреса автора
     */
    public void publishSurvey(int surveyId, String authorEmail) {
        Survey survey = repository.get(surveyId);
        survey.publish();
        repository.save(survey);
        notifier.notify(authorEmail, "Опитування '" + survey.getTitle() + "' опубліковано");
    }

    /**
     * Сценарій: респондент починає проходження.
     * @param surveyId ідентифікатор опитування
     * @param respondent респондент
     * @return нова порожня анкета
     * @throws IllegalStateException якщо опитування не опубліковано
     */
    public Response beginResponse(int surveyId, Respondent respondent) {
        Survey survey = repository.get(surveyId);
        if (!survey.isPublished()) {
            throw new IllegalStateException("Опитування ще не опубліковано");
        }
        return survey.startResponse(respondent);
    }

    /**
     * Сценарій: записати відповідь на запитання.
     * @param response анкета
     * @param questionId ідентифікатор запитання
     * @param value значення відповіді
     */
    public void answer(Response response, int questionId, Object value) {
        response.addAnswer(questionId, value);
    }

    /**
     * Сценарій: завершити проходження.
     * @param response заповнена анкета
     * @return перелік проблем; порожній список означає успіх
     */
    public List<String> submitResponse(Response response) {
        Survey survey = repository.get(response.getSurveyId());
        List<String> problems = survey.findProblems(response); // Expert: Survey
        if (!problems.isEmpty()) {
            return problems;
        }
        survey.accept(response);
        repository.save(survey);
        notifier.notify(response.getRespondent().getEmail(), "Дякуємо за участь в опитуванні!");
        return problems;
    }

    /**
     * Сценарій: отримати підсумковий звіт.
     * @param surveyId ідентифікатор опитування
     * @param format назва формату ({@code json} або {@code csv})
     * @return текст звіту
     */
    public String getReport(int surveyId, String format) {
        Survey survey = repository.get(surveyId);
        return exporters.get(format).export(survey.getTitle(), statistics.summarize(survey));
    }
}
