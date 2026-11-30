package survey;

import java.util.Map;

/**
 * Джерело підсумків опитування.
 *
 * <p>SOLID: <b>DIP</b> - {@link ReportService} залежить від цієї абстракції,
 * а не від конкретного {@link StatisticsService}, тому спосіб підрахунку
 * можна замінити.</p>
 */
public interface StatisticsProvider {
    /**
     * Будує підсумки за всіма запитаннями.
     * @param survey опитування
     * @return відображення «текст запитання - показники»
     */
    Map<String, Map<String, Object>> summarize(Survey survey);
}
