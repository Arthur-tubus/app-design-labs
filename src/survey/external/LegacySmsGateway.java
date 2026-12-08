package survey.external;

/**
 * Імітація стороннього SMS-шлюзу, чий код ми не можемо змінювати.
 *
 * <p>Шаблон <b>Adapter</b>, роль: <em>Adaptee</em> (адаптований клас). Його
 * інтерфейс несумісний з {@link survey.Notifier}, який очікує система:</p>
 * <ul>
 *   <li>метод називається {@code dispatch}, а не {@code notify};</li>
 *   <li>приймає номер у вигляді цифр без «+» ({@code msisdn}) і зайвий
 *       параметр {@code flash};</li>
 *   <li>результат повертає кодом {@code int}, а не кидає виняток;</li>
 *   <li>відхиляє тексти довші за 160 символів.</li>
 * </ul>
 * <p>Клас лежить у окремому пакеті {@code survey.external}, щоб підкреслити, що
 * це «чужий» код. Це заглушка: замість відправлення виводить дані в консоль.</p>
 */
public class LegacySmsGateway {
    /** Код успішної відправки. */
    public static final int OK = 0;
    /** Код помилки «текст завеликий». */
    public static final int ERROR_TOO_LONG = 413;

    /**
     * Надсилає SMS.
     * @param msisdn номер телефону лише з цифр, наприклад {@code 380501112233}
     * @param body текст не довший за 160 символів
     * @param flash {@code true} для flash-SMS, що показується одразу на екрані
     * @return {@link #OK} або код помилки
     */
    public int dispatch(String msisdn, String body, boolean flash) {
        System.out.println("[LegacySmsGateway] dispatch(msisdn='" + msisdn + "', body='" + body
                + "', flash=" + flash + ")");
        return body.length() > 160 ? ERROR_TOO_LONG : OK;
    }
}
