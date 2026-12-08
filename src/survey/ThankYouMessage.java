package survey;

/**
 * Подяка за участь в опитуванні.
 *
 * <p>Bridge: роль <em>RefinedAbstraction</em>.</p>
 */
public class ThankYouMessage extends NotificationMessage {
    /**
     * @param channel канал доставки
     * @param survey опитування, за участь у якому дякують
     */
    public ThankYouMessage(Notifier channel, Survey survey) {
        super(channel, survey);
    }

    @Override
    protected String compose(String respondentName) {
        return respondentName + ", дякуємо за участь в опитуванні «" + survey.getTitle() + "»!";
    }
}
