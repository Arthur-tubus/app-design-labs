package survey;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Підрахунок підсумків опитування.
 *
 * <p>GRASP: <b>Pure Fabrication</b> - клас не відповідає сутності предметної
 * області, але виносить аналітику з {@link Survey} (High Cohesion,
 * Low Coupling). <b>Polymorphism</b> - підсумок кожного запитання будує саме
 * запитання.</p>
 */
public class StatisticsService {
    /**
     * Будує підсумки за всіма запитаннями.
     * @param survey опитування
     * @return відображення «текст запитання - показники»
     */
    public Map<String, Map<String, Object>> summarize(Survey survey) {
        Map<String, Map<String, Object>> result = new LinkedHashMap<>();
        for (Question q : survey.getQuestions()) {
            result.put(q.getText(), q.summarize(survey.collectValues(q.getQuestionId())));
        }
        return result;
    }

    /**
     * @param survey опитування
     * @param invited кількість запрошених респондентів
     * @return частка респондентів, що пройшли опитування
     */
    public double responseRate(Survey survey, int invited) {
        return invited == 0 ? 0.0 : (double) survey.getResponses().size() / invited;
    }
}
