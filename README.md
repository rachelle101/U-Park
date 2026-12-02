# U PARK – Campus Parking Guidance System

**Main language: Java.** The parking rules, the login, the reports and the saving of data are all written in Java.
**HTML, CSS and JavaScript** are only used for the screen the user sees (the `web` folder).
Parking at U Park is **completely free**: there are no fees, rates or payments.

## What you need
- **JDK 17 or newer** (check with `javac -version` in a terminal).
- VS Code with the **Extension Pack for Java** (or just a terminal). No Maven, no Spring, no database, no other libraries.

## How to run

**Option A – VS Code (easiest)**
1. Unzip the file, then **File → Open Folder…** and choose the `upark` folder.
2. Open `src/upark/Main.java` and click **Run** (above `public static void main`).
3. Open **http://localhost:8080** in your browser.

**Option B – double-click** `run.bat` (Windows) or run `sh run.sh` (Mac/Linux). It compiles everything and starts the program.

**Option C – terminal** (inside the `upark` folder)
```
javac -d out src/upark/Main.java src/upark/model/*.java src/upark/service/*.java src/upark/storage/*.java src/upark/server/*.java
java -cp out upark.Main
```
Another port? `java -cp out upark.Main 9000`. Stop the program with **Ctrl + C**.

> Run it from the `upark` folder (the one that contains `src` and `web`), or the program cannot find the website files.

**Admin login:** `admin@upark.com` / `upark123` (written in `AuthService.java`).

## How it works
```
Browser (web/)  ── fetch("/api/...") ──►  ApiHandler.java  ──►  ParkingLot / Report / AuthService  ──►  data/upark-data.json
 HTML + CSS + JS  ◄──────── JSON ───────                        (all the rules, in Java)
```
- Visitors see the live map of each area (gray = available, red = occupied). **Java hides the plate numbers** from visitors.
- The admin logs in, parks and checks out vehicles, edits history records and reads the reports. Every change is checked by Java first, then saved.
- History records can never be deleted, so the record stays reliable.
- All data is saved in `data/upark-data.json` (created automatically). Delete that file to start again with every area empty.

## Folder structure
```
upark/
├── src/upark/                      ← JAVA (the main part)
│   ├── Main.java                   starts everything
│   ├── model/                      the OOP classes
│   │   ├── Vehicle.java            abstract class
│   │   ├── Car.java, Motorcycle.java, Van.java   extend Vehicle
│   │   ├── VehicleFactory.java     makes the right vehicle + plate rule
│   │   ├── ParkingSpot.java        one slot (holds at most one vehicle)
│   │   ├── ParkingArea.java        a group of spots (Area 1, 2, 3)
│   │   ├── ParkingLot.java         3 areas + history; check in, check out, edit record
│   │   ├── HistoryRecord.java      one row of the parking history
│   │   └── Report.java             a visitor's incident / complaint report
│   ├── service/
│   │   ├── AuthService.java        admin login and logout
│   │   └── ReportService.java      add, list, resolve, delete reports
│   ├── storage/
│   │   ├── DataStore.java          loads / saves everything in one JSON file
│   │   └── Json.java               small JSON reader/writer (no library needed)
│   └── server/
│       ├── WebServer.java          starts Java's built-in web server
│       ├── ApiHandler.java         the /api/... requests from the website
│       └── StaticFileHandler.java  sends the website files
├── web/                            ← THE SCREEN (HTML, CSS, JavaScript)
│   ├── index.html, about.html, login.html, dashboard.html
│   ├── css/    base, map, landing, about, login, dashboard, theme
│   ├── js/     core (Api, Toast, ...), models (copies of Java's data), components, pages
│   └── assets/images/
├── data/                           upark-data.json is created here
├── run.bat, run.sh                 compile and start
└── README.md
```

## The API (what the website asks Java)
| Request | Who | What it does |
|---|---|---|
| `GET /api/meta` | everyone | vehicle types, plate rule, report types |
| `GET /api/lot` | everyone | the areas and spots (plates hidden). With admin login: plates + history |
| `POST /api/reports` | everyone | send a report |
| `POST /api/login`, `POST /api/logout`, `GET /api/session` | admin | login, logout, check the login |
| `POST /api/checkin`, `POST /api/checkout` | admin | park / check out a vehicle |
| `PUT /api/history/{id}` | admin | fix the plate or type of a record |
| `GET /api/reports`, `POST /api/reports/{id}/resolve`, `DELETE /api/reports/{id}` | admin | read, resolve, delete reports |

## Where the OOP is used (Java)
- **Encapsulation**: private fields everywhere. `ParkingSpot` can only change its vehicle through `park()` and `release()`, which block double parking.
- **Inheritance**: `Car`, `Motorcycle` and `Van` extend `Vehicle`.
- **Polymorphism**: every vehicle class answers `getType()` in its own way.
- **Abstraction**: `Vehicle` is abstract, so you can only create a Car, Motorcycle or Van.
- **Composition**: `ParkingLot` has `ParkingArea`s, which have `ParkingSpot`s, which hold a `Vehicle`.

## The website (web folder)
- Home page: live stats, three Area tabs (click one to open that area's live map), Submit Report button with a pop-up form.
- About page: Who We Are, Mission and Vision, Problem & Solution, How it works, Meet the Team.
- Dashboard: area cards (click one to jump to its map), Add Vehicle, parking history (search, filter, edit, check out), reports.
- Light / dark mode on every page, one type scale (`--fs-*` in `css/base.css`), notifications at the bottom center.
- The JavaScript only draws the screen and calls the API. The rules (plate format, double parking, report checks) are in Java; the browser also checks the form first only to give faster messages.

### Team photos (About page)
Put the four photos in `web/assets/images/team/` named `guinhawa.jpg`, `hernandez.jpg`, `juliano.jpg`, `medina.jpg` (`.png` / `.webp` also work), then refresh the page. See `README.txt` in that folder.

## Ideas for later
- Use MySQL + JDBC instead of the JSON file (only `DataStore.java` needs to change).
- Hash the admin password and add more admin accounts.
- Connect the gate screen: it only needs to open the home page and show the live map.
