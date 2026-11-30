package survey;

import java.util.Collections;
import java.util.Map;

/**
 * Перевіряє, що підтип {@link Question} дотримується контракту базового
 * класу, а отже його можна підставити замість будь-якого іншого запитання.
 *
 * <p>SOLID: <b>LSP</b>. Контракт {@link Question}:</p>
 * <ul>
 *   <li>{@code validate(null)} і {@code validate(<значення чужого типу>)}
 *       повертають {@code false} і <em>не кидають</em> винятків;</li>
 *   <li>{@code summarize(порожній список)} повертає непорожній результат
 *       без винятків;</li>
 *   <li>підтип не посилює передумови (не вимагає більшого, ніж база) і не
 *       послаблює постумови.</li>
 * </ul>
 * <p>Перевірка спільна для всіх підтипів: вона не знає, який саме клас
 * їй передали.</p>
 */
public class QuestionContractVerifier {
    /**
     * Перевіряє контракт запитання.
     * @param question запитання будь-якого підтипу
     * @return {@code true}, якщо контракт дотримано
     */
    public boolean verify(Question question) {
        boolean ok = true;
        try {
            ok &= !question.validate(null);
            ok &= !question.validate(new Object());
            Map<String, Object> empty = question.summarize(Collections.emptyList());
            ok &= empty != null && !empty.isEmpty();
        } catch (RuntimeException e) {
            System.out.println("[LSP] " + question.getClass().getSimpleName()
                    + " порушує контракт: " + e);
            ok = false;
        }
        System.out.println("[LSP] " + question.getClass().getSimpleName()
                + (ok ? " - контракт дотримано" : " - КОНТРАКТ ПОРУШЕНО"));
        return ok;
    }
}
