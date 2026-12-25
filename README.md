# Stutager

Stutager és una aplicació Android per organitzar els treballs i els exàmens dels diferents mòduls. Reunim les activitats en una mateixa interfície, amb informació sobre la data, l’estat, la prioritat i el tipus de tasca.

Desenvolupem el projecte amb Kotlin i layouts XML dins de l’assignatura de Desenvolupament Sostenible d’Aplicacions Mòbils, a DAM2A de l’Institut TIC de Barcelona, durant el curs 2026–2027.

**Equip:** Isha Waheed, Fedor Sokolov i Andrei Azarin Podolchuk.

## Documentació del codi

Dokka genera la referència HTML a partir dels comentaris KDoc del codi Kotlin. Per actualitzar la carpeta `docs/`, executa `./gradlew :app:dokkaGeneratePublicationHtml` (`gradlew.bat :app:dokkaGeneratePublicationHtml` al Windows).

[Obrir la documentació HTML](https://isha789.github.io/Stutager/)

## Estat actual

Hem passat del prototip de pantalles a una aplicació amb navegació, un logo propi, una pantalla inicial animada i llistes personalitzades amb dades de prova.

La versió actual permet crear, editar i eliminar tasques. Les dues llistes comparteixen les dades durant el procés de l’aplicació.

**ACT08.1.** Hem desplegat l’API de tasques a Oracle Cloud i també la podem executar en local. L’aplicació Android encara treballa amb dades locals. Queda pendent connectar-la a l’API amb Retrofit.

| Funcionalitat | Comportament actual |
| --- | --- |
| Pantalla inicial | Mostra el logo Academic Milestone amb una animació d’aparició i escala. |
| Ajuda i benvinguda | Presenten l’app i permeten seguir el recorregut d’entrada. |
| Inici de sessió i registre | Formularis amb validació en temps real mitjançant ViewModels i LiveData. Permeten la navegació, però no autentiquen usuaris ni creen comptes persistents. |
| Menú | Mostra dues seccions principals i un menú amb preferències, ajuda i accés al compte. |
| Llistes | Inicialment, el resum mostra tres tasques de prova i la llista general en mostra set. Cada tasca nova apareix al principi del resum. També apareix a la llista general si compleix els filtres actius. Cada llista actualitza el recompte i mostra un missatge quan queda buida. |
| Detall | Carrega la informació de la tasca seleccionada mitjançant el seu ID. |
| Creació i edició | Comproven que hi hagi un títol i actualitzen la llista en memòria. Un Toast confirma el resultat. |
| Eliminació | Demana confirmació i treu la tasca de les llistes. Les eliminacions de tasques d’exemple es conserven entre processos. |
| Filtres | La cerca i el tipus actualitzen la llista a l’instant. Des de **Filtres** es poden combinar amb mòdul, estat i prioritat. |
| Preferències | Permeten provar les opcions de tema, ordre i visibilitat. Desa mostra un Toast de demostració. |

## Tecnologies

- Kotlin per a la lògica de les pantalles.
- XML per als layouts, textos, colors, temes i recursos gràfics.
- AndroidX, AppCompat i components Material.
- RecyclerView per a les llistes personalitzades.
- SharedPreferences per conservar els identificadors de les tasques d’exemple eliminades.
- Android Studio i Gradle per desenvolupar i compilar.
- Git i GitHub per compartir els canvis de l’equip.
- Docker Compose, Node.js 22 i JSON Server per executar l’API de tasques.
- Oracle Cloud per allotjar el servei i Caddy per gestionar HTTPS i l’autenticació.

## Compilació local

Amb el SDK d’Android 37 i el JDK del projecte configurats, executa `./gradlew assembleDebug` (`gradlew.bat assembleDebug` al Windows).

Si la compilació acaba correctament, l’APK de depuració es genera a `app/build/outputs/apk/debug/app-debug.apk`.

La compilació de l’APK és independent del backend. Per provar l’API per separat, segueix els passos següents.

## API REST i desplegament del backend

### Prova local amb Docker Compose

Amb Docker en execució, connexió a Internet i el port 3001 lliure, executa aquestes ordres a PowerShell des de l’arrel del projecte.

```powershell
docker compose -f backend/compose.yaml up -d
docker compose -f backend/compose.yaml logs --tail 20
```

Quan aparegui `JSON Server started on PORT :3000`, comprova el filtre combinat des del mateix ordinador.

```powershell
curl.exe -i "http://127.0.0.1:3001/tasques?module=DSAM&status=pending"
```

Amb les dades inicials, rebràs `200 OK` i una llista amb una sola tasca, «Review Kotlin». Per aturar el servei i conservar els canvis, executa `docker compose -f backend/compose.yaml down`.

### Servidor compartit

L’URL base és [https://stutager.thewandroid.dev/](https://stutager.thewandroid.dev/). Caddy demana les credencials individuals de l’equip. Tots els comptes comparteixen les mateixes tasques. Utilitza dades de prova i elimina només les tasques que hagis creat.

La [guia del backend](backend/README.md) explica com desplegar el servei, provar el CRUD, restablir les dades locals i gestionar les còpies de seguretat.

## Pantalles i navegació

**Splash → Ajuda inicial → Benvinguda → Accés com a convidat o inici de sessió → Resum d’activitats.**

| Pantalla | Classe principal | Funció |
| --- | --- | --- |
| Inici animat | `SplashActivity` | Mostra el logo i obre l’ajuda inicial. |
| Ajuda | `InitialHelpActivity` | Explica els passos bàsics per utilitzar l’app. |
| Benvinguda | `WelcomeActivity` | Dona accés al login, registre i mode convidat. |
| Login | `LoginActivity` | Presenta el formulari d’entrada i el control de visibilitat de la contrasenya. |
| Registre | `RegisterActivity` | Presenta el formulari per crear un compte. |
| Resum | `SummaryFragment` | Mostra fins a tres tasques, el recompte i l’estat buit. |
| Totes les tasques | `AllTasksFragment` | Mostra la llista general i l’accés als filtres. |
| Detall | `TaskDetailActivity` | Mostra les dades i dona accés a editar o eliminar. |
| Formulari | `TaskEditActivity` | Comparteix els modes de creació i edició. |
| Filtres | `FiltersActivity` | Permet preparar els criteris de filtratge i retornar-los a la llista en prémer Aplica. |
| Preferències | `PreferencesActivity` | Presenta les opcions de configuració. |

Obrim les pantalles secundàries amb Intents explícits. Per consultar o editar una tasca passem el seu ID amb `TaskRepository.EXTRA_TASK_ID`. L’extra `is_edit` diferencia els dos modes del formulari. En consultar el detall o editar una tasca existent, si falta l’ID o la tasca ja no està disponible, la pantalla mostra un avís i torna enrere. Crear una tasca nova no requereix un ID previ.

### Logo i splash

El logo escollit pel grup és **Academic Milestone**, format per tres barres i una marca de verificació.

`SplashActivity` és el launcher del Manifest. Utilitza `activity_splash.xml`, `ic_stutager_logo.xml` i `splash_logo_in.xml`. L’animació combina aparició i escala del logo. Després d’1,8 segons en primer pla obre l’ajuda i es tanca. Si l’Activity es posa en pausa abans del final, es cancel·la el pas a l’ajuda.

### Activity, Fragments i menú

`MainActivity` allotja els dos Fragments. La Toolbar amb el nom Stutager i els botons **Activitats** i **Totes les tasques** es mantenen visibles. El menú de la Toolbar conté **Preferències**, **Ajuda** i **Inicia sessió o registra’t**. Cada opció obre l’Activity corresponent.

El `FragmentContainerView` conté la secció seleccionada. Fem servir `supportFragmentManager` i una transacció amb `replace()` i `commitNow()` per canviar-la. La transacció s’aplica abans d’actualitzar el botó actiu. Si la secció ja està oberta, es conserva el seu Fragment. Quan Android recrea l’Activity, el FragmentManager restaura la secció i l’Activity marca el botó corresponent.

Les seccions principals no s’afegeixen a l’historial de Fragments. Enrere des de la llista general torna al resum. Enrere des del resum torna a la pantalla anterior.

## Organització del projecte

El directori `backend/` conté la configuració de Docker Compose, les quatre tasques inicials a `seed/db.json` i l’script `scripts/backup.sh`. La primera arrencada copia les tasques a `data/db.json` si aquest fitxer encara no existeix. Git exclou les dades actives i les còpies de seguretat.

Les classes Kotlin es troben a `app/src/main/java/cat/ishawaheed/stutager/`.

| Fitxer o carpeta | Responsabilitat |
| --- | --- |
| `MainActivity.kt` | Allotja la Toolbar, els botons principals i el contenidor de Fragments. |
| `SummaryFragment.kt` i `AllTasksFragment.kt` | Gestionen el contingut, la selecció i el RecyclerView de cada secció. |
| Altres Activities | Gestionen el detall, el formulari i la resta de pantalles secundàries. |
| `TaskItem.kt` | Defineix la `data class TaskItem` i l’enumeració `BadgeType`. |
| `TaskRepository.kt` | Comparteix una llista mutable amb les operacions de cerca, alta, edició i eliminació. |
| `TaskAdapter.kt` | Connecta les tasques amb les files del RecyclerView; inclou el ViewHolder. |
| `TaskListViewModel.kt` | Observa les tasques del repositori, aplica els filtres a la llista general i calcula el resum sense filtrar. |
| `TaskFilters.kt` | Defineix els criteris de cerca, mòdul, tipus, estat i prioritat. |
| `TaskFilterContract.kt` | Escriu i llegeix els filtres als Intents que intercanvien la llista i la pantalla de filtres. |
| `TaskEditViewModel.kt` | Inclou l’estat del formulari; consulta, valida, construeix i desa les tasques. |
| `TaskDetailViewModel.kt` | Inclou l’estat del detall; observa la tasca seleccionada i gestiona l’eliminació i el seu resultat. |
| `WindowInsetsSupport.kt` | Agrupa funcions d’ajuda per a insets i adaptació del text i de la distribució. |
| `res/layout/` | Conté els layouts de les pantalles i `item_task.xml`. |
| `res/drawable/` | Conté icones, el logo, fons i insígnies. |
| `res/values/` | Conté textos, arrays, plurals, colors i temes. |
| `res/menu/` | Defineix les opcions del menú. |
| `res/anim/` | Defineix l’animació del splash. |
| `AndroidManifest.xml` | Registra les Activities, els temes i l’entrada de l’app. |
| `AuthValidator.kt` | Engine pur en Kotlin per a la validació de noms, correus i contrasenyes. |
| `LoginViewModel.kt` i `RegisterViewModel.kt` | Gestió d'estat i publicació de LiveData per als formularis d'accés. |
| `LoginUiState.kt` i `RegisterUiState.kt` | Estats immutables de la interfície d'usuari per a Login i Registre. |

## Dades i llistes

### Format de les dades de l’API

`GET /tasques` retorna una llista i `GET /tasques/{id}` retorna una tasca. En crear-la, el servidor genera un `id` de tipus text. Cada tasca inclou `title`, `module`, `date` (any-mes-dia), `status` (`pending`, `in_progress` o `done`), `isExam`, `priorityIndex` (0, 1 o 2), `notes` i `imageUrl`. Si no hi ha imatge, `imageUrl` val `null`.

### Model i repositori

`TaskItem` conté el títol, el mòdul, les dates de presentació, l’estat, el tipus, la prioritat, les notes i l’ID. Aquest identificador permet obrir la tasca correcta encara que canviï de posició.

`TaskRepository` és un `object` amb una sola `MutableList<TaskItem>`. La primera consulta carrega les dades d’exemple. `tasks()` retorna una còpia per mostrar i `find()` busca la tasca pel seu ID. Amb `summary = true` es mostren fins a tres tasques. Primer hi apareixen les més noves i les places lliures s’omplen amb les tasques de `SUMMARY_IDS` que encara existeixen.

El repositori exposa `taskChanges` com a `LiveData<List<TaskItem>>`. Després de la inicialització i de cada alta, edició o eliminació correcta, publica una còpia actualitzada de la llista. `TaskListViewModel` utilitza aquests avisos per actualitzar les llistes, i `TaskDetailViewModel` per mantenir al dia la tasca seleccionada.

Les tasques noves i les edicions duren mentre viu el procés. Girar la pantalla o obrir una altra Activity conserva la llista compartida. Quan el procés es torna a iniciar, es perden les tasques noves i les edicions. SharedPreferences desa els ID de les tasques d’exemple eliminades perquè no es tornin a carregar.

### Adapter i ViewHolder

Cada Fragment indica el seu layout al constructor i configura el RecyclerView vertical i l’Adapter a `onViewCreated()`.

`TaskAdapter` gestiona les files amb quatre mètodes.

- `onCreateViewHolder()` infla `item_task.xml` i crea el Holder.
- `onBindViewHolder()` mostra els textos, la icona de treball o examen i la insígnia d’estat.
- `getItemCount()` retorna el nombre de tasques.
- `updateTasks()` copia la llista rebuda i crida `notifyDataSetChanged()` per actualitzar-la. És una solució senzilla per a les dades de prova.

`TaskViewHolder` guarda les referències als components de cada fila perquè es puguin reutilitzar durant el scroll.

El callback `onItemClick(task)` comunica la selecció al Fragment, que obre el detall amb l’ID. Els dos Fragments comparteixen un `TaskListViewModel` associat a `MainActivity` i observen les llistes amb `viewLifecycleOwner`. Quan reben dades, actualitzen l’Adapter, el recompte i el missatge de llista buida. A `onDestroyView()` desconnecten l’Adapter i alliberen la referència.

## Formularis i accions

### Crear i editar

El formulari comparteix layout entre els dos modes. En editar, busca la tasca per ID i omple els camps amb les seves dades. Manté les notes buides quan la tasca no en té. La data és un camp de text en format `dd/mm/aaaa`.

`TaskEditActivity` llegeix els camps i delega en `TaskEditViewModel` la construcció i el desament del `TaskItem`. El ViewModel comprova que el títol, després de treure els espais dels extrems, no sigui buit. Si ho és, publica l’error i l’Activity el mostra al camp i hi posa el focus.

En crear, el repositori assigna un ID únic durant el procés i afegeix la tasca a l’inici de la llista. En editar, substitueix la tasca identificada pel mateix ID, conservant-ne la posició. El ViewModel publica el resultat i l’Activity mostra el Toast corresponent i tanca el formulari. El resultat es marca com a gestionat amb `onSaveHandled()`.

Les llistes i el detall reben els canvis a través del repositori observable.

### Eliminar

`TaskDetailActivity` utilitza `MaterialAlertDialogBuilder` per mostrar el nom de la tasca i demanar confirmació. Cancel·lar tanca el diàleg sense modificar les dades. Confirmar crida `TaskDetailViewModel.deleteTask()`, que demana l’eliminació al repositori i publica el resultat.

L’Activity observa aquest resultat, tanca el diàleg, mostra el Toast corresponent i tanca el detall. `onDeleteHandled()` marca el resultat com a gestionat. El ViewModel evita interpretar l’avís de la seva pròpia eliminació com un error de tasca no disponible.

Les llistes observen el repositori i deixen de mostrar la tasca eliminada. Quan és una tasca d’exemple, el seu ID queda registrat a SharedPreferences. Si es recrea el detall amb el diàleg obert, es recupera la confirmació.

### Filtres

A **Totes les tasques**, escriu al camp de cerca o tria **Totes**, **Treballs** o **Exàmens**. La llista canvia a cada pulsació. **Totes** desactiva només el criteri de tipus. El recompte mostra **Filtres actius** mentre hi ha algun criteri aplicat.

Per combinar criteris, obre **Filtres**. El formulari recupera la cerca i els selectors actuals. **Aplica** confirma els canvis. **Neteja** buida el formulari i cal prémer **Aplica** per tornar a veure totes les tasques. Si surts enrere, es mantenen els criteris previs.

Amb les dades inicials, triar **Programació** deixa tres tasques. Si també tries **Exàmens**, només queda **Examen Kotlin**. En canviar el mòdul a **DSAM**, la llista mostra un missatge perquè no hi ha cap examen d’aquest mòdul.

1. `AllTasksFragment` actualitza la cerca o el tipus amb `copy()` sobre els `TaskFilters` actuals. La llista i el formulari comparteixen el selector de `task_type_filter.xml`.
2. `TaskFilterContract` transporta els criteris entre la llista i `FiltersActivity`. El formulari retorna `RESULT_OK` quan es prem **Aplica**.
3. `TaskListViewModel` combina els canvis de `taskChanges` i `activeFilters` amb `MediatorLiveData`. Filtra sempre la llista completa i en conserva l’ordre. La cerca ignora majúscules i minúscules i coincideix amb el títol o el mòdul. Cada selector amb un valor diferent de `null` afegeix una condició que també s’ha de complir.
4. El Fragment observa `allTasks`, passa el resultat a `TaskAdapter.updateTasks()` i actualitza el recompte. El resum observa `summaryTasks` i continua mostrant fins a tres tasques sense aplicar els filtres. En tornar a la llista es recuperen els criteris del ViewModel compartit.

### Preferències

Les preferències permeten provar els selectors de tema, ordre i visibilitat de completades. Desa mostra un Toast de demostració i tanca la pantalla. El tema de l’aplicació segueix el mode del sistema.

## Validació i arquitectura d'accés (MVVM i LiveData)

Els formularis d'Inici de sessió i Registre utilitzen l'arquitectura **MVVM (Model-View-ViewModel)** amb **LiveData**, desacoblant completament la interfície d'usuari de la lògica de validació de dades.

### Motor de Validació (`AuthValidator`)

La classe `AuthValidator` actua com el motor de validació pur en Kotlin, sense dependències del framework d'Android:

- **Nom complet:** Obligatori, entre 2 i 80 caràcters després de la normalització `.trim()`.
- **Correu electrònic:** Màxim 254 caràcters, `.trim()` als extrems i verificació de sintaxi estàndard amb l'expressió regular `^[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+$`.
- **Contrasenya:** Entre 8 i 128 caràcters, amb l'obligació de incloure almenys una lletra (`isLetter()`) i almenys un dígit (`isDigit()`). No s'aplica `.trim()` a les contrasenyes per no alterar-ne la longitud real.
- **Confirmació de contrasenya:** Coincidència exacta (sensible a majúscules/minúscules) amb la contrasenya original.
- **Ordre de precedència d'errors:** Avalua les regles en l'ordre estricte definit per l'enum `Error` (`REQUIRED`, `TOO_SHORT`, `TOO_LONG`, `INVALID_EMAIL`, `MISSING_LETTER`, `MISSING_DIGIT`, `MISMATCH`).
- **Resultats agregats:** Retorna objectes `LoginResult` i `RegistrationResult` amb la propietat `isValid`.

### Arquitectura de Pantalles i Observabilitat

- **`LoginViewModel` i `RegisterViewModel`**: Mantenen un `MutableLiveData` privat i exposen un `LiveData` públic immutable (`uiState`). En rebre les dades de la vista, avaluen `AuthValidator` i publiquen el nou estat d'errors o de confirmació.
- **`LoginActivity` i `RegisterActivity`**: Observen `uiState` amb `.observe(this)`, mostren els missatges d'error localitzats a les vistes o els netegen quan es corregeixen. Quan la validació és correcta (`submissionAccepted == true`), realitzen la navegació corresponent.

### Limitació d'Autenticació
La validació d'aquests formularis s'executa localment en temps d'execució als ViewModels. No s'ha implementat un servei d'autenticació real ni persistència de comptes d'usuari a base de dades.

## Usabilitat i accessibilitat

- Estats expressats amb text i color.
- Descripcions d’accions i del tipus de tasca.
- Acció accessible per obrir una tasca i agrupació de les files per al lector de pantalla.
- Icones decoratives excloses de la lectura quan correspon.
- En horitzontal, les llistes reserven espai al costat de les files perquè el botó d’afegir no tapi l’estat de la tasca.
- Diàleg Material amb un títol, el nom de la tasca i accions de cancel·lació i confirmació.
- Selector de tipus amb botons de 48 dp d’alçada mínima i estat seleccionat. El recompte anuncia els canvis amb `accessibilityLiveRegion="polite"`.
- Ajustos de l’amplada de l’etiqueta de prioritat per a text ampliat.
- Tractament d’insets de les barres del sistema i del teclat al formulari i a les pantalles principals.

La implementació d’insets varia entre pantalles. Cal comprovar en un dispositiu les àrees tàctils, les etiquetes, el contrast, el text ampliat i la lectura amb TalkBack; no donem aquestes proves per superades només perquè hi hagi atributs d’accessibilitat.

## Proves automàtiques de la llista

Amb un emulador Android en marxa, executa `./gradlew :app:connectedDebugAndroidTest` (`gradlew.bat :app:connectedDebugAndroidTest` al Windows). L’informe es genera a `app/build/reports/androidTests/connected/debug/index.html`.

Les proves d’Espresso de `TaskFiltersTest` comproven la sincronització del selector, la cerca en tornar del resum i després de recrear l’Activity, la combinació dels cinc criteris i la cancel·lació dels canvis. També creen una tasca, l’editen amb un títol llarg i comproven les dues opcions del diàleg d’eliminació.

## Comprovacions manuals

- Crear una tasca i editar-la sense duplicar-la.
- Impedir el desament amb un títol buit o format només per espais.
- Actualitzar el detall després de desar una edició.
- Confirmar una eliminació i comprovar que desapareix de la llista.
- Cancel·lar l’eliminació sense modificar la tasca.
- Recuperar el diàleg d’eliminació després de girar el dispositiu.
- Aplicar els filtres de cerca, mòdul, tipus, estat i prioritat.
- Combinar mòdul i tipus perquè es compleixin tots dos criteris.
- Netejar els camps i aplicar per recuperar la llista completa.
- Sortir de Filtres sense aplicar i conservar els criteris anteriors.
- Recuperar els filtres aplicats en reobrir la pantalla.
- Conservar els camps pendents del formulari i dels filtres en girar el dispositiu.
- Accedir als botons de Filtres mitjançant desplaçament en horitzontal.

Aquestes comprovacions no substitueixen una revisió específica amb TalkBack, text ampliat i contrast.

### Proves del backend (ACT08.1)

- En local, hem recuperat les quatre tasques inicials i hem comprovat que el filtre `status=pending` en retorna dues.
- Després de recrear el contenidor, hem recuperat una tasca nova pel seu ID. Els fitxers de dades i de plantilla han conservat els seus hashes.
- A Oracle, hem obtingut `401` sense credencials i `200` amb un compte vàlid en consultar les tasques. També hem provat la creació, l’edició parcial i completa i l’eliminació per HTTPS.
- En un entorn Linux temporal, l’script ha rebutjat un JSON invàlid i ha conservat les set còpies més recents d’un total d’onze. Hem comprovat que totes set eren idèntiques a l’original.

## Equip i treball compartit

| Membre | Àrea assignada |
| --- | --- |
| Isha Waheed | Splash, navegació, menú, resum i configuració de les Activities. |
| Fedor Sokolov | Model, repositori, Adapter, ViewHolder i llista general. |
| Andrei Azarin Podolchuk | Formularis, detall, confirmació d’eliminació, filtres i preferències. |



Per a l’ACT08.1, l’Andrei s’encarrega de l’API, el desplegament i la documentació. En Fedor té assignades la integració amb Retrofit i la gestió de l’estat. L’Isha s’encarrega de presentar les dades a les llistes i de carregar les imatges amb Glide.

Coordinem els canvis dels fitxers compartits per evitar conflictes. Les correccions pendents del repositori o de la navegació s’han d’acordar amb el membre responsable.
