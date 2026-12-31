# Repository notes

## Interface choice

The nine AutoLoc repositories extend `JpaRepository<Entity, Long>`:

- `IAgenceRepository`
- `IEmployeRepository`
- `IVehiculeRepository`
- `IEquipementRepository`
- `IClientRepository`
- `IReservationRepository`
- `IContratRepository`
- `IPaiementRepository`
- `IMaintenanceRepository`

## SonarQube

| Anomaly | Correction |
|---|---|
| Unused imports | Removed imports that were not used by the source files |

---

# Atelier 5 — REST API testing with Postman


Swagger UI: `http://localhost:8080/api/swagger-ui.html`

## Swagger UI

![Swagger UI - Véhicules](autoloc-api/docs/screenshots/swagger-ui.png)

## Agence

### Create — `POST /agences` → 201 Created

![POST /agences - 201 Created](autoloc-api/docs/screenshots/agence-post-201.png)

### List — `GET /agences` → 200 OK

![GET /agences - 200 OK](autoloc-api/docs/screenshots/agence-get-all-200.png)

### Read — `GET /agences/2` → 200 OK

![GET /agences/2 - 200 OK](autoloc-api/docs/screenshots/agence-get-by-id-200.png)

### Update — `PUT /agences/3` → 200 OK

![PUT /agences/3 - 200 OK](autoloc-api/docs/screenshots/agence-put-200.png)

### Delete — `DELETE /agences/2` → 204 No Content

![DELETE /agences/2 - 204 No Content](autoloc-api/docs/screenshots/agence-delete-204.png)

### Not found — `GET /agences/9999` → 404 Not Found

![GET /agences/9999 - 404 Not Found](autoloc-api/docs/screenshots/agence-get-404.png)

### Invalid body — `POST /agences` with empty `nom` → 400 Bad Request

![POST /agences without nom - 400 Bad Request](autoloc-api/docs/screenshots/agence-post-400.png)

## Client

### Create — `POST /clients` → 201 Created

![POST /clients - 201 Created](autoloc-api/docs/screenshots/client-post-201.png)

### List — `GET /clients` → 200 OK

![GET /clients - 200 OK](autoloc-api/docs/screenshots/client-get-all-200.png)

### Read — `GET /clients/3` → 200 OK

![GET /clients/3 - 200 OK](autoloc-api/docs/screenshots/client-get-by-id-200.png)

### Update — `PUT /clients/3` → 200 OK

![PUT /clients/3 - 200 OK](autoloc-api/docs/screenshots/client-put-200.png)

### Delete — `DELETE /clients/2` → 204 No Content

![DELETE /clients/2 - 204 No Content](autoloc-api/docs/screenshots/client-delete-204.png)

### Not found — `GET /clients/9999` → 404 Not Found

![GET /clients/9999 - 404 Not Found](autoloc-api/docs/screenshots/client-get-404.png)

### Invalid body — `POST /clients` with empty `email` → 400 Bad Request

![POST /clients without email - 400 Bad Request](autoloc-api/docs/screenshots/client-post-400.png)

## Véhicule

### Create — `POST /vehicules` → 201 Created

![POST /vehicules - 201 Created](autoloc-api/docs/screenshots/vehicule-post-201.png)

### List — `GET /vehicules` → 200 OK

![GET /vehicules - 200 OK](autoloc-api/docs/screenshots/vehicule-get-all-200.png)

### Read — `GET /vehicules/3` → 200 OK

![GET /vehicules/3 - 200 OK](autoloc-api/docs/screenshots/vehicule-get-by-id-200.png)

### Update — `PUT /vehicules/3` → 200 OK

![PUT /vehicules/3 - 200 OK](autoloc-api/docs/screenshots/vehicule-put-200.png)

### Delete — `DELETE /vehicules/3` → 204 No Content

![DELETE /vehicules/3 - 204 No Content](autoloc-api/docs/screenshots/vehicule-delete-204.png)

### Not found — `GET /vehicules/9999` → 404 Not Found

![GET /vehicules/9999 - 404 Not Found](autoloc-api/docs/screenshots/vehicule-get-404.png)

### Invalid body — `POST /vehicules` with negative `tarifJournalier` → 400 Bad Request

![POST /vehicules with negative tarif - 400 Bad Request](autoloc-api/docs/screenshots/vehicule-post-400.png)


---

# Atelier 6 — DTO, Mappers, Validation, Gestion des erreurs

- Tous les endpoints retournent des DTO (`dto/`).
- Les mappers MapStruct (`mapper/`) convertissent entite <-> DTO.
- Validation avec `spring-boot-starter-validation` (`@NotBlank`, `@NotNull`, `@Email`, `@Size`, `@Min`) sur les DTO.
- Gestion centralisee des erreurs : `web/controller/GlobalExceptionHandler.java` (`@RestControllerAdvice`).
  - `MethodArgumentNotValidException` -> 400 avec le detail des champs
  - `ResourceNotFoundException` -> 404
  - `IllegalArgumentException` -> 400
  - Parametre manquant / type invalide / JSON illisible -> 400
  - `DataIntegrityViolationException` -> 409
  - `Exception` -> 500

# Atelier 7 — Affectations, Schedulers, Keywords, JPQL

## Services d'affectation (`/affectations`)

| Methode | Endpoint |
|---|---|
| `affecterReservationAClient(idReservation, nom, prenom)` | `PUT /affectations/reservation-client` |
| `affecterVehiculeAEquipement(idVehicule, idEquipement)` | `PUT /affectations/vehicule-equipement` |
| `affecterMaintenanceAvehicule(description, immatriculation)` | `PUT /affectations/maintenance-vehicule` |
| `affecterContratAReservation(dateSignature, dateDebut, dateFin)` | `POST /affectations/contrat-reservation` |
| `creerReservationEtContratAssocie(requestDTO)` | `POST /affectations/reservation-avec-contrat` |

## Schedulers

- `ContratSchedulerService` : `@Scheduled(cron = "0 0 7 * * *")` — chaque jour a 7h, identifie les contrats a echeance sous 48 heures (JPQL `IContratRepository.findContratsArrivantEcheance`).
- `VehiculeSchedulerService` : `@Scheduled(cron = "0 0 1 * * *")` — chaque jour a 1h, passe les reservations `CONFIRMEE` terminees a `TERMINEE` et remet le vehicule a `DISPONIBLE`.
- Activation : `@EnableScheduling` sur `AutolocApiApplication`.

## Requetes Keywords

| Besoin | Methode repository |
|---|---|
| Contrats d'un client par nom et prenom | `IContratRepository.findByReservationClientNomAndReservationClientPrenom` |
| Reservations d'un client pour un vehicule, date fin entre deux dates, triees desc | `IReservationRepository.findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc` |
| Agences avec un contrat de montant total > montant | `IAgenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan` |

## Requetes JPQL (@Query)

| Besoin | Methode repository |
|---|---|
| Vehicules disponibles (ville, categorie, periode, sans reservation chevauchante) | `IVehiculeRepository.findVehiculesDisponibles` |
| Chiffre d'affaires par agence (`SELECT NEW ChiffreAffairesDTO`) | `IContratRepository.calculerChiffreAffairesParAgence` |
| Contrats a echeance sous N heures | `IContratRepository.findContratsArrivantEcheance` |
| Top 5 clients par nombre de reservations (`SELECT NEW TopClientDTO` + `Pageable`) | `IClientRepository.findTopClientsParReservations` |

## Endpoints des requetes (`/requetes`)

| Endpoint | Description |
|---|---|
| `GET /requetes/keywords/contrats-client?nom=&prenom=` | Keyword 1 |
| `GET /requetes/keywords/reservations-client-vehicule?idClient=&idVehicule=&dateDebut=&dateFin=` | Keyword 2 |
| `GET /requetes/keywords/agences-montant?montant=` | Keyword 3 |
| `GET /requetes/jpql/vehicules-disponibles?ville=&categorie=&dateDebut=&dateFin=` | JPQL 1 |
| `GET /requetes/jpql/chiffre-affaires` | JPQL 2 |
| `GET /requetes/jpql/contrats-echeance?heures=48` | JPQL 3 |
| `GET /requetes/jpql/top5-clients` | JPQL 4 |

# Atelier 8 — Spring AOP

- Activation : `@EnableAspectJAutoProxy` sur `AutolocApiApplication`.
- Aspects dans le package `config` :

| Classe | Advice | Pointcut | Role |
|---|---|---|---|
| `LoggingAspect` | `@Before`, `@After` | `execution(* tn.esprit.autoloc.service.*.*(..))` | Log le nom de la methode et les parametres a l'entree, le nom a la sortie |
| `PerformanceAspect` | `@Around` | `execution(* tn.esprit.autoloc.service.*.*(..))` | Mesure le temps d'execution, log un avertissement si > 1000 ms, retourne le resultat |
| `ExceptionHandlingAspect` | `@AfterThrowing` | `execution(* tn.esprit.autoloc.service.*.*(..))` | Log la methode et l'exception levee |

Les logs utilisent `@Slf4j` (`log.info`, `log.warn`, `log.error`).
