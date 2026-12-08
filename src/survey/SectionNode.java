package survey;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Секція опитування: група запитань і вкладених секцій.
 *
 * <p>Composite: роль <em>Composite</em>. Зберігає список нащадків типу
 * {@link SurveyComponent} і кожну операцію <b>делегує</b> їм, а результати
 * об'єднує: кількість і час сумуються, розгортання й виведення йдуть
 * рекурсивно. Завдяки спільному інтерфейсу секція не знає, чи нащадок є
 * запитанням, чи іншою секцією.</p>
 *
 * <p>Особливість реалізації: {@link #add(SurveyComponent)} забороняє додавати
 * секцію саму в себе або в свого нащадка, бо це створило б цикл і
 * нескінченну рекурсію.</p>
 */
public class SectionNode implements SurveyComponent {
    private final String title;
    private final List<SurveyComponent> children = new ArrayList<>();

    /**
     * @param title назва секції
     */
    public SectionNode(String title) {
        this.title = title;
    }

    /**
     * Додає нащадка (запитання або секцію).
     * @param child елемент для додавання
     * @return ця секція (для ланцюжка викликів)
     * @throws IllegalArgumentException якщо {@code child} порожній або додавання створило б цикл
     */
    public SectionNode add(SurveyComponent child) {
        if (child == null) {
            throw new IllegalArgumentException("Елемент не може бути null");
        }
        if (child == this || (child instanceof SectionNode && ((SectionNode) child).contains(this))) {
            throw new IllegalArgumentException("Секція «" + title + "» не може містити сама себе");
        }
        children.add(child);
        return this;
    }

    /**
     * Видаляє нащадка.
     * @param child елемент для видалення
     * @return {@code true}, якщо елемент був у секції
     */
    public boolean remove(SurveyComponent child) {
        return children.remove(child);
    }

    /** @return незмінний перегляд нащадків */
    public List<SurveyComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    /**
     * Перевіряє, чи є {@code target} у цьому піддереві (на будь-якій глибині).
     * @param target шуканий елемент
     * @return {@code true}, якщо знайдено
     */
    public boolean contains(SurveyComponent target) {
        for (SurveyComponent child : children) {
            if (child == target || (child instanceof SectionNode && ((SectionNode) child).contains(target))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getTitle() { return title; }

    @Override
    public int countQuestions() {
        int total = 0;
        for (SurveyComponent child : children) {
            total += child.countQuestions();
        }
        return total;
    }

    @Override
    public int estimateSeconds() {
        int total = 0;
        for (SurveyComponent child : children) {
            total += child.estimateSeconds();
        }
        return total;
    }

    @Override
    public void addTo(Survey survey) {
        for (SurveyComponent child : children) {
            child.addTo(survey);
        }
    }

    @Override
    public void print(int level) {
        System.out.println(QuestionNode.indent(level) + "▸ " + title + " [запитань: "
                + countQuestions() + ", ≈ " + estimateSeconds() + " с]");
        for (SurveyComponent child : children) {
            child.print(level + 1);
        }
    }
}
