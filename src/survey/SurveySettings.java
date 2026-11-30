package survey;

/**
 * Глобальні налаштування системи опитувань.
 *
 * <p>Шаблон <b>Singleton</b>, реалізація «Initialization-on-demand holder»:</p>
 * <ul>
 *   <li>конструктор приватний, тож створити другий екземпляр неможливо;</li>
 *   <li>екземпляр створюється ліниво, при першому виклику
 *       {@link #getInstance()}, завдяки вкладеному класу {@link Holder};</li>
 *   <li>безпечний для потоків без {@code synchronized}: ініціалізацію класу
 *       гарантує JVM.</li>
 * </ul>
 *
 * <p>Чому саме Singleton: налаштування мають бути єдиними для всієї програми
 * (шкала оцінок, довжина тексту, ім'я відправника).</p>
 *
 * <p><b>Компроміс.</b> Глобальна точка доступу ускладнює тестування й
 * ховає залежності, тому клас використовують лише там, де єдиний екземпляр
 * справді потрібен.</p>
 */
public final class SurveySettings {
    private volatile int defaultMaxTextLength = 500;
    private volatile int ratingMin = 1;
    private volatile int ratingMax = 5;
    private volatile String senderName = "Survey System";

    private SurveySettings() {
        System.out.println("[SurveySettings] створено єдиний екземпляр");
    }

    /** Утримувач екземпляра: завантажується JVM лише при першому зверненні. */
    private static final class Holder {
        private static final SurveySettings INSTANCE = new SurveySettings();
    }

    /** @return єдиний екземпляр налаштувань */
    public static SurveySettings getInstance() {
        return Holder.INSTANCE;
    }

    /** @return максимальна довжина текстової відповіді за замовчуванням */
    public int getDefaultMaxTextLength() { return defaultMaxTextLength; }

    /** @return мінімальна оцінка шкали за замовчуванням */
    public int getRatingMin() { return ratingMin; }

    /** @return максимальна оцінка шкали за замовчуванням */
    public int getRatingMax() { return ratingMax; }

    /** @return ім'я відправника у сповіщеннях */
    public String getSenderName() { return senderName; }

    /**
     * Змінює ім'я відправника; зміна одразу діє для всієї програми.
     * @param senderName нове ім'я відправника
     */
    public void setSenderName(String senderName) {
        System.out.println("[SurveySettings] setSenderName(senderName='" + senderName + "')");
        this.senderName = senderName;
    }
}
