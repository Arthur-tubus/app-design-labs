package survey;

import java.util.Map;

/**
 * Експорт підсумків у JSON.
 *
 * <p>GRASP: <b>Polymorphism</b> - реалізація {@link ResultExporter}.</p>
 */
public class JsonExporter implements ResultExporter {
    @Override
    public String export(String title, Map<String, Map<String, Object>> summary) {
        System.out.println("[JsonExporter] export(title='" + title + "')");
        StringBuilder sb = new StringBuilder();
        sb.append("{\n  \"survey\": \"").append(escape(title)).append("\",\n  \"results\": {\n");
        int i = 0;
        for (Map.Entry<String, Map<String, Object>> q : summary.entrySet()) {
            sb.append("    \"").append(escape(q.getKey())).append("\": {");
            int j = 0;
            for (Map.Entry<String, Object> e : q.getValue().entrySet()) {
                sb.append("\"").append(escape(e.getKey())).append("\": ").append(e.getValue());
                if (++j < q.getValue().size()) {
                    sb.append(", ");
                }
            }
            sb.append("}").append(++i < summary.size() ? "," : "").append("\n");
        }
        return sb.append("  }\n}").toString();
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
