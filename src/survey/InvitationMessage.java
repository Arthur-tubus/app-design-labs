package survey;

/**
 * Запрошення пройти опитування.
 *
 * <p>Bridge: роль <em>RefinedAbstraction</em>. Знає лише свій текст і нічого
 * не знає про канал доставки.</p>
 */
public class InvitationMessage extends NotificationMessage {
    /**
     * @param channel канал доставки
     * @param survey опитування, до якого запрошують
     */
    public InvitationMessage(Notifier channel, Survey survey) {
        super(channel, survey);
    }

    @Override
    protected String compose(String respondentName) {
        return respondentName + ", запрошуємо пройти опитування «" + survey.getTitle() + "».";
    }
}
