package aisecops;

/**
 * AI security analyst - investigates incidents and runs security assessments on AI models.
 */
public class Analyst extends Person {
    private String[] specialties;      // e.g. Prompt Injection, Data Integrity, LLM
    private String[] certifications;
    private int yearsExperience;
    private int maxCases;              // most open incidents they can handle at once

    // used when an admin first creates the account
    public Analyst(int id, String name, String email, String username, String password) {
        this(id, name, email, username, password, new String[0], new String[0], 0, 4);
    }

    public Analyst(int id, String name, String email, String username, String password,
                   String[] specialties, String[] certifications, int yearsExperience, int maxCases) {
        super(id, name, email, username, password);
        this.specialties = specialties;
        this.certifications = certifications;
        this.yearsExperience = yearsExperience;
        this.maxCases = maxCases;
    }

    @Override
    public String getRole() {
        return "Analyst";
    }

    @Override
    public void displayProfile() {
        super.displayProfile();
        System.out.println("Specialties   : " + (specialties.length == 0 ? "-" : String.join(", ", specialties)));
        System.out.println("Certifications: " + (certifications.length == 0 ? "-" : String.join(", ", certifications)));
        System.out.println("Years exp     : " + yearsExperience);
        System.out.println("Max cases     : " + maxCases);
    }

    @Override
    public String toFileString() {
        return getId() + "|" + getUsername() + "|" + getPassword() + "|" + getName() + "|" + getEmail()
                + "|" + FileManager.joinList(specialties) + "|" + FileManager.joinList(certifications)
                + "|" + yearsExperience + "|" + maxCases;
    }

    @Override
    public String toString() {
        return String.format("%-5d %-20s %-3d yrs  max %d cases  %s", getId(), getName(), yearsExperience, maxCases,
                String.join(", ", specialties));
    }

    public boolean hasSpecialty(String value) {
        return FileManager.containsIgnoreCase(specialties, value);
    }

    public String[] getSpecialties() { return specialties; }
    public String[] getCertifications() { return certifications; }
    public int getYearsExperience() { return yearsExperience; }
    public int getMaxCases() { return maxCases; }

    public void setSpecialties(String[] specialties) { this.specialties = specialties; }
    public void setCertifications(String[] certifications) { this.certifications = certifications; }
    public void setYearsExperience(int yearsExperience) { this.yearsExperience = yearsExperience; }

    public void setMaxCases(int maxCases) {
        if (maxCases < 1) {
            throw new IllegalArgumentException("Max cases must be at least 1");
        }
        this.maxCases = maxCases;
    }
}
