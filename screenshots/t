## Screenshots

> Start from a fresh copy of the project, and take them in this order. The early ones only look at data; the later ones change it.

### 1. Startup
Run the program from the project folder:
```
javac -d out src/aisecops/*.java
java -cp out aisecops.Main
```
The records load automatically from the `data` folder.

![Startup](screenshots/01-startup.png)

### 2. AI tools and risk scores
Log in as the manager and list every AI tool:
```
1            (Login)
manager
secure123
1            (AI model inventory)
1            (List all AI models)
```
![AI tools with risk scores](screenshots/02-risk-scores.png)

View one tool's details:
```
1            (AI model inventory)
3            (View a model)
1            (BSU Help Desk Chatbot)
```
![Model details](screenshots/02-model-details.png)

### 3. Threat catalog
Still logged in as the manager:
```
2            (Threat catalog)
1            (List threats)
```
![Threat catalog](screenshots/03-threat-catalog.png)

### 4. Analyst matching
Still logged in as the manager. Take the screenshot when the suggested analysts appear, then type the analyst ID:
```
3            (Incidents)
4            (Assign an analyst)
4            (Incident ID)
3003         (Analyst ID: Lina Chen)
```
![Analyst matching](screenshots/04-analyst-matching.png)

### 5. Incident history
Still logged in as the manager:
```
3            (Incidents)
3            (View an incident's history)
1            (Incident ID)
0            (Logout)
```
![Incident history](screenshots/05-incident-history.png)

### 6. Safety rules

**An AI tool can't go live until it passes a security test**
```
1            (Login)
nadia
owner123
6            (Deploy, pause or retire a model)
2            (Admissions Essay Assistant)
1            (Deploy)
```
![Can't deploy untested](screenshots/06a-deploy-refused.png)

**The same problem can't be reported twice**

Still logged in as nadia:
```
8            (Report a security incident)
1            (BSU Help Desk Chatbot)
1            (Threat: LLM01 Prompt Injection)
3            (Severity: High)
Chatbot ignored its rules again
0            (Logout)
```
![Duplicate incident refused](screenshots/06b-duplicate-refused.png)

**A quarantined tool is locked**
```
1            (Login)
grace
owner123
6            (Deploy, pause or retire a model)
4            (Network Anomaly Detector)
1            (Deploy)
0            (Logout)
```
![Quarantined tool locked](screenshots/06c-quarantine.png)

**Trainings can't be overbooked**

Omar takes the last seat:
```
1            (Login)
omar
owner123
13           (Register for a training)
2            (Securing AI Training Data)
0            (Logout)
```
Then Nadia tries:
```
1            (Login)
nadia
owner123
13           (Register for a training)
2            (Securing AI Training Data)
0            (Logout)
```
![Training full](screenshots/06d-training-full.png)

### 7. Reports
```
1            (Login)
manager
secure123
6            (Reports)
1            (Incident summary)
6            (Reports)
3            (AI model risk report)
0            (Logout)
```
![Incident summary](screenshots/07a-incident-summary.png)
![Risk report](screenshots/07b-risk-report.png)

### 8. Data saved in files
Open `data/incidents.txt` in any text editor. Each line is one incident, and the end of the line holds its dated history.

![Data file](screenshots/08-data-file.png)
