package survey;

import java.util.List;

/**
 * Перевірка заповненої анкети на відповідність опитуванню.
 *
 * <p>SOLID: <b>SRP</b> - перевірка винесена з {@link Survey} в окремий клас
 * (у ЛР1 її виконував метод {@code Survey.findProblems}). <b>DIP</b> -
 * {@link SurveyController} залежить від цієї абстракції, а не від конкретного
 * правила перевірки.</p>
 */
public interface ResponseValidator {
    /**
     * Шукає проблеми в анкеті.
     * @param survey опитування, за яким перевіряється анкета
     * @param response заповнена анкета
     * @return перелік проблем; порожній список означає, що анкета коректна
     */
    List<String> findProblems(Survey survey, Response response);
}
