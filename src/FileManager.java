package aisecops;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

/**
 * Reads and writes all the data files.
 * Each record is one line with fields separated by "|". Lists inside a field use commas.
 * Lines starting with # are comments and blank lines are ignored.
 */
public class FileManager {
    private static final String[] FILE_NAMES = {
        "staff.txt", "analysts.txt", "model-owners.txt", "ai-models.txt", "threats.txt",
        "incidents.txt", "assessments.txt", "trainings.txt", "registrations.txt"
    };

    private String folder;
    private int skippedRecords = 0;
    private boolean readError = false;

    // default constructor: uses the "data" folder in the project root
    public FileManager() {
        this("data");
    }

    public FileManager(String folder) {
        this.folder = folder;
    }

    // ===================== loading =====================

    public void loadAll(SecOpsSystem system) {
        skippedRecords = 0;
        readError = false;
        // order matters: records that point to other records are loaded after them
        loadStaff(system);
        loadAnalysts(system);
        loadOwners(system);
        loadModels(system);
        loadThreats(system);
        loadIncidents(system);
        loadAssessments(system);
        loadTrainings(system);
        loadRegistrations(system);
        if (skippedRecords > 0) {
            System.out.println(skippedRecords + " invalid record(s) were skipped (see messages above).");
        }
        // saving would overwrite the files without the skipped records, so keep a copy of the originals first
        if (skippedRecords > 0 || readError) {
            backupFiles();
        }
    }

    private void loadStaff(SecOpsSystem system) {
        String fileName = "staff.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 7);
                int id = Integer.parseInt(f[1]);
                if (f[0].equalsIgnoreCase("ADMIN")) {
                    system.addUser(new Admin(id, f[4], f[5], f[2], f[3]));
                } else if (f[0].equalsIgnoreCase("MANAGER")) {
                    system.addUser(new SecurityManager(id, f[4], f[5], f[2], f[3], f[6]));
                } else {
                    throw new IllegalArgumentException("role must be ADMIN or MANAGER");
                }
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadAnalysts(SecOpsSystem system) {
        String fileName = "analysts.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 9);
                Analyst a = new Analyst(Integer.parseInt(f[0]), f[3], f[4], f[1], f[2], splitList(f[5]),
                        splitList(f[6]), Integer.parseInt(f[7]), Integer.parseInt(f[8]));
                if (a.getMaxCases() < 1) throw new IllegalArgumentException("max cases must be at least 1");
                system.addUser(a);
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadOwners(SecOpsSystem system) {
        String fileName = "model-owners.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 7);
                system.addUser(new ModelOwner(Integer.parseInt(f[0]), f[3], f[4], f[1], f[2], f[5], f[6]));
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadModels(SecOpsSystem system) {
        String fileName = "ai-models.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 12);
                int id = Integer.parseInt(f[1]);
                int ownerId = Integer.parseInt(f[3]);
                String status = checkOneOf(f[7], AIAsset.TESTING, AIAsset.ACTIVE, AIAsset.QUARANTINED, AIAsset.RETIRED);
                LocalDate deployed = f[8].isEmpty() ? null : LocalDate.parse(f[8]);

                AIAsset a;
                if (f[0].equalsIgnoreCase("LLM")) {
                    a = new LanguageModel(id, f[2], ownerId, f[4], f[5], f[6], status, deployed,
                            f[9], parseBoolean(f[10]), parseBoolean(f[11]));
                } else if (f[0].equalsIgnoreCase("PREDICTIVE")) {
                    a = new PredictiveModel(id, f[2], ownerId, f[4], f[5], f[6], status, deployed,
                            f[9], f[10], parseBoolean(f[11]));
                } else {
                    throw new IllegalArgumentException("type must be LLM or PREDICTIVE");
                }
                system.addAsset(a);
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadThreats(SecOpsSystem system) {
        String fileName = "threats.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 8);
                String appliesTo = checkOneOf(f[4], "LLM", "Predictive", "All");
                String severity = checkOneOf(f[5], Incident.SEVERITIES);
                system.addThreat(new Threat(Integer.parseInt(f[0]), f[1], f[2], f[3], appliesTo, severity, f[6], f[7]));
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadIncidents(SecOpsSystem system) {
        String fileName = "incidents.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 10);
                String severity = checkOneOf(f[5], Incident.SEVERITIES);
                String status = checkOneOf(f[6], Incident.STATUS_ORDER);
                system.addIncident(new Incident(Integer.parseInt(f[0]), Integer.parseInt(f[1]), Integer.parseInt(f[2]),
                        Integer.parseInt(f[3]), LocalDate.parse(f[4]), severity, status, Integer.parseInt(f[7]), f[8], f[9]));
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadAssessments(SecOpsSystem system) {
        String fileName = "assessments.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 8);
                String status = checkOneOf(f[5], Assessment.REQUESTED, Assessment.SCHEDULED, Assessment.COMPLETED, Assessment.CANCELLED);
                String result = checkOneOf(f[6], Assessment.PENDING, Assessment.PASS, Assessment.FAIL);
                int analystId = Integer.parseInt(f[3]);
                LocalDate date = f[4].isEmpty() ? null : LocalDate.parse(f[4]);
                // a scheduled or completed assessment must say who and when
                boolean needsAnalyst = status.equals(Assessment.SCHEDULED) || status.equals(Assessment.COMPLETED);
                if (needsAnalyst && (date == null || system.findAnalyst(analystId) == null)) {
                    throw new IllegalArgumentException("a " + status + " assessment needs a date and an existing analyst");
                }
                system.addAssessment(new Assessment(Integer.parseInt(f[0]), Integer.parseInt(f[1]), Integer.parseInt(f[2]),
                        analystId, date, status, result, f[7]));
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadTrainings(SecOpsSystem system) {
        String fileName = "trainings.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 11);
                int id = Integer.parseInt(f[1]);
                LocalDate date = LocalDate.parse(f[3]);
                String time = checkTime(f[4]);
                int capacity = Integer.parseInt(f[6]);
                String status = checkOneOf(f[7], SecurityTraining.SCHEDULED, SecurityTraining.COMPLETED, SecurityTraining.CANCELLED);
                SecurityTraining t;
                if (f[0].equalsIgnoreCase("WORKSHOP")) {
                    t = new Workshop(id, f[2], date, time, f[5], capacity, status, f[8], f[9], f[10]);
                } else if (f[0].equalsIgnoreCase("EXERCISE")) {
                    t = new TabletopExercise(id, f[2], date, time, f[5], capacity, status, f[8], f[9], Integer.parseInt(f[10]));
                } else {
                    throw new IllegalArgumentException("type must be WORKSHOP or EXERCISE");
                }
                system.addTraining(t);
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    private void loadRegistrations(SecOpsSystem system) {
        String fileName = "registrations.txt";
        String[] lines = readLines(fileName);
        for (int i = 0; i < lines.length; i++) {
            if (isSkippable(lines[i])) continue;
            try {
                String[] f = splitLine(lines[i], 5);
                String status = checkOneOf(f[4], TrainingRegistration.REGISTERED, TrainingRegistration.CANCELLED,
                        TrainingRegistration.ATTENDED, TrainingRegistration.NO_SHOW);
                TrainingRegistration r = new TrainingRegistration(Integer.parseInt(f[0]), Integer.parseInt(f[1]),
                        Integer.parseInt(f[2]), LocalDate.parse(f[3]), status);
                // the duplicate-registration rule also applies to the file
                if (r.isActive() && system.findRegistration(r.getTrainingId(), r.getUserId()) != null) {
                    throw new IllegalArgumentException("user " + r.getUserId() + " is already registered for training " + r.getTrainingId());
                }
                system.addRegistration(r);
            } catch (Exception e) {
                reportBadLine(fileName, i + 1, e);
            }
        }
    }

    // reads every line of a file into an array; a missing file just gives an empty array
    private String[] readLines(String fileName) {
        File file = new File(folder, fileName);
        if (!file.exists()) {
            System.out.println("Note: " + file.getPath() + " not found. Starting with no records from it.");
            return new String[0];
        }
        String[] lines = new String[50];
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (count == lines.length) {
                    lines = Arrays.copyOf(lines, lines.length * 2);
                }
                lines[count++] = line;
            }
        } catch (IOException e) {
            readError = true;
            System.out.println("Error reading " + fileName + ": " + e.getMessage() + ". Records after line " + count + " were not loaded.");
        }
        return Arrays.copyOf(lines, count);
    }

    private boolean isSkippable(String line) {
        return line.trim().isEmpty() || line.trim().startsWith("#");
    }

    // splits a line on "|" and makes sure it has the right number of fields
    private String[] splitLine(String line, int expectedFields) {
        String[] fields = line.split("\\|", -1);
        if (fields.length != expectedFields) {
            throw new IllegalArgumentException("expected " + expectedFields + " fields but found " + fields.length);
        }
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
        }
        return fields;
    }

    private void reportBadLine(String fileName, int lineNumber, Exception e) {
        String reason;
        if (e instanceof NumberFormatException) {
            reason = "a number field is not a valid number";
        } else if (e instanceof DateTimeParseException) {
            reason = "a date is not valid (use yyyy-mm-dd)";
        } else {
            reason = e.getMessage();
        }
        System.out.println("Warning: " + fileName + " line " + lineNumber + " skipped - " + reason);
        skippedRecords++;
    }

    private String checkOneOf(String value, String... allowed) {
        for (String a : allowed) {
            if (a.equalsIgnoreCase(value)) return a;
        }
        throw new IllegalArgumentException("'" + value + "' is not a valid value here");
    }

    private boolean parseBoolean(String value) {
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        throw new IllegalArgumentException("'" + value + "' should be true or false");
    }

    private String checkTime(String value) {
        if (!value.matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            throw new IllegalArgumentException("time '" + value + "' is not valid (use hh:mm)");
        }
        return value;
    }

    private void backupFiles() {
        File backupDir = new File(folder, "backup");
        backupDir.mkdirs();
        for (String name : FILE_NAMES) {
            File original = new File(folder, name);
            if (original.isFile()) {
                try {
                    Files.copy(original.toPath(), new File(backupDir, name).toPath(), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    System.out.println("Could not back up " + name + ": " + e.getMessage());
                }
            }
        }
        System.out.println("A copy of the original data files was saved in " + backupDir.getPath()
                + " so the skipped records can be fixed by hand.");
    }

    // ===================== saving =====================

    // returns false if any file could not be written
    public boolean saveAll(SecOpsSystem system) {
        Person[] users = system.getUsers();
        String[] staff = new String[users.length];
        String[] analysts = new String[users.length];
        String[] owners = new String[users.length];
        int staffCount = 0, analystCount = 0, ownerCount = 0;
        for (Person p : users) {
            // toFileString() is overridden, so each type writes its own format
            if (p instanceof Analyst) {
                analysts[analystCount++] = p.toFileString();
            } else if (p instanceof ModelOwner) {
                owners[ownerCount++] = p.toFileString();
            } else {
                staff[staffCount++] = p.toFileString();
            }
        }

        boolean ok = true;
        ok &= writeLines("staff.txt", "# role|id|username|password|name|email|team", Arrays.copyOf(staff, staffCount));
        ok &= writeLines("analysts.txt", "# id|username|password|name|email|specialties|certifications|yearsExperience|maxCases",
                Arrays.copyOf(analysts, analystCount));
        ok &= writeLines("model-owners.txt", "# id|username|password|name|email|department|team",
                Arrays.copyOf(owners, ownerCount));

        AIAsset[] assets = system.getAssets();
        String[] lines = new String[assets.length];
        for (int i = 0; i < assets.length; i++) lines[i] = assets[i].toFileString();
        ok &= writeLines("ai-models.txt", "# LLM|id|name|ownerId|description|version|dataSensitivity|status|deployedDate|provider|publicFacing|toolAccess\n"
                + "# PREDICTIVE|id|name|ownerId|description|version|dataSensitivity|status|deployedDate|algorithm|trainingData|externalData", lines);

        Threat[] threats = system.getThreats();
        lines = new String[threats.length];
        for (int i = 0; i < threats.length; i++) lines[i] = threats[i].toFileString();
        ok &= writeLines("threats.txt", "# id|code|name|category|appliesTo|severity|description|mitigation", lines);

        Incident[] incidents = system.getIncidents();
        lines = new String[incidents.length];
        for (int i = 0; i < incidents.length; i++) lines[i] = incidents[i].toFileString();
        ok &= writeLines("incidents.txt", "# id|modelId|threatId|reportedBy|dateReported|severity|status|analystId|description|history", lines);

        Assessment[] assessments = system.getAssessments();
        lines = new String[assessments.length];
        for (int i = 0; i < assessments.length; i++) lines[i] = assessments[i].toFileString();
        ok &= writeLines("assessments.txt", "# id|modelId|threatId|analystId|date|status|result|findings", lines);

        SecurityTraining[] trainings = system.getTrainings();
        lines = new String[trainings.length];
        for (int i = 0; i < trainings.length; i++) lines[i] = trainings[i].toFileString();
        ok &= writeLines("trainings.txt", "# WORKSHOP|id|title|date|time|location|capacity|status|description|presenter|topic\n"
                + "# EXERCISE|id|title|date|time|location|capacity|status|description|scenario|threatId", lines);

        TrainingRegistration[] registrations = system.getRegistrations();
        lines = new String[registrations.length];
        for (int i = 0; i < registrations.length; i++) lines[i] = registrations[i].toFileString();
        ok &= writeLines("registrations.txt", "# id|trainingId|userId|dateRegistered|status", lines);

        return ok;
    }

    // writes to a temporary file first, so the old file is not lost if something goes wrong
    private boolean writeLines(String fileName, String header, String[] lines) {
        File dir = new File(folder);
        File target = new File(dir, fileName);
        File temp = new File(dir, fileName + ".tmp");
        try {
            if (!dir.exists() && !dir.mkdirs()) {
                throw new IOException("could not create folder " + dir.getPath());
            }
            try (PrintWriter out = new PrintWriter(new FileWriter(temp))) {
                out.println(header);
                for (String line : lines) {
                    out.println(line);
                }
                if (out.checkError()) {
                    throw new IOException("write failed");
                }
            }
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            System.out.println("Error: could not save " + fileName + " (" + e.getMessage() + "). Your latest changes may not be saved.");
            temp.delete();
            return false;
        }
    }

    // ===================== small helpers for comma lists =====================

    public static String joinList(String[] items) {
        return String.join(",", items);
    }

    public static String[] splitList(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new String[0];
        }
        String[] parts = text.split(",");
        String[] result = new String[parts.length];
        int n = 0;
        for (String part : parts) {
            if (!part.trim().isEmpty()) {
                result[n++] = part.trim();
            }
        }
        return Arrays.copyOf(result, n);
    }

    public static boolean containsIgnoreCase(String[] list, String value) {
        for (String item : list) {
            if (item.equalsIgnoreCase(value.trim())) return true;
        }
        return false;
    }
}
