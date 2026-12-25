# Stutager · API de tasques

DSAM · ACT08.1 · Isha Waheed, Fedor Sokolov i Andrei Azarin

Per provar el CRUD sense modificar les tasques de l’equip, inicia l’API local. Per connectar l’aplicació Android al servidor compartit, consulta [Accés a Oracle](#accés-a-oracle).

| Entorn | URL base | Accés |
|---|---|---|
| Ordinador local | `http://127.0.0.1:3001/` | Sense credencials, des del mateix ordinador |
| Oracle Cloud | `https://stutager.thewandroid.dev/` | Compte individual de l’equip |

## Desplegament local

Calen Git, Docker amb Compose v2, connexió a Internet per descarregar la imatge i els paquets, i el port local 3001 lliure. A Windows, inicia Docker Desktop amb contenidors Linux. Les ordres de prova utilitzen PowerShell.

Si encara no tens el projecte, clona el repositori i accedeix al
directori principal.

```powershell
git clone https://github.com/isha789/Stutager.git
Set-Location Stutager
```

Des de l’arrel del projecte, executa aquest bloc. Si ja ets a `backend/`, omet la primera línia.

```powershell
Set-Location backend
docker compose config
docker compose up -d
docker compose ps
docker compose logs --tail 30
```


Espera fins que aparegui `JSON Server started on PORT :3000`. Docker publica aquest port al 3001 de l’ordinador. En la primera arrencada també apareix `Initializing database from seed...`.

| Fitxer | Funció |
|---|---|
| `compose.yaml` | Executa JSON Server 1.0.0-beta.3 amb Node 22. |
| `seed/db.json` | Conté quatre tasques de prova. El contenidor hi té accés de només lectura. |
| `data/db.json` | Desa els canvis locals. Es crea a partir de la plantilla només si falta el fitxer. |
| `scripts/backup.sh` | Valida el JSON i conserva fins a set còpies a `backups/`. |

Git exclou `data/` i `backups/`. Si la base de dades existeix però és buida o invàlida, l’arrencada no la substitueix. Consulta els registres abans de restablir-la.

## Prova local des de PowerShell

Mantén oberta la mateixa sessió per conservar les variables. Amb les dades inicials, les tres consultes retornen quatre tasques, dues de pendents i una de pendent de DSAM, respectivament.

```powershell
$url = 'http://127.0.0.1:3001/tasques'
Invoke-RestMethod $url | ConvertTo-Json
Invoke-RestMethod "${url}?status=pending" | ConvertTo-Json
Invoke-RestMethod "${url}?status=pending&module=DSAM" | ConvertTo-Json
```

### Crear una tasca i comprovar la persistència

```powershell
$seedHash = (Get-FileHash ./seed/db.json).Hash
$body = @{
    title = "Prova local $([guid]::NewGuid())"
    module = 'DSAM'
    date = '2027-02-15'
    status = 'pending'
    isExam = $false
    priorityIndex = 2
    notes = ''
    imageUrl = $null
}
$nova = Invoke-RestMethod -Uri $url -Method Post -ContentType 'application/json' -Body ($body | ConvertTo-Json)
if (-not $nova.id) { throw 'Falta un identificador de tasca' }
$uri = "$url/$($nova.id)"
$nova
docker compose up -d --force-recreate
docker compose logs --tail 20
```

Quan JSON Server torni a estar disponible, comprova que la tasca conserva el títol i que la plantilla segueix intacta. Les dues comparacions han de retornar `True`.

```powershell
(Invoke-RestMethod $uri).title -eq $nova.title
(Get-FileHash ./seed/db.json).Hash -eq $seedHash
```

### Modificar i eliminar només la tasca de prova

```powershell
if ((Invoke-RestMethod $uri).title -ne $nova.title) { throw 'Revisa la tasca seleccionada' }
Invoke-RestMethod -Uri $uri -Method Patch -ContentType 'application/json' -Body '{"status":"in_progress"}'
$body.status = 'done'
$body.notes = 'Prova de PUT'
Invoke-RestMethod -Uri $uri -Method Put -ContentType 'application/json' -Body ($body | ConvertTo-Json)
Invoke-RestMethod -Uri $uri -Method Delete
curl.exe -i $uri
```

L’última consulta ha de retornar `404 Not Found`. La resposta del DELETE pot incloure la tasca que s’acaba d’eliminar.

## Aturada i restabliment local

Per aturar el servei, executa `docker compose down`. Per tornar a iniciar-lo amb les mateixes dades, executa `docker compose up -d`.

**Només per tornar a les quatre tasques inicials en local**, atura el servei i mou el fitxer actiu a un nom únic dins del directori ignorat. En iniciar el servei, Compose executarà de nou la inicialització.

```powershell
docker compose down
if ($LASTEXITCODE -ne 0) { throw 'Error en aturar el servei' }
Move-Item ./data/db.json "./data/db-abans-$([guid]::NewGuid()).json" -ErrorAction Stop
docker compose up -d
```

## Còpies locals en Linux

Des de `backend/`, amb Bash, Python 3 i les utilitats habituals de GNU/Linux, executa les ordres següents després de la primera arrencada.

```bash
bash scripts/backup.sh
ls -lt backups/
```

El directori es crea automàticament. Si la base de dades falta, és buida o conté JSON invàlid, l’script acaba amb error. Els noms tenen precisió de segons. Deixa almenys un segon entre execucions. En un contenidor Linux temporal, de les onze còpies generades se’n van conservar les set més recents, totes idèntiques a l’original. La programació diària d’Oracle és independent de Compose.

## Accés a Oracle

Utilitza **https://stutager.thewandroid.dev/** com a URL base de Retrofit. Conserva la barra final. Per accedir a l’API, utilitza l’autenticació bàsica HTTP sobre HTTPS amb el teu compte individual. Tots els comptes comparteixen les mateixes tasques. Utilitza només dades de prova.

A PowerShell, substitueix `USERNAME` pel nom d’usuari que tens assignat. Introdueix la contrasenya quan te la demani.

```powershell
curl.exe -i -u USERNAME https://stutager.thewandroid.dev/tasques
```

Si les credencials són correctes, rebràs `200 OK` i una llista de tasques en format JSON. Sense credencials, rebràs `401 Unauthorized`. Evita que les contrasenyes i les capçaleres `Authorization` apareguin al repositori Git, als fitxers APK, a les captures de pantalla o als registres. Els membres de l’equip només necessiten les credencials de l’API.

## Gestió d'imatges

Les tasques poden incloure una imatge mitjançant el camp `imageUrl`.
Per evitar la dependència de serveis externs, allotgem les imatges
de prova a la nostra infraestructura.

### Entorn local

Les imatges es troben al directori `backend/images/`.
Docker Compose munta aquest directori en mode de només lectura
a `/app/public/images`, des d'on JSON Server serveix els fitxers
estàtics.

```text
http://localhost:3001/images/prototype.png
```

### Entorn remot

Al servidor d'Oracle Cloud, Caddy serveix directament la imatge
des del directori `/srv/stutager/images/`.

```text
https://stutager.thewandroid.dev/images/prototype.png
```

La imatge és accessible públicament mitjançant HTTPS per facilitar
la càrrega amb Glide. Les operacions de l'API continuen protegides
mitjançant autenticació.

Les dades inicials utilitzen la URL HTTPS del servidor remot.
La càrrega de la imatge requereix connexió a Internet, fins i tot
quan s'utilitza l'API local amb aquestes dades inicials.

### Comprovacions

| Recurs | Autenticació | Resultat |
|---|---|---|
| `/images/prototype.png` | No | 200 OK |
| `/tasques` | No | 401 Unauthorized |
| `/tasques/prototip` | Sí | 200 OK |

Les comprovacions anteriors corresponen al servidor remot.

Quan una tasca no té cap imatge associada, el camp `imageUrl`
conté el valor `null`. L'aplicació Android ha de gestionar aquest
cas i els possibles errors de càrrega.

## Format de les tasques

La petició `GET /tasques/examen` retorna un sol objecte. Les consultes a la col·lecció retornen una llista, fins i tot quan només una tasca compleix els criteris del filtre.

```json
{
  "id": "examen",
  "title": "Review Kotlin",
  "module": "DSAM",
  "date": "2027-01-16",
  "status": "pending",
  "isExam": true,
  "priorityIndex": 1,
  "notes": "",
  "imageUrl": null
}
```

- A Kotlin, tracta els identificadors com a cadenes de text (`String`), fins i tot quan només continguin xifres. Quan creïs una tasca, omet el camp `id` i utilitza l’identificador que et retorni el servidor.
- Utilitza el format `YYYY-MM-DD` per a les dates. Els valors previstos per a `status` són `pending`, `in_progress` i `done`.
- A Kotlin, declara `isExam` com a `Boolean`, `priorityIndex` com a `Int` i `imageUrl` com a `String?`. El camp `notes` pot quedar buit. Els índexs de prioritat de les dades de prova són `0`, `1` i `2`.
- Aquestes convencions són un acord de l’equip. El servidor de proves pot acceptar dades que no les compleixin.

## Proves mitjançant HTTPS

Quan enviïs dades en format JSON, inclou la capçalera `Content-Type: application/json`. Substitueix `{id}` per l’identificador que hagis rebut en la resposta a la teva petició `POST`.

| Mètode | Ruta | Resultat verificat |
|---|---|---|
| GET | `/tasques` | Codi 200 i llista de tasques compartida |
| POST | `/tasques` | Codi 201 i tasca nova amb l’identificador generat pel servidor |
| GET | `/tasques/{id}` | Codi 200 i una sola tasca |
| PATCH | `/tasques/{id}` | S’han modificat l’estat i les notes. La resta de camps han quedat intactes. |
| PUT | `/tasques/{id}` | Codi 200. Una consulta GET posterior ha confirmat la substitució completa. |
| DELETE | `/tasques/{id}` | Codi 200. Una consulta GET posterior ha retornat el codi 404. |

A la prova remota vam utilitzar la tasca amb l’identificador `670c` i la vam eliminar en acabar. Per repetir la prova, crea una tasca amb un títol únic. Abans d’eliminar-la, comprova’n l’identificador i el títol per evitar modificar les tasques dels companys.

Exemple del cos d’una petició `PATCH`:

```json
{"status":"in_progress","notes":"Testing remote PATCH"}
```

Amb `PUT`, envia tots els camps editables. Si només vols modificar alguns camps, utilitza `PATCH`.

### Filtres provats en local

```text
/tasques?status=pending
/tasques?module=DSAM&status=pending
```

A Retrofit, utilitza `@GET("tasques")` amb els paràmetres opcionals `@Query("module")` i `@Query("status")`. Amb les dades inicials, la consulta que combina els dos filtres retorna la tasca «Review Kotlin». Els resultats poden variar a mesura que l’equip modifica les tasques.

## Manteniment del servidor Oracle existent

Caddy gestiona les connexions HTTPS i l’autenticació a la màquina virtual d’Oracle Cloud amb Ubuntu ARM64. Reenvia les peticions de l’API a `127.0.0.1:3001`. Docker connecta aquesta adreça amb el port `3000` del contenidor `stutager-api`. Mantén el port `3001` accessible només en local. Els ports TCP públics `80` i `443` permeten redirigir les peticions HTTP, validar els certificats i servir les peticions HTTPS.

Docker Compose executa `json-server@1.0.0-beta.3` amb Node 22. El directori `data/` de la màquina virtual està muntat a `/app/data` dins del contenidor. A l’arrel del fitxer `data/db.json` hi ha una llista anomenada `tasques`. Durant les proves vam comprovar que les dades es conservaven després de recrear el contenidor.

Connecta’t per SSH amb l’usuari `ubuntu` i executa les ordres següents. La petició local accedeix directament a JSON Server sense passar per l’autenticació de Caddy.

```bash
cd ~/Documents/stutager-backend
sudo docker compose ps
sudo docker compose logs --tail 20 stutager-api
curl -i http://127.0.0.1:3001/tasques
systemctl is-active caddy
```

Si falla la connexió HTTPS, consulta els registres de Caddy amb `sudo journalctl -u caddy -n 30 --no-pager`. Si Caddy retorna el codi `502`, comprova primer l’estat del contenidor i la resposta a la petició local.

## Còpies de seguretat a Oracle

El servei `cron` executa `scripts/backup.sh` cada dia a les 03:00 UTC segons la programació de l’usuari `ubuntu`. L’script valida la sintaxi del JSON abans de desar la còpia a `backups/` amb la data i l’hora al nom del fitxer. Conserva les set còpies més recents, incloses les manuals.

Les execucions programades deixen constància del resultat a `backups/backup.log`. Si fas moltes còpies manuals, les més antigues s’eliminaran abans i podràs recuperar menys dies d’historial.

```bash
cd ~/Documents/stutager-backend
crontab -l
tail -n 5 backups/backup.log
ls -lt backups/
```

La primera còpia manual era idèntica a l’original, byte per byte. Durant la prova de l’automatització, es van completar tres execucions programades abans de restablir la freqüència diària. Les còpies comparteixen disc amb les dades originals. Si es perd el disc de la màquina virtual, també es poden perdre les còpies.

Abans de restaurar les dades, acorda amb l’equip una pausa en les modificacions. Conserva el fitxer actual i comprova que la còpia seleccionada contingui les tasques esperades. Prova la restauració en un entorn separat abans de substituir les dades compartides.

## Comprovacions pendents a Oracle i Android

- Verificar la primera execució nocturna i comprovar que, després de generar la vuitena còpia, només es conservin les set més recents.
- Provar la restauració i preparar una còpia independent fora del servidor.
- Comprovar que les regles del tallafoc es mantenen després d’un reinici planificat de la màquina virtual. Les regles IPv4 desades ja han superat la validació de sintaxi.
- Repetir les operacions des de l’aplicació Android i verificar les consultes amb filtres mitjançant HTTPS.
