package survey.external;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Імітація стороннього «потокового» XML-писача, чий код ми не змінюємо.
 *
 * <p>Шаблон <b>Adapter</b>, роль: <em>Adaptee</em>. Працює зовсім не так, як
 * {@link survey.ResultExporter}: не приймає готових даних, а будує документ
 * викликами {@code openTag} / {@code text} / {@code closeTag}, сам екранує
 * спецсимволи та розставляє відступи.</p>
 */
public class XmlWriter {
    private final StringBuilder out = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
    private final Deque<String> open = new ArrayDeque<>();
    private boolean inlineClose = false;

    /**
     * Відкриває елемент.
     * @param name назва елемента
     * @param attrs пари «назва, значення» атрибутів
     * @return цей писач
     */
    public XmlWriter openTag(String name, String... attrs) {
        out.append('\n').append(indent(open.size())).append('<').append(name);
        for (int i = 0; i + 1 < attrs.length; i += 2) {
            out.append(' ').append(attrs[i]).append("=\"").append(escape(attrs[i + 1])).append('"');
        }
        out.append('>');
        open.push(name);
        inlineClose = true;
        return this;
    }

    /**
     * Додає текст у поточний елемент (спецсимволи екрануються).
     * @param value текст
     * @return цей писач
     */
    public XmlWriter text(String value) {
        out.append(escape(value));
        inlineClose = true;
        return this;
    }

    /**
     * Закриває поточний елемент.
     * @return цей писач
     * @throws IllegalStateException якщо відкритих елементів немає
     */
    public XmlWriter closeTag() {
        if (open.isEmpty()) {
            throw new IllegalStateException("Немає відкритого елемента");
        }
        String name = open.pop();
        if (!inlineClose) {
            out.append('\n').append(indent(open.size()));
        }
        out.append("</").append(name).append('>');
        inlineClose = false;
        return this;
    }

    /**
     * @return готовий XML-документ
     * @throws IllegalStateException якщо лишилися незакриті елементи
     */
    public String render() {
        if (!open.isEmpty()) {
            throw new IllegalStateException("Незакритих елементів: " + open.size());
        }
        return out.toString();
    }

    private static String indent(int level) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < level; i++) {
            sb.append("  ");
        }
        return sb.toString();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
