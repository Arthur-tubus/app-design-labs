package survey;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Реєстр шаблонів опитувань (Prototype Registry / Prototype Manager).
 *
 * <p>Шаблон <b>Prototype</b>, роль: <em>менеджер прототипів</em>. Зберігає
 * іменовані опитування-зразки й видає з них нові опитування копіюванням, а не
 * побудовою «з нуля».</p>
 *
 * <p>Особливість реалізації: при реєстрації зберігається власна
 * {@linkplain Survey#copyAs(int, String) копія} зразка, тож подальші зміни
 * вихідного опитування шаблон не зачіпають.</p>
 */
public class SurveyTemplateRegistry {
    private final Map<String, Survey> templates = new LinkedHashMap<>();

    /**
     * Реєструє шаблон під іменем.
     * @param name назва шаблону
     * @param prototype опитування-зразок; зберігається його копія без відповідей
     */
    public void register(String name, Survey prototype) {
        System.out.println("[TemplateRegistry] register(name='" + name + "', questions="
                + prototype.getQuestions().size() + ")");
        templates.put(name, prototype.copyAs(0, name));
    }

    /**
     * Створює нове опитування з шаблону.
     * @param name назва шаблону
     * @param newSurveyId ідентифікатор нового опитування
     * @param title назва нового опитування
     * @return незалежна копія шаблону
     * @throws IllegalArgumentException якщо шаблону з такою назвою немає
     */
    public Survey instantiate(String name, int newSurveyId, String title) {
        Survey prototype = templates.get(name);
        if (prototype == null) {
            throw new IllegalArgumentException("Невідомий шаблон: " + name);
        }
        System.out.println("[TemplateRegistry] instantiate(name='" + name + "', newSurveyId="
                + newSurveyId + ", title='" + title + "')");
        return prototype.copyAs(newSurveyId, title);
    }
}
