package survey;

import java.util.Map;

/**
 * Експорт підсумків у CSV (формат {@code запитання;ключ;значення}).
 *
 * <p>GRASP: <b>Polymorphism</b> - реалізація {@link ResultExporter}.</p>
 */
public class CsvExporter implements ResultExporter {
    @Override
    public String export(String title, Map<String, Map<String, Object>> summary) {
        System.out.println("[CsvExporter] export(title='" + title + "')");
        StringBuilder sb = new StringBuilder("question;key;value");
        for (Map.Entry<String, Map<String, Object>> q : summary.entrySet()) {
            for (Map.Entry<String, Object> e : q.getValue().entrySet()) {
                sb.append("\n").append(q.getKey()).append(";").append(e.getKey())
                  .append(";").append(e.getValue());
            }
        }
        return sb.toString();
    }
}
