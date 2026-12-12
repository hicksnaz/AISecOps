# AI SecOps – AI Security Operations System

**Bowie State University · Bowie, Maryland**

## What is this?

Bowie State uses AI tools, like a help desk chatbot and a model that spots tuition fraud. These tools can be tricked or misused. For example, someone might trick the chatbot into giving out other students' information.

AI SecOps is a Java program that helps the school's security team keep these AI tools safe. It keeps track of:
- every AI tool the school uses
- what could go wrong with each one
- problems that have happened, and who is fixing them
- security tests and staff training

## How to run it

Open a terminal **in this folder** (the one with this README), then type:

```
javac -d out src/aisecops/*.java
java -cp out aisecops.Main
```

On Windows, use `src\aisecops\*.java` in the first line.

In **VS Code** or **IntelliJ**, open this folder and run `Main.java`.

If it worked, you'll see: `Loaded 9 users, 5 AI models, 14 threats, 4 incidents.`

## Who uses it

| Role | What they do | Login | Password |
|------|--------------|-------|----------|
| **Model Owner** | Owns an AI tool, registers it, and reports problems | nadia, omar, grace, leo | owner123 |
| **Analyst** | Investigates problems and tests AI tools | ava, marcus, lina | analyst123 |
| **Security Manager** | Assigns work to analysts and oversees everything | manager | secure123 |
| **Admin** | Creates accounts and resets passwords | admin | admin123 |

## How it works

1. **Register:** an owner adds their AI tool. It starts in **Testing**, so it isn't live yet.
2. **Test:** the owner asks for a security test. The manager picks an analyst, who tests the tool and records **pass** or **fail**.
3. **Go live:** only a tool that **passed** can be switched to **Active**.
4. **Report a problem:** if something goes wrong, anyone can report an **incident**.
5. **Fix it:** the manager assigns an analyst, who moves the incident along: **Open → Investigating → Contained → Resolved**. Then the manager **closes** it.

## The rules

- An AI tool **can't go live** until it passes a security test.
- A **Critical** problem **locks the tool right away** (quarantine). Only the manager can unlock it.
- The **same problem can't be reported twice** while it's still open.
- Each analyst has a **limit** on how many cases they can work on at once.
- People can only change **their own** things: owners their own tools, analysts their own cases.
- Trainings **can't be overbooked**, and nobody can **sign up twice**.
- **Nothing is deleted.** Every incident keeps a dated history.

## Try it

- Log in as **nadia** and try to make tool 2 live. **Refused:** it hasn't passed a test.
- Log in as **nadia** and report a prompt injection on tool 1. **Refused:** one is already open.
- Log in as **grace** and try to change tool 4. **Refused:** it's locked (quarantined).
- Log in as **omar** and sign up for training 2, then log in as **nadia** and try. **Refused:** it's full.
- Log in as **manager**, open Incidents, and assign incident 4. The best-matched analysts are listed first.

## Two smart features

**Risk score (0 to 100):** how dangerous an AI tool is. The score goes up when the tool:
- sees private data
- is open to the public
- can take actions on its own, like sending email
- has problems that aren't fixed yet

A score of 75 or more is **Critical**, 50 or more is **High**, 25 or more is **Medium**, and anything below is **Low**.

**Analyst matching:** when a problem is reported, the program suggests the analyst whose skills fit it best, and who isn't too busy.

## Where the data is saved

Everything is saved in plain text files in the `data` folder. The program reads them when it starts and saves after every change, so nothing is lost when you close it.

| File | What's in it |
|------|--------------|
| staff.txt | Admins and managers |
| analysts.txt | Analysts and their skills |
| model-owners.txt | Model owners |
| ai-models.txt | The AI tools |
| threats.txt | The list of things that can go wrong |
| incidents.txt | Problems that happened |
| assessments.txt | Security tests and results |
| trainings.txt | Workshops and practice exercises |
| registrations.txt | Who signed up for which training |

Each line is one record, with the parts separated by `|`. The first line of each file (starting with `#`) shows what each part means.

**If a file has a problem**, the program doesn't crash:
- **Missing file:** it starts without those records.
- **Bad line:** it skips that line and says which file and line.
- **Repeated ID:** it skips the second one.
- **Can't read or save a file:** it shows an error message and keeps your old data safe.

## Where the threat list comes from

The list of threats comes from **OWASP**, a well-known security organization. It includes their **Top 10 risks for AI chatbots (2025)**, like **prompt injection**, which means tricking the AI with clever wording. It also includes a few risks for other kinds of AI from OWASP's Machine Learning Security Top 10.

## The Java ideas used

| Idea | In plain words | Example in this project |
|------|----------------|-------------------------|
| Classes and objects | A class is a blueprint; an object is one thing built from it | `Analyst`, `Incident`, `Workshop` |
| Encapsulation | Data is private and only changed through methods that check it first | You can't set a training's capacity to 0 |
| Constructors | How a new object is created | `FileManager()` uses the `data` folder by default |
| Inheritance | A class gets everything from its parent class | Owners, analysts, managers and admins are all a kind of `Person` |
| Overloading | Same method name, different inputs | `findUser(id)` and `findUser(username)` |
| Overriding | A child class does a method its own way | Each user type has its own `getRole()` |
| Polymorphism | Same question, different answers depending on the object | A chatbot and a fraud model each work out their risk score differently |
| Arrays of objects | A list of objects | All users are stored in one `Person[]` array |

## The files in src/aisecops

| Group | Files |
|-------|-------|
| Starts the program | `Main` |
| People | `Person`, `Admin`, `SecurityManager`, `Analyst`, `ModelOwner` |
| AI tools and threats | `AIAsset`, `LanguageModel` (chatbots), `PredictiveModel` (other AI), `Threat` |
| Problems and tests | `Incident`, `Assessment` |
| Training | `SecurityTraining`, `Workshop`, `TabletopExercise`, `TrainingRegistration` |
| The rules | `SecOpsSystem` |
| Reading and saving files | `FileManager` |
| Menus and typing | `Menu`, `OwnerMenu`, `AnalystMenu`, `ManagerMenu`, `AdminMenu`, `InputHelper` |
| Error messages | `SecOpsException` |

## Notes

- Bowie State University and its buildings (Computer Science Building, Student Center, Thurgood Marshall Library) are real. The people, emails, AI tools and incidents are made up for testing.
- Passwords are saved as plain text to keep the project simple. A real system would protect them.
