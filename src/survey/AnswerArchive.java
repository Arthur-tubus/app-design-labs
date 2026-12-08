package survey;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Архів відповідей для великих обсягів: сотні тисяч записів без дублювання
 * тексту варіантів.
 *
 * <p>Flyweight: роль <em>Client</em>. Не створює {@link Choice} сам, а щоразу
 * просить його в {@link ChoiceFactory}, тож усі записи з однаковим варіантом
 * посилаються на один об'єкт.</p>
 */
public class AnswerArchive {
    private final ChoiceFactory factory;
    private final List<ArchivedAnswer> records = new ArrayList<>();

    /**
     * @param factory фабрика спільних варіантів
     */
    public AnswerArchive(ChoiceFactory factory) {
        this.factory = factory;
    }

    /**
     * Додає запис.
     * @param respondentId хто відповів
     * @param questionId на яке запитання
     * @param label текст варіанта
     * @return доданий запис
     */
    public ArchivedAnswer add(int respondentId, int questionId, String label) {
        ArchivedAnswer record = new ArchivedAnswer(respondentId, questionId, factory.get(label));
        records.add(record);
        return record;
    }

    /**
     * Переносить в архів відповіді-рядки на вибране запитання з прийнятих
     * анкет опитування.
     * @param survey опитування
     * @param questionId запитання з відповіддю-рядком (вибір однієї відповіді)
     * @return скільки записів додано
     */
    public int importFrom(Survey survey, int questionId) {
        int added = 0;
        for (Response response : survey.getResponses()) {
            Object value = response.getValue(questionId);
            if (value instanceof String) {
                add(response.getRespondent().getRespondentId(), questionId, (String) value);
                added++;
            }
        }
        return added;
    }

    /**
     * Рахує, скільки разів обрано кожен варіант на запитання.
     * @param questionId ідентифікатор запитання
     * @return відображення «варіант - кількість» у порядку першої появи
     */
    public Map<String, Integer> summarize(int questionId) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (ArchivedAnswer record : records) {
            if (record.getQuestionId() == questionId) {
                counts.merge(record.getChoice().getLabel(), 1, Integer::sum);
            }
        }
        return counts;
    }

    /** @return кількість записів в архіві */
    public int size() { return records.size(); }
}
