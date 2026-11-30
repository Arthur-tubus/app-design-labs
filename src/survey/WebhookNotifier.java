package survey;

/**
 * Сповіщення викликом вебхука зовнішньої системи (заглушка з виводом у
 * консоль).
 *
 * <p>Abstract Factory: роль <em>ConcreteProduct</em> родини
 * {@link WebhookChannelFactory}. Реалізує {@link Notifier}, тому
 * підставляється замість будь-якого іншого каналу (LSP, ЛР2).</p>
 */
public class WebhookNotifier implements Notifier {
    @Override
    public void notify(String recipient, String message) {
        System.out.println("[WebhookNotifier] POST https://hooks.univ.edu/survey payload={\"to\":\""
                + recipient + "\",\"text\":\"" + message + "\"}");
    }
}
