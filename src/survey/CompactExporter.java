package survey;

import java.util.Map;
import java.util.StringJoiner;

/**
 * Стислий однорядковий звіт, придатний для коротких каналів (SMS).
 *
 * <p>Abstract Factory: роль <em>ConcreteProduct</em> родини
 * {@link SmsChannelFactory}. Реалізує {@link ResultExporter}, тож
 * підставляється замість будь-якого іншого формату (LSP, ЛР2).</p>
 */
public class CompactExporter implements ResultExporter {
    @Override
    public String export(String title, Map<String, Map<String, Object>> summary) {
        System.out.println("[CompactExporter] export(title='" + title + "')");
        StringJoiner questions = new StringJoiner(" | ");
        for (Map.Entry<String, Map<String, Object>> q : summary.entrySet()) {
            StringJoiner values = new StringJoiner(",");
            for (Map.Entry<String, Object> e : q.getValue().entrySet()) {
                values.add(e.getKey() + "=" + e.getValue());
            }
            questions.add(q.getKey() + " [" + values + "]");
        }
        return title + ": " + questions;
    }
}
