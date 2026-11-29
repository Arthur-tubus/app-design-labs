package survey;

/**
 * Учасник опитування.
 *
 * <p>GRASP: <b>High Cohesion</b> - клас зберігає лише дані про респондента.</p>
 */
public class Respondent {
    private final int respondentId;
    private final String name;
    private final String email;

    /**
     * @param respondentId ідентифікатор респондента
     * @param name ім'я
     * @param email електронна адреса
     */
    public Respondent(int respondentId, String name, String email) {
        this.respondentId = respondentId;
        this.name = name;
        this.email = email;
    }

    /** @return ідентифікатор респондента */
    public int getRespondentId() { return respondentId; }

    /** @return ім'я респондента */
    public String getName() { return name; }

    /** @return електронна адреса респондента */
    public String getEmail() { return email; }
}
