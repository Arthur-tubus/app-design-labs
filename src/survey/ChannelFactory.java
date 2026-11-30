package survey;

/**
 * Абстрактна фабрика каналу доставки: створює <b>родину</b> узгоджених
 * продуктів - сповіщення й формат звіту, що підходять одному каналу.
 *
 * <p>Шаблон <b>Abstract Factory</b>, ролі:</p>
 * <ul>
 *   <li><em>AbstractFactory</em> - цей інтерфейс;</li>
 *   <li><em>ConcreteFactory</em> - {@link EmailChannelFactory},
 *       {@link SmsChannelFactory}, {@link WebhookChannelFactory};</li>
 *   <li><em>AbstractProduct</em> - {@link Notifier} і {@link ResultExporter};</li>
 *   <li><em>ConcreteProduct</em> - їхні реалізації кожної родини.</li>
 * </ul>
 *
 * <p>Навіщо: клієнт отримує обидва продукти від однієї фабрики, тому
 * неможливо поєднати несумісні (наприклад, SMS-сповіщення з довгим
 * HTML-звітом). Заміна каналу - це заміна однієї фабрики (DIP, ЛР2).</p>
 *
 * <p>Відмінність від {@link QuestionCreator}: Factory Method створює один
 * продукт <em>успадкуванням</em>, Abstract Factory - родину пов'язаних
 * продуктів <em>композицією</em>.</p>
 */
public interface ChannelFactory {
    /** @return назва каналу для виводу */
    String name();

    /** @return сповіщення, що працює через цей канал */
    Notifier createNotifier();

    /** @return формат звіту, що підходить для цього каналу */
    ResultExporter createExporter();
}
