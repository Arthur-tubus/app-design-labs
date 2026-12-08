package survey;

import java.util.Map;
import survey.external.XmlWriter;

/**
 * Адаптер сторонньої XML-бібліотеки до інтерфейсу {@link ResultExporter}.
 *
 * <p>Шаблон <b>Adapter</b>, ролі: <em>Target</em> - {@link ResultExporter};
 * <em>Adaptee</em> - {@link XmlWriter}; <em>Adapter</em> - цей клас. Він
 * перетворює готові підсумки опитування на послідовність викликів
 * {@code openTag / text / closeTag}, яку розуміє бібліотека.</p>
 *
 * <p>Новий формат звіту {@code xml} з'являється без змін у
 * {@link ReportService} і контролері (OCP).</p>
 */
public class XmlResultExporter implements ResultExporter {
    @Override
    public String export(String title, Map<String, Map<String, Object>> summary) {
        System.out.println("[XmlResultExporter] export(title='" + title + "')");
        XmlWriter xml = new XmlWriter();
        xml.openTag("survey", "title", title);
        for (Map.Entry<String, Map<String, Object>> question : summary.entrySet()) {
            xml.openTag("question", "text", question.getKey());
            for (Map.Entry<String, Object> item : question.getValue().entrySet()) {
                xml.openTag("item", "key", item.getKey()).text(String.valueOf(item.getValue())).closeTag();
            }
            xml.closeTag();
        }
        xml.closeTag();
        return xml.render();
    }
}
