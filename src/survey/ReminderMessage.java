package survey;

/**
 * Нагадування про незавершене опитування.
 *
 * <p>Bridge: роль <em>RefinedAbstraction</em>. Додає власний параметр (скільки
 * днів лишилося), якого канал доставки не знає.</p>
 */
public class ReminderMessage extends NotificationMessage {
    private final int daysLeft;

    /**
     * @param channel канал доставки
     * @param survey опитування, про яке нагадують
     * @param daysLeft скільки днів лишилося до завершення
     */
    public ReminderMessage(Notifier channel, Survey survey, int daysLeft) {
        super(channel, survey);
        this.daysLeft = daysLeft;
    }

    @Override
    protected String compose(String respondentName) {
        return respondentName + ", нагадуємо: опитування «" + survey.getTitle()
                + "» завершується через " + daysLeft + " дн.";
    }
}
