package survey;

import java.util.Map;

/**
 * Експорт підсумків у Markdown.
 *
 * <p>SOLID: <b>OCP</b> - новий формат звіту, доданий без змін у
 * {@link ReportService} та інших класах: достатньо зареєструвати експортер
 * у точці складання. <b>LSP</b> - повністю замінює будь-який інший
 * {@link ResultExporter}.</p>
 */
public class MarkdownExporter implements ResultExporter {
    @Override
    public String export(String title, Map<String, Map<String, Object>> summary) {
        System.out.println("[MarkdownExporter] export(title='" + title + "')");
        StringBuilder sb = new StringBuilder("# ").append(title).append("\n");
        for (Map.Entry<String, Map<String, Object>> q : summary.entrySet()) {
            sb.append("\n## ").append(q.getKey()).append("\n");
            for (Map.Entry<String, Object> e : q.getValue().entrySet()) {
                sb.append("- ").append(e.getKey()).append(": ").append(e.getValue()).append("\n");
            }
        }
        return sb.toString().trim();
    }
}
