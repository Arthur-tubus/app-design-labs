package survey;

import java.util.ArrayList;
import java.util.List;

/**
 * Стандартна перевірка: усі обов'язкові запитання мають відповідь, а кожна
 * надана відповідь коректна для свого запитання.
 *
 * <p>SOLID: <b>SRP</b> - єдина причина змінюватися - правила перевірки анкети.
 * <b>OCP</b> - клас не знає типів запитань і викликає поліморфний
 * {@link Question#validate(Object)}, тому нові типи запитань його не зачіпають.
 * <b>LSP</b> - працює з будь-яким підтипом {@link Question}.</p>
 */
public class DefaultResponseValidator implements ResponseValidator {
    @Override
    public List<String> findProblems(Survey survey, Response response) {
        System.out.println("[Validator] findProblems(surveyId=" + survey.getSurveyId()
                + ", responseId=" + response.getResponseId() + ")");
        List<String> problems = new ArrayList<>();
        for (Question q : survey.getQuestions()) {
            Object value = response.getValue(q.getQuestionId());
            if (value == null) {
                if (q.isRequired()) {
                    problems.add("Немає відповіді на обов'язкове запитання " + q.getQuestionId());
                }
            } else if (!q.validate(value)) {
                problems.add("Некоректна відповідь на запитання " + q.getQuestionId());
            }
        }
        return problems;
    }
}
