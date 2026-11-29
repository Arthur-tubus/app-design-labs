package survey;

import java.util.HashMap;
import java.util.Map;

/**
 * Реалізація сховища в оперативній пам'яті (заглушка для бази даних).
 *
 * <p>GRASP: <b>Polymorphism</b> / <b>Protected Variations</b> - одна з
 * можливих реалізацій {@link SurveyRepository}.</p>
 */
public class InMemorySurveyRepository implements SurveyRepository {
    private final Map<Integer, Survey> items = new HashMap<>();
    private int counter = 0;

    @Override
    public void save(Survey survey) {
        System.out.println("[Repository] save(surveyId=" + survey.getSurveyId()
                + ", title='" + survey.getTitle() + "')");
        items.put(survey.getSurveyId(), survey);
    }

    @Override
    public Survey get(int surveyId) {
        System.out.println("[Repository] get(surveyId=" + surveyId + ")");
        return items.get(surveyId);
    }

    @Override
    public int nextId() {
        return ++counter;
    }
}
