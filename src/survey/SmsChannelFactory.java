package survey;

/**
 * Родина «SMS»: повідомлення ({@link SmsNotifier}) і стислий однорядковий
 * звіт ({@link CompactExporter}), бо SMS не придатне для довгих текстів.
 *
 * <p>Abstract Factory: роль <em>ConcreteFactory</em>.</p>
 */
public class SmsChannelFactory implements ChannelFactory {
    @Override
    public String name() { return "sms"; }

    @Override
    public Notifier createNotifier() { return new SmsNotifier(); }

    @Override
    public ResultExporter createExporter() { return new CompactExporter(); }
}
