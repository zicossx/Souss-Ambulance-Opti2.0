# Rapport Technique : Souss-Ambulance-Opti

## 1. Présentation du projet

### 1.1 Introduction
**Souss-Ambulance-Opti** est une plateforme intégrée et innovante conçue pour la gestion centralisée des urgences médicales et du parc ambulancier, particulièrement pensée pour optimiser les temps de réponse dans la région ciblée. Le système fait le pont entre les patients nécessitant une intervention, les chauffeurs d'ambulances, et les centres hospitaliers (tour de contrôle).

### 1.2 Contexte et Objectifs
Le paramétrage des urgences médicales nécessite une coordination en temps réel, une gestion précise de la localisation géographique et un flux d'informations fiable. 

Les objectifs principaux du système sont les suivants :
- **Optimisation des interventions :** Réduire les délais d'affectation et d'arrivée d'une ambulance sur le lieu de l'urgence.
- **Suivi en temps réel (Tracking) :** Assurer un suivi constant de la flotte d'ambulances et des missions actives via une interface de cartographie pour le tableau de bord hospitalier.
- **Centralisation des données médicales :** Mettre à la disposition des équipes d'intervention les informations vitales des patients (groupe sanguin, allergies, contact d'urgence).
- **Communication inter-acteurs :** Faciliter la synchronisation entre les hôpitaux (affectation et suivi), les chauffeurs d'ambulance (navigation et statut de la mission) et les patients (demande SOS et historique).

### 1.3 Utilité du système
Cette plateforme digitalise et automatise des processus traditionnellement manuels. Elle permet :
- Au **Patient** de lancer une alerte SOS ou planifier un transport médical facilement, avec ses données médicales directement rattachées à la demande.
- Au **Chauffeur** de recevoir les détails de la mission (lieu de prise en charge, destination) avec un guidage optimisé.
- À l'**Hôpital** de disposer d'une "Tour de Contrôle" répertoriant les ambulances disponibles, les urgences en cours, afin de dispatcher efficacement la flotte.

---

## 2. Architecture de la base de données

La base de données relationnelle est propulsée par **PostgreSQL**. Elle a été modélisée pour garantir l'intégrité, la traçabilité et une relation fluide entre toutes les entités du système. 

### 2.1 Les Entités Principales (Tables) et leur logique

- **`patient`** : Stocke toutes les informations civiles et médicales des usagers.
  - *Champs clés :* `national_id`, `birth_date`, `blood_type`, `allergies`, `emergency_contact`.
  - *Interconnexion :* Lié aux missions (`mission`) pour indiquer l'identité et les constantes nécessaires pour la prise en charge.

- **`ambulance`** : Représente la flotte de véhicules.
  - *Champs clés :* `registration_number`, `capacity`, `current_latitude`, `current_longitude`.
  - *Énumération :* Utilise le type `ambulance_status` (`available`, `on_mission`, `maintenance`, `out_of_service`) pour gérer dynamiquement sa disponibilité en temps réel.
  - *Interconnexion :* Rattachée à un hôpital de base (`current_hospital_id`).

- **`driver`** : Gère le profil et les identifiants d'accès des chauffeurs.
  - *Champs clés :* `license_number`, `phone`.
  - *Interconnexion :* Affecté de manière unique à une ambulance (`ambulance_id`). 

- **`hospital`** : Représente les centres de soins et les points de chute.
  - *Champs clés :* `code`, `name`, `latitude`, `longitude`.
  - *Interconnexion :* Sert de base pour les ambulances et de points d'origine/destination pour les missions.

- **`mission`** : La table pivot du système régissant la logistique d'une urgence.
  - *Champs clés :* `mission_code`, `pickup_latitude/longitude`, `priority_level` (1 à 3), chronodatages complets (`scheduled_at`, `started_at`, `completed_at`).
  - *Énumération :* Utilise le type `mission_status` (`pending`, `dispatched`, `in_progress`, `completed`, `cancelled`).
  - *Interconnexion :* Relie le `patient_id` (le demandeur), l'`ambulance_id` (le transporteur), l'`origin_hospital_id` et le `destination_hospital_id` (logistique).

### 2.2 Triggers et Intégrité
L'architecture base de données utilise des triggers (`trg_table_updated_at`) sur toutes les tables principales pour des mises à jour automatiques des timestamps, garantissant une historisation et une traçabilité précise. L'extension `pgcrypto` est également incluse pour le stockage crypté (ex: UUIDs).

---

## 3. Étapes d'exécution et de déploiement

Ce guide détaille comment mettre en place l'environnement et lancer l'API Backend Java native ainsi que l'application Frontend Flutter.

### 3.1 Récupération du code
Ouvrez votre terminal et clonez le dépôt GitHub vers votre machine locale :
```bash
git clone <URL_DU_DEPOT_GITHUB>
cd projet-ambulance
```

### 3.2 Importer la base de données via pgAdmin

1. **Prérequis :** Assurez-vous que PostgreSQL est bien installé et tourne sur le port `5432`.
2. **Créer la base de données :**
   - Ouvrez **pgAdmin**.
   - Connectez-vous à votre serveur local.
   - Faites un clic droit sur "Databases" -> "Create" -> "Database...".
   - Nommez-la `ambulance_db` (ou le nom spécifié pour l'environnement).
3. **Restaurer les données :**
   - Clic droit sur la base de données nouvellement créée.
   - Sélectionnez "Restore".
   - Dans "Filename/Ouvrir", sélectionnez le fichier fourni `database_ambulance.sql` présent à la racine du projet.
   - Alternative avec le *Query Tool* : Ouvrez un *Query Tool* sur la base, copiez-collez tout le contenu de `database_ambulance.sql`, puis exécutez (`F5`). Toutes les tables, types `Enum` et les données de test (patients, hôpitaux, etc.) seront initialisés.

### 3.3 Configuration de l'environnement local et du Backend (Java)

Le backend est une application **Java Native (JDBC) accompagnée d'un serveur HTTP intégré**, compilée via Maven (pas de Spring Boot).
1. **Prérequis :** JDK 17+ et Maven installés.
2. **Base de données :** 
   Vérifiez que votre instance locale accepte les connexions. Les identifiants (utilisateur/mot de passe JDBC) peuvent nécessiter une vérification dans le code source Java ou être passés en variables d'environnement.
3. **Compilation et exécution :**
```bash
# Se placer dans le répertoire du projet si ce n'est pas déjà fait
cd projet-ambulance

# Compilation et création du "Fat JAR"
mvn clean package

# Lancement du serveur backend
java -jar target/souss-ambulance-opti-1.0.0.jar
```
Le backend démarrera son serveur Web natif et sera prêt à recevoir et traiter les requêtes de l'application.

### 3.4 Lancement de l'application (Frontend Flutter)

1. **Prérequis :** Flutter SDK installé et configuré (avec Android Studio ou VS Code installés). Un émulateur (Android/iOS) ou un navigateur web doit être fonctionnel.
2. **Installation des dépendances :**
```bash
# Toujours depuis la racine du projet qui contient le projet Flutter
flutter pub get
```
3. **Lancement de l'application :**
Pour procéder au lancement sur votre téléphone physique ou émulateur :
```bash
flutter run
```
*Note : Si vous testez spécifiquement le tableau de bord de la tour de contrôle "Hôpital", pour le confort visuel, il est souvent recommandé de lancer l'application en mode Web :*
```bash
flutter run -d chrome
```

Le système est désormais en ligne. Vous devriez pouvoir sélectionner et simuler des actions pour un Patient, un Chauffeur ou la Tour de contrôle d'un Hôpital.
voila mercie 