package survey;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Стандартний підрахунок підсумків опитування.
 *
 * <p>GRASP (ЛР1): <b>Pure Fabrication</b>. SOLID (ЛР2): <b>SRP</b> - лише
 * підрахунок підсумків; <b>OCP</b> - підсумок кожного запитання будує саме
 * запитання, тож нові типи запитань не змінюють цей клас; <b>DIP</b> -
 * реалізує абстракцію {@link StatisticsProvider}.</p>
 */
public class StatisticsService implements StatisticsProvider {
    @Override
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
