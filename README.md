# JavaBank — Système de Gestion Bancaire Desktop

**Application bancaire complète développée en Java, avec interface graphique Swing et persistance MySQL.**

---

## 📌 Présentation générale

### Objectif du projet

JavaBank est une application de gestion bancaire desktop conçue pour simuler les fonctionnalités essentielles d'un système bancaire moderne. Ce projet vise à démontrer la maîtrise des concepts fondamentaux du développement logiciel en Java : architecture en couches, persistance des données, sécurité applicative et conception d'interfaces utilisateur.

### Problématique technique

Le développement d'une application bancaire implique plusieurs défis techniques majeurs :
- Garantir la **sécurité des données sensibles** (mots de passe, transactions)
- Assurer la **cohérence des opérations financières** (atomicité des transactions)
- Concevoir une **architecture maintenable** et évolutive
- Proposer une **expérience utilisateur fluide** malgré les contraintes de Swing

### Valeur ajoutée

Ce projet se distingue par :
- Une **architecture DAO complète** respectant les bonnes pratiques d'accès aux données
- Un **système d'audit** traçant toutes les opérations critiques
- Une **gestion des rôles** (Administrateur, Client, Gestionnaire)
- Des **exports de données** (CSV, relevés de compte)
- Un **pool de connexions** optimisant les performances

---

## ⚙️ Fonctionnalités principales

### Module Authentification
- Inscription sécurisée avec validation des champs
- Connexion avec hachage PBKDF2 et salt aléatoire
- Gestion des sessions utilisateur
- Récupération et modification du mot de passe

### Module Gestion des Comptes
- Création de comptes bancaires (Courant, Épargne, Entreprise)
- Génération automatique d'IBAN valide
- Consultation du solde en temps réel
- Activation/désactivation de comptes

### Module Opérations Bancaires
- Dépôts avec validation du montant
- Retraits avec contrôle de solde
- Virements internes et externes
- Historique complet des transactions

### Module Administration
- Tableau de bord avec statistiques globales
- Gestion des utilisateurs (CRUD complet)
- Consultation des logs d'audit
- Export des données clients

### Module Reporting
- Génération de relevés de compte
- Export CSV des transactions
- Rapport administrateur consolidé
- Filtres avancés par date, type, montant

---

## 🏗️ Architecture du projet

```
JavaBank/
│
├── config/
│   └── database.properties          # Configuration base de données
│
├── logs/
│   └── javabank.log                 # Fichiers de journalisation
│
├── sql/
│   └── init_database.sql            # Script d'initialisation MySQL
│
├── src/main/java/javabank/
│   │
│   ├── console/
│   │   └── Main.java                # Point d'entrée de l'application
│   │
│   ├── database/
│   │   ├── DatabaseConfig.java      # Chargement de la configuration
│   │   ├── DatabaseConnection.java  # Pool de connexions JDBC
│   │   │
│   │   ├── dao/                     # Data Access Objects
│   │   │   ├── GenericDAO.java      # Interface générique CRUD
│   │   │   ├── UserDAO.java
│   │   │   ├── BankAccountDAO.java
│   │   │   ├── TransactionDAO.java
│   │   │   └── AuditLogDAO.java
│   │   │
│   │   └── entity/                  # Entités métier
│   │       ├── User.java
│   │       ├── BankAccountEntity.java
│   │       ├── TransactionEntity.java
│   │       └── Role.java
│   │
│   ├── gui/                         # Interface graphique Swing
│   │   ├── MainFrame.java           # Fenêtre principale
│   │   │
│   │   ├── panels/                  # Panneaux de l'interface
│   │   │   ├── LoginPanel.java
│   │   │   ├── RegisterPanel.java
│   │   │   ├── DashboardPanel.java
│   │   │   ├── TransactionPanel.java
│   │   │   ├── HistoryPanel.java
│   │   │   ├── ProfilePanel.java
│   │   │   └── AdminPanel.java
│   │   │
│   │   └── utils/                   # Utilitaires graphiques
│   │       ├── ThemeColors.java
│   │       └── ComponentFactory.java
│   │
│   ├── service/                     # Couche métier
│   │   ├── AuthenticationService.java
│   │   └── BankingOperationService.java
│   │
│   └── utils/
│       ├── export/
│       │   └── ExportService.java   # Export CSV et relevés
│       ├── logging/
│       │   └── Logger.java          # Système de journalisation
│       └── security/
│           └── PasswordEncryption.java
│
└── src/test/java/                   # Tests unitaires
```

### Logique architecturale

L'application suit une **architecture en couches** :

| Couche | Responsabilité |
|--------|----------------|
| **Présentation (GUI)** | Affichage et interactions utilisateur |
| **Service** | Logique métier et orchestration |
| **DAO** | Accès aux données et requêtes SQL |
| **Entity** | Modèles de données |

Cette séparation garantit une **maintenabilité optimale** : modifier la base de données n'impacte pas l'interface, et inversement.

---

## 🛠️ Technologies et outils

### Backend
| Technologie | Version | Usage |
|-------------|---------|-------|
| Java | 17+ | Langage principal |
| JDBC | - | Connexion base de données |
| PBKDF2 | - | Hachage sécurisé des mots de passe |

### Frontend
| Technologie | Usage |
|-------------|-------|
| Java Swing | Interface graphique desktop |
| Custom Components | Composants personnalisés modernes |

### Base de données
| Technologie | Version | Usage |
|-------------|---------|-------|
| MySQL | 8.0+ | Persistance des données |
| InnoDB | - | Moteur transactionnel |

### Outils de développement
| Outil | Usage |
|-------|-------|
| Gradle | Build et gestion des dépendances |
| Git | Versionnement du code |
| MySQL Workbench | Administration BDD |

---

## 📊 État d'avancement du projet

| Module | Statut | Maturité |
|--------|--------|----------|
| Authentification | ✅ Terminé | Production |
| Gestion des comptes | ✅ Terminé | Production |
| Opérations bancaires | ✅ Terminé | Production |
| Historique transactions | ✅ Terminé | Production |
| Administration | ✅ Terminé | Production |
| Export CSV | ✅ Terminé | Production |
| Relevés de compte | ✅ Terminé | Production |
| Système d'audit | ✅ Terminé | Production |
| Pool de connexions | ✅ Terminé | Production |
| Tests unitaires | 🔄 En cours | Développement |

**État global : Projet finalisé et fonctionnel**

---

## 🚀 Installation et exécution

### Prérequis

- **Java JDK 17** ou version supérieure
- **MySQL Server 8.0** ou version supérieure
- **Gradle 7.0+** (optionnel, wrapper inclus)
- **MySQL Connector/J** (driver JDBC)

### Étape 1 : Cloner le projet

```bash
git clone https://github.com/ELODM/JavaBank.git
cd JavaBank
```

### Étape 2 : Créer la base de données

```bash
# Connexion à MySQL
mysql -u root -p

# Exécuter le script d'initialisation
source sql/init_database.sql
```

Le script crée automatiquement :
- La base de données `javabank`
- Toutes les tables nécessaires
- Les rôles par défaut
- Un utilisateur de démonstration

### Étape 3 : Configurer la connexion

Éditer le fichier `config/database.properties` :

```properties
# Adapter selon votre configuration MySQL
db.url=jdbc:mysql://localhost:3306/javabank?useSSL=false&serverTimezone=UTC
db.user=root
db.password=votre_mot_de_passe
db.driver=com.mysql.cj.jdbc.Driver
```

### Étape 4 : Compiler et exécuter

**Avec Gradle :**
```bash
./gradlew run
```

**Compilation manuelle :**
```bash
# Compiler
javac -d out -cp "lib/*" src/main/java/javabank/**/*.java

# Exécuter
java -cp "out:lib/*" javabank.console.Main
```

---

## 📖 Utilisation du projet

### Identifiants de test

| Rôle | Identifiant | Mot de passe |
|------|-------------|--------------|
| Client | `demo` | `demo123` |
| Administrateur | `admin` | `admin123` |

### Scénario 1 : Parcours client

1. Se connecter avec les identifiants client
2. Consulter le tableau de bord (solde, comptes)
3. Effectuer un dépôt ou un retrait
4. Consulter l'historique des transactions
5. Exporter un relevé de compte

### Scénario 2 : Parcours administrateur

1. Se connecter avec les identifiants admin
2. Visualiser les statistiques globales
3. Gérer les utilisateurs (création, modification, suppression)
4. Consulter les logs d'audit
5. Exporter la liste des clients

---

## 🔒 Bonnes pratiques et choix techniques

### Sécurité

| Mesure | Implémentation |
|--------|----------------|
| Hachage des mots de passe | PBKDF2 avec salt aléatoire de 30 caractères |
| Protection injection SQL | PreparedStatement systématique |
| Gestion des rôles | Contrôle d'accès au niveau service |
| Audit | Traçabilité de toutes les opérations sensibles |
| Configuration | Externalisation des credentials |

### Performance

| Optimisation | Bénéfice |
|--------------|----------|
| Pool de connexions | Réutilisation des connexions MySQL |
| Index sur colonnes clés | Requêtes de recherche optimisées |
| Pagination | Chargement progressif des données volumineuses |

### Maintenabilité

| Pratique | Avantage |
|----------|----------|
| Architecture DAO | Découplage données/métier |
| Interface générique | Code réutilisable |
| Logging centralisé | Diagnostic facilité |
| Configuration externalisée | Déploiement simplifié |

---

## 🔮 Améliorations futures

### Court terme
- [ ] Compléter la couverture de tests unitaires
- [ ] Ajouter la validation côté client (regex)
- [ ] Implémenter les notifications en temps réel

### Moyen terme
- [ ] Migrer vers JavaFX pour une interface plus moderne
- [ ] Ajouter l'authentification à deux facteurs (2FA)
- [ ] Intégrer un système de génération de PDF

### Long terme
- [ ] Développer une API REST pour une version web
- [ ] Conteneuriser l'application avec Docker
- [ ] Mettre en place une CI/CD avec GitHub Actions

---

## 🎓 Contexte académique

Ce projet a été réalisé dans le cadre d'un cursus universitaire en informatique. Il vise à consolider les compétences suivantes :

- Développement orienté objet en Java
- Conception d'interfaces graphiques desktop
- Modélisation et manipulation de bases de données relationnelles
- Mise en œuvre de patterns de conception (DAO, Singleton, Factory)
- Application des principes de sécurité applicative

---

## 💡 Compétences démontrées

| Domaine | Compétences |
|---------|-------------|
| **Développement Java** | POO, Collections, JDBC, Swing |
| **Architecture logicielle** | MVC, DAO, Couches applicatives |
| **Base de données** | Modélisation, SQL, Transactions |
| **Sécurité** | Hachage, Injection SQL, Audit |
| **Qualité logicielle** | Logging, Documentation, Tests |

---




---

*Projet développé dans un cadre académique — 2026*
