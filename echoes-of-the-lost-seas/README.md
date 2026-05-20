# Echoes of the Lost Seas

**Echoes of the Lost Seas** este un joc 2D platformer realizat în Java, construit pe o arhitectură modulară, cu hărți pe bază de tile-uri, animații pe sprite-uri, sistem de coliziuni, meniuri interactive, inamici, boss fight, audio și salvare locală în SQLite

Jocul îl urmărește pe **Căpitanul Silas Thorne**, un marinar naufragiat în Lost Seas, care trebuie să își recupereze echipajul, să repare nava și să treacă prin insule ostile pentru a ajunge înapoi pe mare.

---

## Cuprins

- [Descriere generală](#descriere-generală)
- [Poveste](#poveste)
- [Gameplay](#gameplay)
- [Controale](#controale)
- [Funcționalități implementate](#funcționalități-implementate)
- [Niveluri](#niveluri)
- [Inamici și boss fight](#inamici-și-boss-fight)
- [Sistem de scor](#sistem-de-scor)
- [Salvare și încărcare progres](#salvare-și-încărcare-progres)
- [Arhitectura proiectului](#arhitectura-proiectului)
- [Design patterns folosite](#design-patterns-folosite)
- [Structura proiectului](#structura-proiectului)
- [Documentație](#documentație)
- [Cerințe](#cerințe)
- [Rulare proiect](#rulare-proiect)
- [Diagrame UML](#diagrame-uml)
- [Autori](#autori)
- [Licență](#licență)
- [Bibliografie / resurse](#bibliografie--resurse)

---

## Descriere generală

Proiectul este un platformer 2D side-scroller în care jucătorul controlează un personaj principal, explorează niveluri tematice, evită capcane, colectează resurse, înfruntă inamici și avansează prin poveste.

Jocul este implementat în Java, folosind:

- `Java AWT` și `Swing` pentru fereastră, canvas și randare;
- `BufferStrategy` pentru desenare fluidă;
- fișiere `.csv` exportate din Tiled pentru hărți și layere;
- sprite sheets și imagini PNG pentru personaje, tile-uri, meniuri și HUD;
- fișiere `.wav` pentru muzică și efecte sonore;
- SQLite pentru salvarea progresului;
- PlantUML pentru documentarea arhitecturii.

Rezoluția ferestrei jocului este de **1280x720**, iar game loop-ul urmărește o rulare apropiată de **60 FPS**.

---

## Poveste

Dincolo de mările cunoscute există un loc unde vânturile se schimbă fără avertisment, furtunile apar din senin, iar curenții par să aibă propria voință. Marinarii îl numesc **Lost Seas**.

Căpitanul **Silas Thorne** pornește în această zonă periculoasă alături de echipajul său, dar nava este distrusă de o furtună violentă. Silas se trezește pe țărmul unei insule necunoscute, înconjurat de resturi ale corabiei. Echipajul este împrăștiat, iar singura șansă de scăpare este să își regăsească oamenii, să adune resurse și să refacă drumul spre mare.

Fiecare nivel reprezintă o insulă diferită din Lost Seas, cu propriul climat, propriile capcane și propriile amenințări.

---

## Gameplay

Jucătorul controlează personajul principal într-un mediu 2D cu platforme. Obiectivul este traversarea fiecărui nivel și atingerea obiectivului final pentru a debloca următoarea etapă a poveștii.

Pe parcurs, jucătorul trebuie să:

- se deplaseze și să sară peste obstacole;
- evite capcane precum spike-uri, gheață periculoasă sau lavă;
- colecteze resurse precum wood și rope;
- înfrunte inamici;
- folosească atacul pentru a elimina inamici sau a distruge obiecte;
- gestioneze timpul rămas pe nivel;
- salveze progresul când este nevoie;
- ajungă la finalul fiecărei insule.

---

## Controale

| Tastă / input | Acțiune |
|---|---|
| `A` sau `←` | Deplasare stânga |
| `D` sau `→` | Deplasare dreapta |
| `W` sau `↑` | Săritură |
| `SPACE` | Atac / slash / interacțiune prin lovire |
| `ESC` | Pauză / revenire din anumite meniuri |
| `ENTER` | Continuare în ecranele de poveste |
| `Mouse` | Navigare în meniuri și apăsare butoane |

---

## Funcționalități implementate

- fereastră de joc fixă, `1280x720`;
- game loop cu update și draw separate;
- randare cu `Canvas` și `BufferStrategy`;
- meniu principal cu butoane interactive;
- meniu de selectare nivel;
- ecrane de poveste între niveluri;
- meniu de opțiuni pentru muzică și sunete;
- meniu de pauză cu resume, replay, save și home;
- ecran de Game Over;
- ecran de Level Complete cu scor și stele;
- 4 niveluri încărcate din fișiere CSV;
- sistem de tile-uri solide, colectabile și periculoase;
- coliziuni cu harta;
- ramp collision pentru zone înclinate;
- cameră care urmărește playerul;
- efect de camera shake;
- player animat cu stări precum idle, run, jump, slash, hurt și die;
- sistem de vieți: 3 vieți pentru nivelurile 1-2 și 5 vieți pentru nivelurile 3-4;
- invulnerabilitate temporară după damage;
- knockback după lovire;
- colectare automată pentru resurse;
- HUD cu timp, vieți, resurse și cheie;
- timer pentru nivelurile 1-3;
- nivelul 4 fără timer, concentrat pe boss fight;
- inamici cu AI de patrulare și atac;
- proiectile pentru anumiți inamici;
- boss final în două faze;
- sistem de salvare și încărcare progres prin SQLite;
- sistem audio pentru muzică de meniu, muzică de nivel și efecte sonore;
- diagrame UML pentru documentarea arhitecturii.

---

## Niveluri

### Level 1 — First Landfall

Prima insulă după naufragiu. Nivelul introduce mecanicile de bază: deplasare, săritură, colectare de resurse și evitarea capcanelor.

Elemente importante:

- wood;
- rope;
- spike-uri;
- flag de final;
- NPC carpenter;
- resurse necesare pentru repararea navei.

### Level 2 — Frostbite Isle

Insulă înghețată, cu obstacole specifice zonei de gheață și inamici mai agresivi.

Elemente importante:

- ice spike;
- ice flag;
- decor de gheață;
- inamici de tip Yeti;
- inamic Frozen Guardian;
- NPC-uri pentru membrii echipajului.

### Level 3 — Ember Forge

Insulă vulcanică, cu lavă și inamici de foc. Pentru a avansa către nivelul 4, jucătorul trebuie să găsească cheia.

Elemente importante:

- lavă;
- fire flag;
- Fire Monster;
- obiecte breakable;
- sistem de cheie;
- 3 urne care trebuie distruse pentru obținerea cheii;
- trecerea către nivelul 4 este blocată dacă cheia nu a fost colectată.

### Level 4 — Ruined Castle

Ultimul nivel al jocului. Are tematică de castel ruinat și introduce confruntarea finală.

Elemente importante:

- spike-uri;
- chest layer;
- zonă de boss fight;
- Spirit Boss;
- boss fight în două faze;
- finalul poveștii după înfrângerea boss-ului.

---

## Inamici și boss fight

Jocul folosește un sistem de inamici creat prin `EnemyFactory`, pe baza enum-ului `EnemyType`.

Tipuri de inamici implementați:

- `FireMonster`;
- `Yeti`;
- `FrozenGuardian`;
- `SpiritBoss`.

### Fire Monster

Apare în nivelul 3 și patrulează zonele vulcanice. Poate provoca damage la contact și folosește animații dedicate.

### Yeti

Apare în nivelul 2 și funcționează ca inamic de patrulare în zona de gheață.

### Frozen Guardian

Apare tot în nivelul 2 și reprezintă un inamic mai periculos, specific zonei înghețate.

### Spirit Boss

Boss-ul final apare în nivelul 4. Lupta este gestionată de `SpiritBossFightController` și are două faze:

1. faza de apariție și atac inițial;
2. faza finală, în arena boss-ului.

În timpul luptei, arena se blochează, boss-ul are bară de viață în HUD, iar jucătorul trebuie să supraviețuiască atacurilor până la finalizarea confruntării.

---

## Sistem de scor

Scorul se calculează în funcție de timpul rămas la finalul nivelului.

| Timp rămas | Bază scor | Stele |
|---|---:|---:|
| sub 30 secunde | 500 puncte | 1 stea |
| între 30 și 59 secunde | 1000 puncte | 2 stele |
| minimum 60 secunde | 2000 puncte | 3 stele |

La scorul de bază se adaugă bonusul:

```text
scor final = scor de bază + timp_rămas * 10
```

Exemplu: dacă jucătorul termină nivelul cu 75 de secunde rămase, primește 2000 puncte de bază + 750 puncte bonus.

---

## Salvare și încărcare progres

Proiectul include salvare locală folosind SQLite.

Clase relevante:

- `DatabaseManager` — inițializează baza de date și conexiunea SQLite;
- `SaveGame` — modelul datelor salvate;
- `SaveGameDAO` — operații de salvare, încărcare și verificare existență save.

Date salvate:

- nivelul curent;
- poziția playerului;
- numărul de vieți;
- cantitatea de wood;
- cantitatea de rope;
- timpul rămas;
- scorul.

Salvarea se face local în fișierul:

```text
game_save.db
```

Fișierul `game_save.db` este generat automat la rularea jocului și nu este păstrat în repository, deoarece reprezintă progres local al utilizatorului.

Butonul **SAVE** din meniul de pauză salvează progresul curent, iar butonul **CONTINUE** din meniul principal încearcă să încarce ultima salvare.

---

## Arhitectura proiectului

Proiectul este separat pe pachete, fiecare având o responsabilitate clară.

```text
src/PaooGame/
├── audio/          # Muzică și efecte sonore
├── camera/         # Camera jocului și urmărirea playerului
├── core/           # Game loop, stări, tranziții și logica centrală
├── database/       # SQLite, salvare și încărcare progres
├── entity/         # Entități, player, NPC-uri și inamici
├── graphics/       # Assets, încărcare imagini și sprite sheet-uri
├── input/          # Tastatură și mouse
├── level/          # Configurații de nivel, spawn-uri și ramp config
├── map/            # Hărți, layere CSV și randare tile-based
├── tile/           # Tile-uri solide, colectabile și damage tiles
├── ui/             # Meniuri, butoane, HUD, Game Over, Level Complete
├── window/         # Fereastra jocului
└── Main.java       # Entry point-ul aplicației
```

Fluxul principal al jocului este controlat de clasa `Game`, care:

- inițializează fereastra;
- încarcă assets;
- pornește muzica;
- gestionează input-ul;
- schimbă stările jocului;
- pornește nivelurile;
- actualizează playerul, inamicii, NPC-urile și camera;
- desenează jocul;
- salvează și încarcă progresul.

---

## Design patterns folosite

### State Pattern

Sistemul de stări este folosit pentru separarea ecranelor și logicii de joc.

Clase relevante:

- `GameState`;
- `State`;
- `AbstractState`;
- `MainMenuState`;
- `LevelSelectState`;
- `StoryState`;
- `PlayingState`;
- `PauseState`;
- `LevelCompleteState`;
- `GameOverState`;
- `OptionsState`.

Acest pattern permite ca fiecare ecran să aibă propria logică de update și draw, fără să aglomereze clasa principală.

### Factory Pattern

`EnemyFactory` creează inamici pe baza valorilor din `EnemyType`.

Avantajul este că logica de creare a inamicilor este centralizată, iar adăugarea unui nou inamic devine mai simplă.

### Flyweight Pattern

Sistemul de tile-uri reutilizează obiecte statice în loc să creeze un obiect nou pentru fiecare poziție din hartă.

Harta păstrează identificatori numerici în matrici `int[][]`, iar randarea folosește acei identificatori pentru a alege tile-ul corect.

### Gestiune centralizată a resurselor

Clasa `Assets` gestionează centralizat imaginile, sprite-urile, tile set-urile și interfața grafică. Astfel, resursele sunt încărcate și refolosite fără duplicări inutile.

---

## Structura proiectului

```text
.
├── src/                         # Cod sursă Java
├── res/                         # Resurse grafice, audio și hărți CSV
├── lib/                         # Biblioteci externe
│   └── sqlite-jdbc-3.53.1.0.jar
├── uml/                         # Diagrame PlantUML și SVG
├── docs/                        # Documentația proiectului
│   └── 1211A_Iventa_Gaina_Ochiana.docx
├── ASSET_CREDITS.md             # Credite și note pentru resurse third-party
├── LICENSE                      # Licența MIT pentru codul sursă
├── .gitignore                   # Fișiere și foldere ignorate de Git
└── README.md                    # Prezentarea proiectului
```

---

## Documentație

Documentația completă a proiectului se află în folderul `docs/`.

Fișier inclus:

```text
docs/
└── 1211A_Iventa_Gaina_Ochiana.docx
```

Documentația conține detalii despre cerințele proiectului, arhitectura aplicației, funcționalitățile implementate, diagramele UML și explicații suplimentare despre modul de realizare al jocului.

---

## Cerințe

Pentru rulare sunt necesare:

- Java JDK 15 sau mai nou;
- IntelliJ IDEA / VS Code / alt IDE Java;
- biblioteca SQLite JDBC inclusă în folderul `lib/`;
- resursele din folderul `res/`, păstrate în aceeași structură.

Proiectul folosește text blocks Java (`""" ... """`), deci o versiune mai veche de Java poate produce erori de compilare.

---

## Rulare proiect

### Varianta recomandată: IntelliJ IDEA

1. Deschide folderul proiectului în IntelliJ IDEA.
2. Verifică dacă SDK-ul proiectului este setat la JDK 15+.
3. Adaugă biblioteca SQLite JDBC la dependencies, dacă IDE-ul nu o detectează automat:

```text
lib/sqlite-jdbc-3.53.1.0.jar
```

4. Rulează clasa:

```text
PaooGame.Main
```

### Rulare din terminal

Din rădăcina proiectului:

```bash
mkdir out
javac -encoding UTF-8 -cp "lib/sqlite-jdbc-3.53.1.0.jar" -d out $(find src -name "*.java")
java -cp "out:lib/sqlite-jdbc-3.53.1.0.jar" PaooGame.Main
```

Pe Windows, separatorul de classpath este `;`, deci comanda de rulare devine:

```bat
java -cp "out;lib\sqlite-jdbc-3.53.1.0.jar" PaooGame.Main
```

---

## Diagrame UML

Folderul `uml/` conține diagrame PlantUML și variante SVG pentru principalele sisteme ale proiectului.

Diagrame incluse:

```text
uml/
├── main_architecture.puml
├── core_state_machine.puml
├── entity_hierarchy.puml
├── player_system.puml
├── enemy_system.puml
├── level_map_tile_system.puml
├── ui_menus.puml
└── services_assets_audio_db_input.puml
```

Pentru vizualizare locală se recomandă:

- Visual Studio Code;
- extensia PlantUML;
- Graphviz instalat în sistem.

Preview în VS Code:

```text
Alt + D
```

sau din Command Palette:

```text
PlantUML: Preview Current Diagram
```

---

## Autori

Proiect realizat de:

- **Ivența Rareș**
- **Găină Oana-Georgiana**
- **Ochiană Parascheva-Sabrina**

Grupa: **1211A**

---

## Licență

Codul sursă și documentația originală ale proiectului sunt distribuite sub licența MIT. Vezi fișierul [`LICENSE`](LICENSE).

Resursele third-party precum imagini, sprite-uri, iconițe, sunete, fonturi și alte asset-uri rămân sub licențele lor originale și nu sunt relicențiate prin acest repository. Vezi [`ASSET_CREDITS.md`](ASSET_CREDITS.md).

Fișierul `game_save.db` este generat local la rulare și nu trebuie urcat în repository.

---

## Bibliografie / resurse

Resurse folosite pentru grafică, sprite-uri, inspirație vizuală și editare:

- Freepik
- Kenney
- Flaticon
- OpenGameArt
- itch.io
- Pinterest
- Photopea
- Universal LPC Spritesheet Character Generator

Pentru detalii despre folosirea resurselor third-party, vezi [`ASSET_CREDITS.md`](ASSET_CREDITS.md).