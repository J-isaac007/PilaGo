<p align="center">
  <img src="design/readme/banner.svg" alt="PILAGO-OS v1.0.0 — Team Queupid (CS 2101)" width="100%">
</p>

# 🏹 PilaGo: Barangay Document Ticketing & Queue System

> 🎓 **Batangas State University — The National Engineering University** · College of Informatics and Computing Sciences, Computer Science Department
> 📘 OOP 101: Object-Oriented Programming · CS 2101 · 1st Semester, AY 2026-2027

<p align="center">
  <img alt="Java 25" src="https://img.shields.io/badge/JAVA_25-a8203f?style=flat-square&logo=openjdk&logoColor=white">
  <img alt="Spring Boot 4.1" src="https://img.shields.io/badge/SPRING_BOOT_4.1-ff5c7a?style=flat-square&logo=springboot&logoColor=white">
  <img alt="Thymeleaf" src="https://img.shields.io/badge/THYMELEAF-d93a5a?style=flat-square&logo=thymeleaf&logoColor=white">
  <img alt="htmx" src="https://img.shields.io/badge/HTMX-8a5f34?style=flat-square">
  <img alt="PostgreSQL" src="https://img.shields.io/badge/POSTGRESQL-3b4a8a?style=flat-square&logo=postgresql&logoColor=white">
  <img alt="Docker" src="https://img.shields.io/badge/DOCKER-2f6fa8?style=flat-square&logo=docker&logoColor=white">
</p>

<p align="center"><img src="design/readme/divider.svg" alt="" width="100%"></p>

## 💌 What is PilaGo?

_Pila_ means "line" in Filipino. **PilaGo** keeps the line moving.

Residents get a ticket on their own phone for a **barangay clearance**, **certificate of indigency** or **certificate of residency**. The secretary calls tickets (seniors and PWD first), the captain signs, and a TV board shows who is being served. No more crowding the barangay hall wondering when your turn will come.

Our team name, **Queupid**, is a mash-up of _queue_ and _Cupid_: we are the matchmaker between residents and their documents. 💘

<p align="center">
  <img src="design/logo/pilago-logo-color-512.png" alt="PilaGo logo" height="120">
  &nbsp;&nbsp;&nbsp;
  <img src="design/logo/pilago-mascot-eagle-600.png" alt="PilaGo eagle mascot" height="120">
</p>

- 🌐 **Live:** <https://pilago.onrender.com> (free hosting: the first visit after a quiet spell can take a minute or two)
- 🎨 **Design:** Figma file "PilaGo: UI/UX" (`TtV36VNpX8yrZLU2i6DKIj`)
- 🧱 **Stack:** Java 25, Spring Boot 4.1, Thymeleaf + htmx, Spring Security, Spring Data JPA, H2 (dev) / PostgreSQL (prod)

<p align="center"><img src="design/readme/divider.svg" alt="" width="100%"></p>

## 🎟️ Follow a Ticket

<p align="center">
  <img src="design/readme/journey.svg" alt="Animation: a ticket travels from the resident to the secretary, to the captain, and is released" width="100%">
</p>

Every ticket has a letter that says which line it belongs to. **Seniors and PWD are served before regular tickets**; inside each line it is first come, first served.

| Ticket  | Line    | Served                 |
| :-----: | ------- | ---------------------- |
| `S-004` | Senior  | Priority               |
| `P-005` | PWD     | Priority               |
| `C-007` | Regular | After priority tickets |

A request can only move along the paths the code allows (`RequestStatus.canTransitionTo`), so it can never jump to a wrong state:

| Status               | What it means                                                   |
| -------------------- | --------------------------------------------------------------- |
| ⏳ **Waiting**       | In line, not called yet                                         |
| 🛠️ **Processing**    | The secretary is working on it                                  |
| ✋ **On hold**       | Something needs fixing; the hold reason tells the resident what |
| ✍️ **For signature** | Forwarded to the captain                                        |
| 📦 **Ready**         | Signed and ready for release                                    |
| ✅ **Released**      | Handed over to the resident                                     |
| 🚫 **Skipped**       | The resident did not show up when called                        |

<p align="center"><img src="design/readme/divider.svg" alt="" width="100%"></p>

## ✨ What It Does

| For                  | What you can do                                                                                                                                                                                           |
| -------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 📱 **Residents**     | Request a document in a few steps, get a ticket and QR code on your own phone, watch the status update live, find your ticket again later                                                                 |
| 🗂️ **Secretary**     | Call the next ticket, verify details, record payment (and undo it at the counter if it was a mistake), put a request on hold (with a reason), skip no-shows, forward to the captain, release the document |
| 🖋️ **Captain**       | See everything waiting for a signature, sign one or sign all, or return a request with a note                                                                                                             |
| 📺 **Barangay hall** | A TV board at `/display` shows which ticket is being served                                                                                                                                               |
| 🔐 **Security**      | Staff sign in with a Staff ID, roles decide what each person may do, and a Staff ID locks for 10 minutes after 5 wrong passwords                                                                          |
| 📊 **Reports**       | Download the day's requests as a CSV from the staff page                                                                                                                                                  |

## 📸 Sample Output

| Resident Landing | Request Steps |
| :---: | :---: |
| <img src="design/readme/screens/resident-landing.png" width="100%" alt="Resident landing page"> | <img src="design/readme/screens/request-steps.png" width="100%" alt="Request step 1: choose a document and purpose"> |

| Ticket | TV Board |
| :---: | :---: |
| <img src="design/readme/screens/resident-ticket.png" width="100%" alt="Resident ticket C-009, waiting in line"> | <img src="design/readme/screens/tv-board.png" width="100%" alt="TV board showing the ticket being served"> |

| Secretary Desk | Captain's Signing List |
| :---: | :---: |
| <img src="design/readme/screens/staff-desk.png" width="100%" alt="Secretary desk"> | <img src="design/readme/screens/captain-list.png" width="100%" alt="Captain's signing list"> |

### 📺 On the Barangay TV

<p align="center">
  <img src="design/readme/board.svg" alt="Animation: the TV board cycles through the tickets being served" width="520">
</p>

<p align="center"><img src="design/readme/divider.svg" alt="" width="100%"></p>

## 🧬 OOP, Where You Can Actually See It

| Pillar            | Where you can see it                                                                                                                                                                                                                                                                            |
| ----------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Abstraction**   | `Document`, `Person` and `StaffMember` are abstract. The pages only talk to the `RequestQueue` interface and never see how the queue works inside. `RequestStorage` and `Payable` are interfaces too.                                                                                           |
| **Inheritance**   | `Resident` and `StaffMember` extend `Person`. `BarangaySecretary` and `BarangayCaptain` extend `StaffMember`. `BarangayClearance`, `CertificateOfIndigency` and `CertificateOfResidency` extend `Document`.                                                                                     |
| **Polymorphism**  | Each document overrides `getFee(Purpose)` and its requirements, and each staff subclass decides which `StaffAction`s it may do, so the rest of the code never asks "which kind is it?". `RequestStorage` is saved by `JpaRequestStorage` (H2 / PostgreSQL) or `InMemoryRequestStorage` (tests). |
| **Encapsulation** | The queue state stays inside `RequestQueueService`. Status changes go through `RequestStatus.canTransitionTo`, so a request can never reach an invalid state.                                                                                                                                   |

<p align="center"><img src="design/readme/divider.svg" alt="" width="100%"></p>

## 💘 Meet the Matchmakers

<p align="center"><i>Three people, one queue. Each ticket below is a member of Team Queupid.</i></p>

<!--
  🎮 PIXEL CHARACTER WINDOWS
  Each ticket has an arched window that says "PIXEL HERO COMING SOON".
  To put a character in it, open a terminal in design/readme/team/ and run:

      python embed-character.py isaac    path/to/isaac-sprite.png
      python embed-character.py carryl   path/to/carryl-sprite.png
      python embed-character.py precious path/to/precious-sprite.gif

  PNG, GIF (animated is fine) and JPG work. Nothing else in this README needs to change.
  Names, roles and the four lines on each ticket are plain text inside design/readme/team/<name>.svg,
  so you can edit them there (for example to add full names).
-->

<p align="center">
  <img src="design/readme/team/isaac.svg" width="32%" alt="Isaac: Core, Queue and Storage">
  <img src="design/readme/team/carryl.svg" width="32%" alt="Carryl: Resident Pages and TV Board">
  <img src="design/readme/team/precious.svg" width="32%" alt="Precious: Staff, Captain and Security">
</p>

<p align="center"><img src="design/readme/divider.svg" alt="" width="100%"></p>

## 🏃 Try It on Your Laptop

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Open <http://localhost:8080>.

| Page           | Address    |
| -------------- | ---------- |
| Resident home  | `/`        |
| TV board       | `/display` |
| Staff login    | `/login`   |
| Secretary desk | `/staff`   |
| Captain's list | `/captain` |

Dev staff logins (development only): `SEC-001` / `secretary123`, `CAP-001` / `captain123`. The H2 console is at `/h2-console` (JDBC URL `jdbc:h2:file:./data/pilago`).

Tickets are saved in `./data/` (git-ignored), so they survive a restart. On a new day the dev profile fills the empty queue with the Figma sample day. To start over, stop the app and delete the `data/` folder.

Run the tests:

```bash
./mvnw verify
```

## 🗺️ Where Things Live

```text
src/main/java/com/queupid/pilago/
├── model/       person · document · request     ← the OOP core
├── service/     RequestQueue + RequestQueueService (the queue engine)
├── storage/     RequestStorage → JPA (H2 / PostgreSQL) or in memory
├── web/         resident · staff · captain · display · qr
├── security/    login lockout
├── config/      security, seeding, time
└── exception/   one class for each thing that can go wrong
```

<p align="center"><img src="design/readme/divider.svg" alt="" width="100%"></p>

## 📚 For Teammates

<details>
<summary><b>Who owns what</b></summary>

<br>

| Part                            | Owner    | Folders                                                                                                                                                                                                                                |
| ------------------------------- | -------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1 · Core and queue engine       | Isaac    | `model/`, `exception/`, `service/`, `storage/`, `config/` (not `SecurityConfig`), `messages.properties`, `pom.xml`, `.github/`                                                                                                         |
| 2 · Resident pages and TV board | Carryl   | `web/resident/`, `web/display/`, `templates/resident/`, `templates/display/`, `templates/fragments/`, `templates/layout.html`, `static/`, `messages_resident.properties`                                                               |
| 3 · Staff, captain and security | Precious | `web/staff/`, `web/captain/`, `config/SecurityConfig.java`, `exception/GlobalExceptionHandler.java`, `templates/staff/`, `templates/captain/`, `templates/auth/`, `templates/error/`, `messages_staff.properties`, `src/test/.../web/` |

All packages live under `src/main/java/com/queupid/pilago/`.

</details>

<details>
<summary><b>The queue contract</b></summary>

<br>

Pages talk to the queue only through [`RequestQueue`](src/main/java/com/queupid/pilago/service/RequestQueue.java). Inject the interface:

```java
@Controller
class ResidentPage {
    private final RequestQueue queue;
    ResidentPage(RequestQueue queue) { this.queue = queue; }
}
```

Spring injects [`RequestQueueService`](src/main/java/com/queupid/pilago/service/RequestQueueService.java):

- **In memory:** today's tickets are kept in `ArrayList`s, with seniors and PWD ahead of regular tickets.
- **Saved right away:** every change is written through the [`RequestStorage`](src/main/java/com/queupid/pilago/storage/RequestStorage.java) interface.
  - `JpaRequestStorage` saves to H2 on a laptop and to PostgreSQL on Render.
  - The unit tests use `InMemoryRequestStorage` instead, so they need no database.
- **After a restart:** the first call of the day reloads today from storage, and the ticket numbers continue from the last one.
- **At midnight:** the queue starts empty and the numbers go back to 1.

`SampleDay` fills an empty day with the same tickets as the Figma screens: C-003 now serving, P-005 next, S-004 waiting for signature, S-002 ready, C-007 on hold. It runs when `pilago.sample-data=true`, which is on in dev and off on Render.

Useful model methods for templates:

- `request.ticketNumber`, `request.status.messageKey`, `request.status.cssModifier` (for `pg-badge--…`)
- `request.priorityGroup.messageKey`, `request.priorityGroup.cssModifier` (for `pg-tag--…`)
- `request.documentType.messageKey`, `request.purpose.messageKey`, `request.fee`, `request.free`
- `request.holdReason.messageKey`, `request.holdNote`
- `request.document.requirements` (message keys)

</details>

<details>
<summary><b>Page text</b></summary>

<br>

The app is English-only and matches the Figma (it was English and Filipino side by side until 2026-11-23). Every label lives in a messages file, for example `status.waiting=Waiting`, and templates print it with `${@bi.t('status.waiting')}`.

- Put your words in your own file (`messages_resident.properties` or `messages_staff.properties`).
- Shared words are in `messages.properties`.
- A test fails if a text is empty or a Filipino `.fil` key comes back.

</details>

<details>
<summary><b>Deploy (Render + Neon)</b></summary>

<br>

The app runs on [Render](https://render.com)'s free plan from the `Dockerfile`, with a free [Neon](https://neon.tech) PostgreSQL database. Both need an account, which the team lead creates. Secrets are typed into Render and never committed.

1. **Neon:** create a project in the Singapore region. Neon shows a connection string like:

   ```
   postgresql://USER:PASSWORD@ep-xxxx.ap-southeast-1.aws.neon.tech/neondb?sslmode=require
   ```

   Split it into three values for Render:
   - `DATABASE_URL` = `jdbc:postgresql://ep-xxxx.ap-southeast-1.aws.neon.tech/neondb?sslmode=require`
   - `DATABASE_USERNAME` = `USER`
   - `DATABASE_PASSWORD` = `PASSWORD`

2. **Render:** choose New → Blueprint, pick this repository, and Render reads `render.yaml`. Fill in:
   - the three database values
   - `SECRETARY_PASSWORD` and `CAPTAIN_PASSWORD`: the first staff passwords, choose strong ones
   - `PILAGO_PUBLIC_URL`: the Render address, shown on the TV board
3. **Wait for the first build** (about 5–10 minutes). The tables are created on first start, and so are the staff accounts `SEC-001` and `CAP-001`.
4. **Check it:** open the Render link on a phone and run the full flow: get a ticket → secretary calls, takes payment and forwards → captain signs → secretary releases.

Every merge to `main` deploys again. The free plan sleeps after 15 minutes without visits, so the first visit after a while takes about a minute. The TV board's refresh keeps it awake during office hours.

</details>

<details>
<summary><b>How we work</b></summary>

<br>

1. Branch from `main`: `feature/<part>-<thing>`, for example `feature/resident-wizard`.
2. Open small PRs, at least two a week. Name the Figma screen (for example "R2 · Step 1") and attach a phone and a desktop screenshot.
3. Isaac reviews and merges. CI (`./mvnw verify`) must pass.
4. Need something from the queue that isn't in the contract? Ask Isaac; don't work around it.

</details>

<p align="center"><img src="design/readme/divider.svg" alt="" width="100%"></p>

<p align="center">
  <sub>Take a number. Find your match. 💘 &nbsp;·&nbsp; <b>Team Queupid</b></sub>
</p>
