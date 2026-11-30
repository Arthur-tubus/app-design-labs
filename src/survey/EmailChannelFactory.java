package survey;

/**
 * Родина «електронна пошта»: лист ({@link EmailNotifier}) і докладний звіт у
 * Markdown ({@link MarkdownExporter}).
 *
 * <p>Abstract Factory: роль <em>ConcreteFactory</em>.</p>
 */
public class EmailChannelFactory implements ChannelFactory {
    @Override
    public String name() { return "email"; }

    @Override
    public Notifier createNotifier() { return new EmailNotifier(); }

    @Override
    public ResultExporter createExporter() { return new MarkdownExporter(); }
}
