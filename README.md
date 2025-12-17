# Application de Gestion Hôtel - Java Swing avec JDBC

Application Java Swing simple pour la gestion d'un hôtel avec JDBC et MySQL.

## ✅ Avantages de JDBC

- **Aucune dépendance complexe** : Seul MySQL Connector est nécessaire
- **JDBC inclus dans Java** : Pas besoin de Hibernate ou JPA
- **Simple et direct** : Code plus facile à comprendre
- **Léger** : Moins de bibliothèques à gérer

## Structure du Projet

```
src/main/java/com/hotel/
├── entity/          # Entités (Chambre, Client, Reservation)
├── dao/             # Data Access Objects avec JDBC
├── util/            # Utilitaires (DatabaseUtil)
├── view/            # Interfaces Swing
└── Main.java        # Point d'entrée
```

## Prérequis

1. **Java JDK 8 ou supérieur**
2. **MySQL Server** (port 4306)
3. **MySQL Connector** (seule dépendance externe)

## Installation

### 1. Télécharger MySQL Connector

- **URL** : https://dev.mysql.com/downloads/connector/j/
- **Version recommandée** : 8.0.x
- Télécharger : `mysql-connector-j-8.x.x.jar`

### 2. Créer le dossier lib

Créez un dossier `lib` à la racine du projet et placez-y le JAR :

```
reservation hotel java/
├── lib/
│   └── mysql-connector-j-8.x.x.jar
├── src/
└── database.sql
```

### 3. Ajouter au Classpath

#### Eclipse
1. Clic droit sur le projet → **Properties**
2. **Java Build Path** → **Libraries**
3. **Add External JARs...**
4. Sélectionnez `mysql-connector-j-8.x.x.jar`
5. **Apply and Close**

#### IntelliJ IDEA
1. **File** → **Project Structure** → **Libraries**
2. **+** → **Java**
3. Sélectionnez `mysql-connector-j-8.x.x.jar`
4. **OK**

#### NetBeans
1. Clic droit sur le projet → **Properties**
2. **Libraries** → **Add JAR/Folder...**
3. Sélectionnez `mysql-connector-j-8.x.x.jar`
4. **OK**

### 4. Créer la Base de Données

Exécutez le script SQL `database.sql` dans MySQL :

```sql
CREATE DATABASE IF NOT EXISTS hotel_db;
USE hotel_db;
-- (voir database.sql pour les tables)
```

Ou exécutez directement le fichier `database.sql` dans votre client MySQL.

## Configuration

Si vous devez modifier les paramètres de connexion, éditez `DatabaseUtil.java` :

```java
private static final String URL = "jdbc:mysql://localhost:4306/hotel_db?...";
private static final String USERNAME = "root";
private static final String PASSWORD = "";
```

## Compilation et Exécution

### Avec un IDE
1. Ajoutez MySQL Connector au classpath (voir ci-dessus)
2. Exécutez `Main.java`

### En ligne de commande

```bash
# Windows
javac -cp "lib\mysql-connector-j-8.x.x.jar" -d bin src\main\java\com\hotel\**\*.java
java -cp "bin;lib\mysql-connector-j-8.x.x.jar" com.hotel.Main

# Linux/Mac
javac -cp "lib/mysql-connector-j-8.x.x.jar" -d bin src/main/java/com/hotel/**/*.java
java -cp "bin:lib/mysql-connector-j-8.x.x.jar" com.hotel.Main
```

## Utilisation

1. **Créer la base de données** : Exécutez `database.sql`
2. **Lancer l'application** : Exécutez `Main.java`
3. La fenêtre principale affiche trois options :
   - **Gérer les Chambres** : Ajouter et consulter les chambres
   - **Gérer les Clients** : Ajouter et consulter les clients
   - **Gérer les Réservations** : Créer et consulter les réservations

## Fonctionnalités

- ✅ Gestion des chambres (numéro, type, prix, disponibilité)
- ✅ Gestion des clients (nom, prénom, email, téléphone)
- ✅ Gestion des réservations (client, chambre, dates, calcul automatique du montant)
- ✅ Interface graphique simple et intuitive
- ✅ Persistance avec JDBC (simple et direct)

## Dépannage

### Erreur "ClassNotFoundException: com.mysql.cj.jdbc.Driver"
**Solution** : Vérifiez que MySQL Connector est bien dans le classpath

### Erreur de connexion
**Vérifiez** :
1. MySQL est démarré sur le port 4306
2. La base `hotel_db` existe
3. Les tables sont créées (exécutez `database.sql`)
4. Le nom d'utilisateur et mot de passe sont corrects dans `DatabaseUtil.java`

## Auteur

Projet créé pour la gestion d'un système de réservation hôtel avec JDBC.
