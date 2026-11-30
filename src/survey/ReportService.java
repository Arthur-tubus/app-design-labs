package survey;

import java.util.Map;

/**
 * Формування підсумкових звітів.
 *
 * <p>SOLID: <b>SRP</b> - звітність винесена з {@link SurveyController}, де
 * вона була в ЛР1. <b>ISP</b> - потрібне лише читання, тому залежить від
 * {@link SurveyReader}, а не від повного сховища. <b>DIP</b> - усі залежності
 * є абстракціями. <b>OCP</b> - новий формат звіту додається реєстрацією
 * нового {@link ResultExporter} без змін цього класу.</p>
 */
public class ReportService {
    private final SurveyReader reader;
    private final StatisticsProvider statistics;
    private final Map<String, ResultExporter> exporters;

    /**
     * @param reader джерело опитувань (лише читання)
     * @param statistics джерело підсумків
     * @param exporters експортери за назвою формату
     */
    public ReportService(SurveyReader reader, StatisticsProvider statistics,
                         Map<String, ResultExporter> exporters) {
        this.reader = reader;
        this.statistics = statistics;
        this.exporters = exporters;
    }

    /**
     * Формує звіт.
     * @param surveyId ідентифікатор опитування
     * @param format назва формату, зареєстрована в експортерах
     * @return текст звіту
     * @throws IllegalArgumentException якщо формат невідомий
     */
    public String getReport(int surveyId, String format) {
        ResultExporter exporter = exporters.get(format);
        if (exporter == null) {
            throw new IllegalArgumentException("Невідомий формат звіту: " + format);
        }
        Survey survey = reader.get(surveyId);
        return exporter.export(survey.getTitle(), statistics.summarize(survey));
    }
}
