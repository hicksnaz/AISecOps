package aisecops;

/**
 * AI Security Operations Manager - runs the security team: manages the AI model inventory,
 * the threat catalog, incident assignments, assessments and training.
 */
public class SecurityManager extends Person {
    private String team;

    public SecurityManager(int id, String name, String email, String username, String password, String team) {
        super(id, name, email, username, password);
        this.team = team;
    }

    @Override
    public String getRole() {
        return "Manager";
    }

    @Override
    public void displayProfile() {
        super.displayProfile();
        System.out.println("Team     : " + team);
    }

    @Override
    public String toFileString() {
        return "MANAGER|" + getId() + "|" + getUsername() + "|" + getPassword() + "|" + getName()
                + "|" + getEmail() + "|" + team;
    }

    public String getTeam() { return team; }
    public void setTeam(String team) { this.team = team; }
}
