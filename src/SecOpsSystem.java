package aisecops;

import java.time.LocalDate;
import java.util.Arrays;

/**
 * Holds all the records in arrays of objects and contains the business rules.
 * The menus call these methods; FileManager fills the arrays at startup and saves them.
 */
public class SecOpsSystem {
    private Person[] users = new Person[10];
    private int userCount = 0;
    private AIAsset[] assets = new AIAsset[10];
    private int assetCount = 0;
    private Threat[] threats = new Threat[10];
    private int threatCount = 0;
    private Incident[] incidents = new Incident[10];
    private int incidentCount = 0;
    private Assessment[] assessments = new Assessment[10];
    private int assessmentCount = 0;
    private SecurityTraining[] trainings = new SecurityTraining[10];
    private int trainingCount = 0;
    private TrainingRegistration[] registrations = new TrainingRegistration[10];
    private int registrationCount = 0;

    private FileManager fileManager;

    public SecOpsSystem(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    public void loadData() {
        fileManager.loadAll(this);
        // without any users nobody could log in, so make a default admin
        if (userCount == 0) {
            users[userCount++] = new Admin(1, "Default Admin", "admin@bowiestate.edu", "admin", "admin123");
            System.out.println("No user accounts found. Created default admin (username: admin, password: admin123).");
            saveData();
        }
    }

    public boolean saveData() {
        return fileManager.saveAll(this);
    }

    // doubles the size of an array when it is full
    private static <T> T[] grow(T[] array) {
        return Arrays.copyOf(array, array.length * 2);
    }

    // ===================== adding records (used by loading and by the menus) =====================

    public void addUser(Person p) throws SecOpsException {
        if (findUser(p.getId()) != null) throw new SecOpsException("duplicate user ID " + p.getId());
        if (findUser(p.getUsername()) != null) {
            throw new SecOpsException("username '" + p.getUsername() + "' is already used");
        }
        if (userCount == users.length) users = grow(users);
        users[userCount++] = p;
    }

    public void addAsset(AIAsset a) throws SecOpsException {
        if (findAsset(a.getId()) != null) throw new SecOpsException("duplicate AI model ID " + a.getId());
        if (findOwner(a.getOwnerId()) == null) {
            throw new SecOpsException("model owner ID " + a.getOwnerId() + " does not exist");
        }
        if (assetCount == assets.length) assets = grow(assets);
        assets[assetCount++] = a;
    }

    public void addThreat(Threat t) throws SecOpsException {
        if (findThreat(t.getId()) != null) throw new SecOpsException("duplicate threat ID " + t.getId());
        if (threatCount == threats.length) threats = grow(threats);
        threats[threatCount++] = t;
    }

    public void addIncident(Incident i) throws SecOpsException {
        if (findIncident(i.getId()) != null) throw new SecOpsException("duplicate incident ID " + i.getId());
        if (findAsset(i.getAssetId()) == null || findThreat(i.getThreatId()) == null) {
            throw new SecOpsException("incident refers to an AI model or threat that does not exist");
        }
        if (i.getAnalystId() != 0 && findAnalyst(i.getAnalystId()) == null) {
            throw new SecOpsException("incident is assigned to analyst " + i.getAnalystId() + " who does not exist");
        }
        if (incidentCount == incidents.length) incidents = grow(incidents);
        incidents[incidentCount++] = i;
    }

    public void addAssessment(Assessment a) throws SecOpsException {
        if (findAssessment(a.getId()) != null) throw new SecOpsException("duplicate assessment ID " + a.getId());
        if (findAsset(a.getAssetId()) == null) {
            throw new SecOpsException("assessment refers to AI model " + a.getAssetId() + " which does not exist");
        }
        if (assessmentCount == assessments.length) assessments = grow(assessments);
        assessments[assessmentCount++] = a;
    }

    public void addTraining(SecurityTraining t) throws SecOpsException {
        if (findTraining(t.getId()) != null) throw new SecOpsException("duplicate training ID " + t.getId());
        if (trainingCount == trainings.length) trainings = grow(trainings);
        trainings[trainingCount++] = t;
    }

    public void addRegistration(TrainingRegistration r) throws SecOpsException {
        if (findRegistrationById(r.getId()) != null) throw new SecOpsException("duplicate registration ID " + r.getId());
        if (findTraining(r.getTrainingId()) == null || findUser(r.getUserId()) == null) {
            throw new SecOpsException("registration refers to a training or user that does not exist");
        }
        if (registrationCount == registrations.length) registrations = grow(registrations);
        registrations[registrationCount++] = r;
    }

    // ===================== finding records =====================

    // overloaded: find by ID...
    public Person findUser(int id) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getId() == id) return users[i];
        }
        return null;
    }

    // ...or by username (not case sensitive)
    public Person findUser(String username) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equalsIgnoreCase(username)) return users[i];
        }
        return null;
    }

    public Analyst findAnalyst(int id) {
        Person p = findUser(id);
        return (p instanceof Analyst) ? (Analyst) p : null;
    }

    public ModelOwner findOwner(int id) {
        Person p = findUser(id);
        return (p instanceof ModelOwner) ? (ModelOwner) p : null;
    }

    public AIAsset findAsset(int id) {
        for (int i = 0; i < assetCount; i++) {
            if (assets[i].getId() == id) return assets[i];
        }
        return null;
    }

    public Threat findThreat(int id) {
        for (int i = 0; i < threatCount; i++) {
            if (threats[i].getId() == id) return threats[i];
        }
        return null;
    }

    public Incident findIncident(int id) {
        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].getId() == id) return incidents[i];
        }
        return null;
    }

    public Assessment findAssessment(int id) {
        for (int i = 0; i < assessmentCount; i++) {
            if (assessments[i].getId() == id) return assessments[i];
        }
        return null;
    }

    public SecurityTraining findTraining(int id) {
        for (int i = 0; i < trainingCount; i++) {
            if (trainings[i].getId() == id) return trainings[i];
        }
        return null;
    }

    public TrainingRegistration findRegistrationById(int id) {
        for (int i = 0; i < registrationCount; i++) {
            if (registrations[i].getId() == id) return registrations[i];
        }
        return null;
    }

    // the person's current (not cancelled) registration for a training, or null
    public TrainingRegistration findRegistration(int trainingId, int userId) {
        for (int i = 0; i < registrationCount; i++) {
            TrainingRegistration r = registrations[i];
            if (r.getTrainingId() == trainingId && r.getUserId() == userId && r.isActive()) return r;
        }
        return null;
    }

    public String getUserName(int userId) {
        Person p = findUser(userId);
        return p == null ? "Unassigned" : p.getName();
    }

    public String getAssetName(int assetId) {
        AIAsset a = findAsset(assetId);
        return a == null ? "Unknown" : a.getName();
    }

    public String getThreatLabel(int threatId) {
        Threat t = findThreat(threatId);
        return t == null ? "General review" : t.getCode() + " " + t.getName();
    }

    // ===================== accounts =====================

    public Person login(String username, String password) {
        Person p = findUser(username);
        if (p != null && p.checkPassword(password)) {
            return p;
        }
        return null;
    }

    public ModelOwner registerModelOwner(String name, String email, String username, String password)
            throws SecOpsException {
        checkNewAccount(name, email, username, password);
        ModelOwner o = new ModelOwner(nextUserId("Model Owner", 4001), name, email, username, password);
        addUser(o);
        return o;
    }

    public Analyst addAnalyst(String name, String email, String username, String password) throws SecOpsException {
        checkNewAccount(name, email, username, password);
        Analyst a = new Analyst(nextUserId("Analyst", 3001), name, email, username, password);
        addUser(a);
        return a;
    }

    public SecurityManager addManager(String name, String email, String username, String password, String team)
            throws SecOpsException {
        checkNewAccount(name, email, username, password);
        SecurityManager m = new SecurityManager(nextStaffId(), name, email, username, password, team);
        addUser(m);
        return m;
    }

    public Admin addAdmin(String name, String email, String username, String password) throws SecOpsException {
        checkNewAccount(name, email, username, password);
        Admin a = new Admin(nextStaffId(), name, email, username, password);
        addUser(a);
        return a;
    }

    public void resetPassword(int userId, String newPassword) throws SecOpsException {
        Person p = findUser(userId);
        if (p == null) throw new SecOpsException("No user with ID " + userId);
        if (newPassword.length() < 6) throw new SecOpsException("Password must be at least 6 characters.");
        p.setPassword(newPassword);
    }

    private void checkNewAccount(String name, String email, String username, String password) throws SecOpsException {
        if (name.trim().isEmpty()) throw new SecOpsException("Name is required.");
        if (!email.contains("@") || !email.contains(".")) throw new SecOpsException("Email address is not valid.");
        if (!username.matches("[A-Za-z0-9_]{3,20}")) {
            throw new SecOpsException("Username must be 3-20 letters, numbers or underscores.");
        }
        if (findUser(username) != null) throw new SecOpsException("That username is already taken.");
        if (password.length() < 6) throw new SecOpsException("Password must be at least 6 characters.");
    }

    // analysts get IDs from 3001, model owners from 4001
    private int nextUserId(String role, int firstId) {
        int next = firstId;
        for (int i = 0; i < userCount; i++) {
            if (users[i].getRole().equals(role) && users[i].getId() >= next) next = users[i].getId() + 1;
        }
        return next;
    }

    // admins and managers share IDs 1-999
    private int nextStaffId() {
        int next = 1;
        for (int i = 0; i < userCount; i++) {
            if ((users[i] instanceof Admin || users[i] instanceof SecurityManager) && users[i].getId() >= next) {
                next = users[i].getId() + 1;
            }
        }
        return next;
    }

    // ===================== next IDs for new records =====================

    public int nextAssetId() {
        int next = 1;
        for (int i = 0; i < assetCount; i++) next = Math.max(next, assets[i].getId() + 1);
        return next;
    }

    public int nextThreatId() {
        int next = 1;
        for (int i = 0; i < threatCount; i++) next = Math.max(next, threats[i].getId() + 1);
        return next;
    }

    public int nextTrainingId() {
        int next = 1;
        for (int i = 0; i < trainingCount; i++) next = Math.max(next, trainings[i].getId() + 1);
        return next;
    }

    private int nextIncidentId() {
        int next = 1;
        for (int i = 0; i < incidentCount; i++) next = Math.max(next, incidents[i].getId() + 1);
        return next;
    }

    private int nextAssessmentId() {
        int next = 1;
        for (int i = 0; i < assessmentCount; i++) next = Math.max(next, assessments[i].getId() + 1);
        return next;
    }

    private int nextRegistrationId() {
        int next = 1;
        for (int i = 0; i < registrationCount; i++) next = Math.max(next, registrations[i].getId() + 1);
        return next;
    }

    // ===================== AI models =====================

    public void registerAsset(ModelOwner owner, AIAsset asset) throws SecOpsException {
        if (asset.getOwnerId() != owner.getId()) throw new SecOpsException("You can only register your own models.");
        if (asset.getName().trim().isEmpty()) throw new SecOpsException("Model name is required.");
        // new models always start in testing until they pass an assessment
        asset.setStatus(AIAsset.TESTING);
        addAsset(asset);
    }

    public int countOpenIncidents(int assetId) {
        int count = 0;
        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].getAssetId() == assetId && incidents[i].isOpen()) count++;
        }
        return count;
    }

    // the risk score includes the model type (polymorphism) and its open incidents
    public int riskScore(AIAsset a) {
        return a.calculateRiskScore(countOpenIncidents(a.getId()));
    }

    // overloaded search: by keyword, by keyword and type, or by keyword, type and minimum risk score
    public AIAsset[] searchAssets(String keyword) {
        return searchAssets(keyword, "", 0);
    }

    public AIAsset[] searchAssets(String keyword, String type) {
        return searchAssets(keyword, type, 0);
    }

    public AIAsset[] searchAssets(String keyword, String type, int minRiskScore) {
        AIAsset[] results = new AIAsset[assetCount];
        int found = 0;
        String k = keyword.toLowerCase();
        for (int i = 0; i < assetCount; i++) {
            AIAsset a = assets[i];
            if (!type.isEmpty() && !a.getType().equalsIgnoreCase(type)) continue;
            if (riskScore(a) < minRiskScore) continue;
            if (a.getName().toLowerCase().contains(k) || a.getDescription().toLowerCase().contains(k)) {
                results[found++] = a;
            }
        }
        return Arrays.copyOf(results, found);
    }

    public AIAsset[] getAssetsForOwner(int ownerId) {
        AIAsset[] result = new AIAsset[assetCount];
        int n = 0;
        for (int i = 0; i < assetCount; i++) {
            if (assets[i].getOwnerId() == ownerId) result[n++] = assets[i];
        }
        return Arrays.copyOf(result, n);
    }

    // the most recent completed assessment for a model, or null
    public Assessment latestCompletedAssessment(int assetId) {
        Assessment latest = null;
        for (int i = 0; i < assessmentCount; i++) {
            Assessment a = assessments[i];
            if (a.getAssetId() == assetId && a.getStatus().equals(Assessment.COMPLETED)) {
                if (latest == null || a.getDate().isAfter(latest.getDate())) latest = a;
            }
        }
        return latest;
    }

    // who may change a model's status, and when it may go live
    public void changeAssetStatus(Person actor, int assetId, String newStatus) throws SecOpsException {
        AIAsset a = findAsset(assetId);
        if (a == null) throw new SecOpsException("No AI model with ID " + assetId);
        boolean manager = actor instanceof SecurityManager;

        if (!manager) {
            if (!(actor instanceof ModelOwner) || a.getOwnerId() != actor.getId()) {
                throw new SecOpsException("You can only change the status of your own models.");
            }
            if (a.getStatus().equals(AIAsset.QUARANTINED)) {
                throw new SecOpsException("This model is quarantined. Only a security manager can release it.");
            }
            if (newStatus.equals(AIAsset.QUARANTINED)) {
                throw new SecOpsException("Only a security manager can quarantine a model.");
            }
        }
        if (a.getStatus().equals(newStatus)) throw new SecOpsException("The model is already " + newStatus + ".");

        // rule: a model can only go live after passing a security assessment, with no serious open incidents
        if (newStatus.equals(AIAsset.ACTIVE)) {
            Assessment last = latestCompletedAssessment(assetId);
            if (last == null || !last.getResult().equals(Assessment.PASS)) {
                throw new SecOpsException("This model needs to pass a security assessment before it can be deployed.");
            }
            for (int i = 0; i < incidentCount; i++) {
                Incident inc = incidents[i];
                if (inc.getAssetId() == assetId && inc.isOpen() && inc.isHighSeverity()) {
                    throw new SecOpsException("Incident #" + inc.getId() + " (" + inc.getSeverity()
                            + ") is still open on this model. Resolve it before deploying.");
                }
            }
            if (a.getDeployedDate() == null) a.setDeployedDate(LocalDate.now());
        }
        a.setStatus(newStatus);
    }

    // ===================== threats =====================

    public Threat[] getThreatsFor(AIAsset asset) {
        Threat[] result = new Threat[threatCount];
        int n = 0;
        for (int i = 0; i < threatCount; i++) {
            if (threats[i].appliesTo(asset)) result[n++] = threats[i];
        }
        return Arrays.copyOf(result, n);
    }

    // ===================== incidents =====================

    public Incident reportIncident(Person reporter, int assetId, int threatId, String severity, String description)
            throws SecOpsException {
        AIAsset a = findAsset(assetId);
        if (a == null) throw new SecOpsException("No AI model with ID " + assetId);
        Threat t = findThreat(threatId);
        if (t == null) throw new SecOpsException("No threat with ID " + threatId);
        if (reporter instanceof ModelOwner && a.getOwnerId() != reporter.getId()) {
            throw new SecOpsException("You can only report incidents on your own models.");
        }
        if (!t.appliesTo(a)) {
            throw new SecOpsException(t.getCode() + " applies to " + t.getAppliesTo() + " models, not " + a.getType() + " models.");
        }
        // rule: no duplicate open incident for the same model and threat
        for (int i = 0; i < incidentCount; i++) {
            Incident other = incidents[i];
            if (other.getAssetId() == assetId && other.getThreatId() == threatId && other.isOpen()) {
                throw new SecOpsException("Incident #" + other.getId() + " is already open for this model and threat.");
            }
        }
        Incident inc = new Incident(nextIncidentId(), assetId, threatId, reporter.getId(), severity, description);
        addIncident(inc);

        // rule: a critical incident quarantines the model straight away
        if (severity.equals("Critical") && !a.getStatus().equals(AIAsset.RETIRED)) {
            a.setStatus(AIAsset.QUARANTINED);
        }
        return inc;
    }

    public int countOpenCases(int analystId) {
        int count = 0;
        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].getAnalystId() == analystId && incidents[i].isOpen()) count++;
        }
        return count;
    }

    public void assignIncident(int incidentId, int analystId) throws SecOpsException {
        Incident inc = findIncident(incidentId);
        if (inc == null) throw new SecOpsException("No incident with ID " + incidentId);
        Analyst an = findAnalyst(analystId);
        if (an == null) throw new SecOpsException("No analyst with ID " + analystId);
        if (!inc.isOpen()) throw new SecOpsException("This incident is already " + inc.getStatus() + ".");
        if (inc.getAnalystId() == analystId) throw new SecOpsException(an.getName() + " is already assigned.");
        // rule: analysts have a limit on open cases
        if (countOpenCases(analystId) >= an.getMaxCases()) {
            throw new SecOpsException(an.getName() + " already has " + an.getMaxCases() + " open cases (their limit).");
        }
        inc.assignTo(analystId, an.getName());
    }

    public void updateIncidentStatus(Person actor, int incidentId, String newStatus, String note) throws SecOpsException {
        Incident inc = findIncident(incidentId);
        if (inc == null) throw new SecOpsException("No incident with ID " + incidentId);
        boolean manager = actor instanceof SecurityManager;
        // rule: analysts can only work on incidents assigned to them
        if (!manager && inc.getAnalystId() != actor.getId()) {
            throw new SecOpsException("That incident is not assigned to you.");
        }
        if (newStatus.equals(Incident.CLOSED) && !manager) {
            throw new SecOpsException("Only a security manager can close an incident.");
        }
        if (inc.getStatus().equals(Incident.CLOSED)) throw new SecOpsException("This incident is already closed.");
        // incidents only move forward: Open -> Investigating -> Contained -> Resolved -> Closed
        if (Incident.statusIndex(newStatus) <= Incident.statusIndex(inc.getStatus())) {
            throw new SecOpsException("The incident is already " + inc.getStatus() + ". It can only move forward.");
        }
        inc.changeStatus(newStatus, note);
    }

    // analysts are matched to incidents by their specialties
    public int calculateMatchScore(Analyst an, Incident inc) {
        Threat t = findThreat(inc.getThreatId());
        AIAsset a = findAsset(inc.getAssetId());
        int score = 0;
        if (an.hasSpecialty(t.getName())) score += 25;
        if (an.hasSpecialty(t.getCategory())) score += 20;
        if (an.hasSpecialty(a.getType())) score += 10;
        score += Math.min(an.getYearsExperience(), 10);
        score -= countOpenCases(an.getId()) * 5;   // prefer analysts who are less busy
        return Math.max(score, 0);
    }

    // analysts with room for another case, best match first
    public Analyst[] suggestAnalysts(Incident inc) {
        Analyst[] list = new Analyst[userCount];
        int n = 0;
        for (int i = 0; i < userCount; i++) {
            if (users[i] instanceof Analyst) {
                Analyst an = (Analyst) users[i];
                if (countOpenCases(an.getId()) < an.getMaxCases()) list[n++] = an;
            }
        }
        // selection sort by score, highest first
        for (int i = 0; i < n - 1; i++) {
            int best = i;
            for (int j = i + 1; j < n; j++) {
                if (calculateMatchScore(list[j], inc) > calculateMatchScore(list[best], inc)) best = j;
            }
            Analyst temp = list[i];
            list[i] = list[best];
            list[best] = temp;
        }
        return Arrays.copyOf(list, n);
    }

    public Incident[] getIncidentsForAnalyst(int analystId) {
        Incident[] result = new Incident[incidentCount];
        int n = 0;
        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].getAnalystId() == analystId) result[n++] = incidents[i];
        }
        return Arrays.copyOf(result, n);
    }

    public Incident[] getIncidentsForOwner(int ownerId) {
        Incident[] result = new Incident[incidentCount];
        int n = 0;
        for (int i = 0; i < incidentCount; i++) {
            AIAsset a = findAsset(incidents[i].getAssetId());
            if (a.getOwnerId() == ownerId) result[n++] = incidents[i];
        }
        return Arrays.copyOf(result, n);
    }

    public Incident[] getOpenIncidents() {
        Incident[] result = new Incident[incidentCount];
        int n = 0;
        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].isOpen()) result[n++] = incidents[i];
        }
        return Arrays.copyOf(result, n);
    }

    // ===================== assessments =====================

    public Assessment requestAssessment(ModelOwner owner, int assetId, int threatId, String reason) throws SecOpsException {
        AIAsset a = findAsset(assetId);
        if (a == null || a.getOwnerId() != owner.getId()) throw new SecOpsException("You don't own an AI model with ID " + assetId);
        if (threatId != 0 && findThreat(threatId) == null) throw new SecOpsException("No threat with ID " + threatId);
        if (a.getStatus().equals(AIAsset.RETIRED)) throw new SecOpsException("This model is retired.");
        for (int i = 0; i < assessmentCount; i++) {
            Assessment other = assessments[i];
            boolean waiting = other.getStatus().equals(Assessment.REQUESTED) || other.getStatus().equals(Assessment.SCHEDULED);
            if (other.getAssetId() == assetId && waiting) {
                throw new SecOpsException("Assessment #" + other.getId() + " is already waiting for this model.");
            }
        }
        Assessment as = new Assessment(nextAssessmentId(), assetId, threatId, reason);
        addAssessment(as);
        return as;
    }

    public void scheduleAssessment(int assessmentId, int analystId, LocalDate date) throws SecOpsException {
        Assessment as = findAssessment(assessmentId);
        if (as == null) throw new SecOpsException("No assessment with ID " + assessmentId);
        if (!as.getStatus().equals(Assessment.REQUESTED)) throw new SecOpsException("This assessment is already " + as.getStatus() + ".");
        Analyst an = findAnalyst(analystId);
        if (an == null) throw new SecOpsException("No analyst with ID " + analystId);
        if (!date.isAfter(LocalDate.now())) throw new SecOpsException("The assessment date must be in the future.");
        // rule: an analyst can only run one assessment per day
        for (int i = 0; i < assessmentCount; i++) {
            Assessment other = assessments[i];
            if (other.getAnalystId() == analystId && other.getStatus().equals(Assessment.SCHEDULED) && date.equals(other.getDate())) {
                throw new SecOpsException(an.getName() + " already has assessment #" + other.getId() + " on " + date + ".");
            }
        }
        as.schedule(analystId, date);
    }

    public void recordAssessment(Analyst an, int assessmentId, boolean passed, String findings) throws SecOpsException {
        Assessment as = findAssessment(assessmentId);
        if (as == null || as.getAnalystId() != an.getId()) throw new SecOpsException("You don't have an assessment with ID " + assessmentId);
        if (!as.getStatus().equals(Assessment.SCHEDULED)) throw new SecOpsException("This assessment is " + as.getStatus() + ".");
        if (as.getDate().isAfter(LocalDate.now())) throw new SecOpsException("This assessment hasn't happened yet (" + as.getDate() + ").");
        as.complete(passed, findings);
    }

    public void cancelAssessment(int assessmentId) throws SecOpsException {
        Assessment as = findAssessment(assessmentId);
        if (as == null) throw new SecOpsException("No assessment with ID " + assessmentId);
        if (as.getStatus().equals(Assessment.COMPLETED) || as.getStatus().equals(Assessment.CANCELLED)) {
            throw new SecOpsException("This assessment is already " + as.getStatus() + ".");
        }
        as.setStatus(Assessment.CANCELLED);
    }

    public Assessment[] getAssessmentsForAsset(int assetId) {
        Assessment[] result = new Assessment[assessmentCount];
        int n = 0;
        for (int i = 0; i < assessmentCount; i++) {
            if (assessments[i].getAssetId() == assetId) result[n++] = assessments[i];
        }
        return Arrays.copyOf(result, n);
    }

    public Assessment[] getAssessmentsForAnalyst(int analystId) {
        Assessment[] result = new Assessment[assessmentCount];
        int n = 0;
        for (int i = 0; i < assessmentCount; i++) {
            if (assessments[i].getAnalystId() == analystId) result[n++] = assessments[i];
        }
        return Arrays.copyOf(result, n);
    }

    // ===================== training =====================

    // number of seats taken (cancelled registrations don't count)
    public int countRegistrations(int trainingId) {
        int count = 0;
        for (int i = 0; i < registrationCount; i++) {
            if (registrations[i].getTrainingId() == trainingId && registrations[i].isActive()) count++;
        }
        return count;
    }

    public TrainingRegistration registerForTraining(Person p, int trainingId) throws SecOpsException {
        SecurityTraining t = findTraining(trainingId);
        if (t == null) throw new SecOpsException("No training with ID " + trainingId);
        if (!t.isOpenForRegistration()) throw new SecOpsException("Registration is closed for this training.");
        // rule: no duplicate registrations
        if (findRegistration(trainingId, p.getId()) != null) {
            throw new SecOpsException("You are already registered for \"" + t.getTitle() + "\".");
        }
        // rule: capacity limit
        if (countRegistrations(trainingId) >= t.getCapacity()) {
            throw new SecOpsException("Sorry, \"" + t.getTitle() + "\" is full (capacity " + t.getCapacity() + ").");
        }
        TrainingRegistration r = new TrainingRegistration(nextRegistrationId(), trainingId, p.getId());
        addRegistration(r);
        return r;
    }

    public void cancelRegistration(Person p, int trainingId) throws SecOpsException {
        TrainingRegistration r = findRegistration(trainingId, p.getId());
        if (r == null) throw new SecOpsException("You are not registered for training " + trainingId);
        if (!findTraining(trainingId).isOpenForRegistration()) {
            throw new SecOpsException("This training has already taken place or was closed.");
        }
        r.setStatus(TrainingRegistration.CANCELLED);
    }

    public void markAttendance(int trainingId, int userId, boolean attended) throws SecOpsException {
        TrainingRegistration r = findRegistration(trainingId, userId);
        if (r == null) throw new SecOpsException("That person is not registered for this training.");
        if (findTraining(trainingId).getDate().isAfter(LocalDate.now())) {
            throw new SecOpsException("Attendance can only be recorded on or after the training date.");
        }
        r.setStatus(attended ? TrainingRegistration.ATTENDED : TrainingRegistration.NO_SHOW);
    }

    public void completeTraining(int trainingId) throws SecOpsException {
        SecurityTraining t = findTraining(trainingId);
        if (t == null) throw new SecOpsException("No training with ID " + trainingId);
        if (!t.getStatus().equals(SecurityTraining.SCHEDULED)) throw new SecOpsException("Training is already " + t.getStatus());
        if (t.getDate().isAfter(LocalDate.now())) throw new SecOpsException("The training hasn't happened yet.");
        t.setStatus(SecurityTraining.COMPLETED);
        // anyone still just "Registered" didn't have attendance taken, so count them as no-shows
        for (int i = 0; i < registrationCount; i++) {
            TrainingRegistration r = registrations[i];
            if (r.getTrainingId() == trainingId && r.getStatus().equals(TrainingRegistration.REGISTERED)) {
                r.setStatus(TrainingRegistration.NO_SHOW);
            }
        }
    }

    public void cancelTraining(int trainingId) throws SecOpsException {
        SecurityTraining t = findTraining(trainingId);
        if (t == null) throw new SecOpsException("No training with ID " + trainingId);
        if (!t.getStatus().equals(SecurityTraining.SCHEDULED)) throw new SecOpsException("Training is already " + t.getStatus());
        t.setStatus(SecurityTraining.CANCELLED);
    }

    public void changeCapacity(int trainingId, int newCapacity) throws SecOpsException {
        SecurityTraining t = findTraining(trainingId);
        if (t == null) throw new SecOpsException("No training with ID " + trainingId);
        int taken = countRegistrations(trainingId);
        if (newCapacity < taken) {
            throw new SecOpsException(taken + " people are already registered, capacity can't be lower than that.");
        }
        t.setCapacity(newCapacity);
    }

    public SecurityTraining[] getUpcomingTrainings() {
        SecurityTraining[] result = new SecurityTraining[trainingCount];
        int n = 0;
        for (int i = 0; i < trainingCount; i++) {
            if (trainings[i].isOpenForRegistration()) result[n++] = trainings[i];
        }
        return Arrays.copyOf(result, n);
    }

    public TrainingRegistration[] getRegistrationsForTraining(int trainingId) {
        TrainingRegistration[] result = new TrainingRegistration[registrationCount];
        int n = 0;
        for (int i = 0; i < registrationCount; i++) {
            if (registrations[i].getTrainingId() == trainingId) result[n++] = registrations[i];
        }
        return Arrays.copyOf(result, n);
    }

    public TrainingRegistration[] getRegistrationsForUser(int userId) {
        TrainingRegistration[] result = new TrainingRegistration[registrationCount];
        int n = 0;
        for (int i = 0; i < registrationCount; i++) {
            if (registrations[i].getUserId() == userId) result[n++] = registrations[i];
        }
        return Arrays.copyOf(result, n);
    }

    // ===================== full arrays (used for listing and saving) =====================

    public Person[] getUsers() { return Arrays.copyOf(users, userCount); }
    public AIAsset[] getAssets() { return Arrays.copyOf(assets, assetCount); }
    public Threat[] getThreats() { return Arrays.copyOf(threats, threatCount); }
    public Incident[] getIncidents() { return Arrays.copyOf(incidents, incidentCount); }
    public Assessment[] getAssessments() { return Arrays.copyOf(assessments, assessmentCount); }
    public SecurityTraining[] getTrainings() { return Arrays.copyOf(trainings, trainingCount); }
    public TrainingRegistration[] getRegistrations() { return Arrays.copyOf(registrations, registrationCount); }

    public Analyst[] getAnalysts() {
        Analyst[] result = new Analyst[userCount];
        int n = 0;
        for (int i = 0; i < userCount; i++) {
            if (users[i] instanceof Analyst) result[n++] = (Analyst) users[i];
        }
        return Arrays.copyOf(result, n);
    }

    public ModelOwner[] getOwners() {
        ModelOwner[] result = new ModelOwner[userCount];
        int n = 0;
        for (int i = 0; i < userCount; i++) {
            if (users[i] instanceof ModelOwner) result[n++] = (ModelOwner) users[i];
        }
        return Arrays.copyOf(result, n);
    }
}
