package aisecops;

/**
 * A person or team that builds and runs AI models. Model owners register their models,
 * report incidents and request security assessments.
 */
public class ModelOwner extends Person {
    private String department;
    private String team;

    // used when a model owner signs up
    public ModelOwner(int id, String name, String email, String username, String password) {
        this(id, name, email, username, password, "", "");
    }

    public ModelOwner(int id, String name, String email, String username, String password,
                      String department, String team) {
        super(id, name, email, username, password);
        this.department = department;
        this.team = team;
    }

    @Override
    public String getRole() {
        return "Model Owner";
    }

    @Override
    public void displayProfile() {
        super.displayProfile();
        System.out.println("Department: " + (department.isEmpty() ? "-" : department));
        System.out.println("Team      : " + (team.isEmpty() ? "-" : team));
    }

    @Override
    public String toFileString() {
        return getId() + "|" + getUsername() + "|" + getPassword() + "|" + getName() + "|" + getEmail()
                + "|" + department + "|" + team;
    }

    public String getDepartment() { return department; }
    public String getTeam() { return team; }
    public void setDepartment(String department) { this.department = department; }
    public void setTeam(String team) { this.team = team; }
}
