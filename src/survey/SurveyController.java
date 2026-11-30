package survey;

import java.util.List;

/**
 * Контролер сценаріїв «створити / пройти / проаналізувати».
 *
 * <p>GRASP (ЛР1): <b>Controller</b>, <b>Low Coupling</b>, <b>Indirection</b>.
 * Singleton (ЛР3): записує події в {@link AuditLog}. Prototype (ЛР3): створює
 * опитування з шаблонів через {@link SurveyTemplateRegistry}.</p>
 *
 * <p>SOLID (ЛР2):</p>
 * <ul>
 *   <li><b>SRP</b> - лише координує сценарії. Перевірка анкет
 *       ({@link ResponseValidator}) і формування звітів ({@link ReportService})
 *       винесені в окремі класи.</li>
 *   <li><b>DIP</b> - усі залежності є абстракціями або сервісами, що їх
 *       отримує через конструктор; жодного {@code new} конкретного класу.</li>
 * </ul>
 */
public class SurveyController {
    private final SurveyRepository repository;
    private final Notifier notifier;
    private final ResponseValidator validator;
    private final ReportService reports;
    private final SurveyTemplateRegistry templates;

    /**
     * @param repository сховище опитувань
     * @param notifier канал сповіщень
     * @param validator перевірка анкет
     * @param reports сервіс звітів
     * @param templates реєстр шаблонів опитувань (Prototype)
     */
    public SurveyController(SurveyRepository repository, Notifier notifier,
                            ResponseValidator validator, ReportService reports,
                            SurveyTemplateRegistry templates) {
        this.repository = repository;
        this.notifier = notifier;
        this.validator = validator;
        this.reports = reports;
        this.templates = templates;
    }

    /**
     * Сценарій: створити нове опитування.
     * @param title назва опитування
     * @return створене опитування
     */
    public Survey createSurvey(String title) {
        Survey survey = new Survey(repository.nextId(), title);
        repository.save(survey);
        AuditLog.INSTANCE.record("Створено опитування '" + title + "'");
        return survey;
    }

    /**
     * Сценарій: створити опитування копіюванням шаблону (шаблон Prototype).
     * @param templateName назва зареєстрованого шаблону
     * @param title назва нового опитування
     * @return нове опитування з копіями запитань шаблону
     */
    public Survey createSurveyFromTemplate(String templateName, String title) {
        Survey survey = templates.instantiate(templateName, repository.nextId(), title);
        repository.save(survey);
        AuditLog.INSTANCE.record("Створено опитування '" + title + "' із шаблону '" + templateName + "'");
        return survey;
    }

    /**
     * Сценарій: зареєструвати вже зібране опитування (наприклад, будівельником
     * {@link StandardSurveyBuilder}): зберегти його й записати подію в журнал.
     * @param survey готове опитування
     * @return те саме опитування
     */
    public Survey registerSurvey(Survey survey) {
        repository.save(survey);
        AuditLog.INSTANCE.record("Зареєстровано зібране опитування '" + survey.getTitle() + "'");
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
        AuditLog.INSTANCE.record("Опубліковано опитування '" + survey.getTitle() + "'");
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
        List<String> problems = validator.findProblems(survey, response);
        if (!problems.isEmpty()) {
            return problems;
        }
        survey.accept(response);
        repository.save(survey);
        AuditLog.INSTANCE.record("Прийнято анкету респондента " + response.getRespondent().getName());
        notifier.notify(response.getRespondent().getEmail(), "Дякуємо за участь в опитуванні!");
        return problems;
    }

    /**
     * Сценарій: отримати підсумковий звіт (делегується {@link ReportService}).
     * @param surveyId ідентифікатор опитування
     * @param format назва формату звіту
     * @return текст звіту
     */
    public String getReport(int surveyId, String format) {
        return reports.getReport(surveyId, format);
    }
}
