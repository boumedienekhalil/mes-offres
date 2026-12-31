# Mes offres

A local job search assistant for Java developers. It collects offers from public job APIs, scores them against a profile, drafts a cover letter and tracks applications. The interface is in French.

![Offer list with scores, and the details of one offer](docs/offers.png)

## What it does

- **Collects offers** from Arbeitnow, Himalayas, Jobicy and Remotive, within the request limits these sites ask for
- **Scores each offer from 0 to 100** on skills, job title, experience, language and whether the job is open to the candidate's country
- **Explains the score**: matching skills, and what to check before applying
- **Removes duplicates** and keeps dismissed offers out of the list
- **Drafts a letter** in French or English that only mentions skills found in both the profile and the offer
- **Tracks applications** from sent to interview

A small Chrome extension fills application forms with the prepared profile, letter and CV. It leaves salary, notice period, experience, visa questions and checkboxes to the user, and **it never submits a form**.

| Cover letter | Application tracking |
| --- | --- |
| ![Draft letter for an offer](docs/letter.png) | ![Application tracking](docs/tracking.png) |

The companies, offers and people in these screenshots are fictional.

## Tech stack

Java 17, Spring Boot 3.4, Spring Data JPA, H2, Angular 21, TypeScript, JUnit 5, AssertJ, Chrome extension (Manifest V3).

## How it works

```
Job APIs  ->  source/      one class per site, all return the same Offre entity
          ->  service/     filtering, duplicates, scoring, letters
          ->  repository/  H2 database on disk
          ->  controller/  REST API on 127.0.0.1
          ->  frontend/    Angular interface
          ->  extension-chrome/  fills the form the user has opened
```

Some choices worth a look:

- `SynchronisationService`: one failing site does not block the others, and each site has its own minimum delay
- `NotationService`: reads requirements line by line to separate required skills from optional ones
- `FiltreLocal`: rejects requests from other web pages, so a site open in the browser cannot read the local data
- `ApplicationTest`: runs the whole flow against fake job sites, without network access

## Run it

You need Java 17 and Maven.

```
mvn package
java -jar target/mes-offres.jar
```

Then open http://127.0.0.1:8099.

To work on the interface, start the server, then:

```
cd frontend
npm install
npm start
```

After `npm run build`, copy `frontend/dist/mes-offres/browser/` to `src/main/resources/static/`.

### Chrome extension

Open `chrome://extensions`, turn on developer mode, choose "Load unpacked" and select `extension-chrome`.

## Use your own profile

Everything personal stays in the `donnees/` folder, which Git ignores:

| File | Purpose |
| --- | --- |
| `profil.json` | Skills and points used for the score (see `src/main/resources/profil.json`) |
| `lettre-fr.txt`, `lettre-en.txt` | Letter templates (see `src/main/resources/`) |
| `cv-fr.pdf`, `cv-en.pdf` | CVs the extension can attach |

Contact details are edited in the "Mon profil" tab.

## Sources

Offers come from [Arbeitnow](https://www.arbeitnow.com), [Himalayas](https://himalayas.app), [Jobicy](https://jobicy.com) and [Remotive](https://remotive.com). Each offer links back to its original page.
