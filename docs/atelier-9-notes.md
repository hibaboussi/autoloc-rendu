# Atelier 9 — Requêtes Spring Data et JPQL

## Requêtes dérivées (keyword)

| Besoin | Méthode repository | Endpoint de test |
|---|---|---|
| Contrats d'un client identifié par nom/prénom | `IContratRepository.findAllByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase` | `GET /api/contrats/par-client?nom=Boussii&prenom=Hiba%20modifi%C3%A9` |
| Réservations d'un client et véhicule, fin dans une période, tri décroissant | `IReservationRepository.findAllByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc` | `GET /api/reservations/par-client-vehicule?clientId=1&vehiculeId=1&dateDebut=2026-12-01&dateFin=2026-12-31` |
| Agences avec au moins un contrat dont le montant dépasse le seuil | `IAgenceRepository.findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan` | `GET /api/agences/contrats-superieurs?montant=400` |

`Between` inclut les deux dates limites. Le filtre des agences utilise `Distinct` afin qu'une agence ayant plusieurs contrats correspondants ne soit renvoyée qu'une fois.

## Requêtes JPQL

| Besoin | Repository | Endpoint de test |
|---|---|---|
| Véhicules disponibles par ville, catégorie et période, sans chevauchement | `IVehiculeRepository.findAvailableForPeriod` | `GET /api/vehicules/disponibles?ville=Tunis&categorie=CITADINE&dateDebut=2026-12-01&dateFin=2026-12-03` |
| Chiffre d'affaires par agence | `IAgenceRepository.findRevenueByAgency` | `GET /api/agences/chiffre-affaires` |
| Contrats à échéance sous N heures | `IContratRepository.findExpiringBetween`, appelé par `ContratServiceImpl.findExpiringWithinHours` | `GET /api/contrats/echeance-proche?heures=24` |
| Top 5 des clients par nombre de réservations | `IClientRepository.findTopClientsByReservationCount` avec `PageRequest.of(0, 5)` | `GET /api/clients/top-reservations` |

Le chevauchement est inclusif : une réservation est en conflit si son début est antérieur ou égal à la fin demandée et si sa fin est postérieure ou égale au début demandé. Seuls les véhicules au statut `DISPONIBLE` sont retournés.

**Précision des échéances :** `Reservation.dateFin` est de type `LocalDate`, donc la base ne conserve pas l'heure d'échéance. Le paramètre `heures` établit une borne temporelle convertie en dates calendaires; les contrats sont filtrés depuis aujourd'hui jusqu'à la date calendaire de cette borne. Une précision réelle à l'heure près demanderait de migrer la date de fin en `LocalDateTime`.

## Exécution et vérification

1. Démarrer l'application avec le profil de démonstration :

   ```powershell
   mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
   ```

2. Importer `postman/AutoLoc.postman_collection.json` et `postman/AutoLoc-local.postman_environment.json` dans Postman, puis exécuter la collection **dans l'ordre**. Le dossier `09 - Requêtes de l'atelier 9` envoie les sept requêtes après la création des données de test; le nettoyage se trouve dans le dossier suivant.
3. Pour les captures, ouvrir chaque requête de ce dossier dans Postman, cliquer sur **Send**, puis capturer l'URL, le statut HTTP 200 et le corps JSON de réponse. Les mêmes routes sont documentées dans Swagger UI à `/api/swagger-ui.html`.
4. Les tests d'intégration MockMvc couvrent les mappings, le filtrage des contrats/réservations/agences, le chevauchement, le chiffre d'affaires, l'échéance et le top 5.

Captures Swagger exécutées avec le profil `demo` :

- Contrats par client : [atelier-9-contrats-par-client.png](captures/atelier-9-contrats-par-client.png)
- Réservations client/véhicule : [atelier-9-reservations-client-vehicule.png](captures/atelier-9-reservations-client-vehicule.png)
- Agences au-dessus du montant : [atelier-9-agences-seuil-contrat.png](captures/atelier-9-agences-seuil-contrat.png)
- Véhicules disponibles : [atelier-9-vehicules-disponibles.png](captures/atelier-9-vehicules-disponibles.png)
- Chiffre d'affaires : [atelier-9-chiffre-affaires.png](captures/atelier-9-chiffre-affaires.png)
- Contrats à échéance : [atelier-9-contrats-echeance.png](captures/atelier-9-contrats-echeance.png)
- Top 5 des clients : [atelier-9-top-clients.png](captures/atelier-9-top-clients.png)
