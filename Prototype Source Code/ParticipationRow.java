package tp3;

/**
 * Holds the final summary info for one student.
 * Stores username, how many classmates they answered,
 * and if they meet the weekly requirement.
 */
public class ParticipationRow {

    private final String username;
    private final int distinctClassmates;
    private final boolean meetsRule;

    public ParticipationRow(String username, int distinctClassmates, boolean meetsRule) {
        this.username = username;
        this.distinctClassmates = distinctClassmates;
        this.meetsRule = meetsRule;
    }

    public String getUsername() {
        return username;
    }

    public int getDistinctClassmates() {
        return distinctClassmates;
    }

    public boolean meetsRule() {
        return meetsRule;
    }
}
