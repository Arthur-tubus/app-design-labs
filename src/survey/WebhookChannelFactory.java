package survey;

/**
 * Родина «інтеграція із зовнішньою системою»: виклик вебхука
 * ({@link WebhookNotifier}) і машиночитний звіт у JSON ({@link JsonExporter}).
 *
 * <p>Abstract Factory: роль <em>ConcreteFactory</em>.</p>
 */
public class WebhookChannelFactory implements ChannelFactory {
    @Override
    public String name() { return "webhook"; }

    @Override
    public Notifier createNotifier() { return new WebhookNotifier(); }

    @Override
    public ResultExporter createExporter() { return new JsonExporter(); }
}
