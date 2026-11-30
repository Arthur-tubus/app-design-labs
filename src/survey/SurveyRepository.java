package survey;

/**
 * Повне сховище опитувань: читання та запис.
 *
 * <p>SOLID: <b>ISP</b> - у ЛР1 це був єдиний «товстий» інтерфейс. Тепер він
 * лише поєднує вузькі {@link SurveyReader} і {@link SurveyWriter}, тож
 * клієнт, якому потрібна одна з частин, залежить саме від неї.
 * <b>DIP</b> - високорівневі класи залежать від цього інтерфейсу, а не від
 * {@link InMemorySurveyRepository}.</p>
 */
public interface SurveyRepository extends SurveyReader, SurveyWriter {
}
