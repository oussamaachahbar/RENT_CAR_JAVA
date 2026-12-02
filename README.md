<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=gradient&customColorList=12,14,18,24&height=280&section=header&text=RentWheels&fontSize=80&fontColor=ffffff&animation=fadeIn&fontAlignY=36&desc=Plateforme%20intelligente%20de%20location%20de%20v%C3%A9hicules&descSize=22&descAlignY=58" width="100%" alt="RentWheels"/>

<a href="https://github.com/oussamaachahbar/RENT_CAR_JAVA">
  <img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=22&duration=3000&pause=900&color=2563EB&center=true&vCenter=true&width=760&lines=Gestion+de+flottes+multi-agences;V%C3%A9rification+automatique+des+documents;R%C3%A9servations+%26+paiements+en+temps+r%C3%A9el;Dashboard+analytique+interactif" alt="Typing animation"/>
</a>

<br/>

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21-2563EB?style=for-the-badge&logo=java&logoColor=white)](https://openjfx.io/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Hibernate](https://img.shields.io/badge/Hibernate-JPA-59666C?style=for-the-badge&logo=hibernate&logoColor=white)](https://hibernate.org/)
[![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)

![Stars](https://img.shields.io/github/stars/oussamaachahbar/RENT_CAR_JAVA?style=flat-square&logo=github&color=EAB308)
![Forks](https://img.shields.io/github/forks/oussamaachahbar/RENT_CAR_JAVA?style=flat-square&logo=github&color=2563EB)
![Last commit](https://img.shields.io/github/last-commit/oussamaachahbar/RENT_CAR_JAVA?style=flat-square&color=22C55E)
![Language](https://img.shields.io/github/languages/top/oussamaachahbar/RENT_CAR_JAVA?style=flat-square&color=ED8B00)

<br/>

**[📖 À propos](#-à-propos)** •
**[✨ Fonctionnalités](#-fonctionnalités)** •
**[🏗️ Architecture](#️-architecture)** •
**[🛠️ Stack](#️-stack-technique)** •
**[🚀 Installation](#-installation--démarrage)** •
**[🔑 Comptes de test](#-comptes-de-test)**

</div>

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%" alt="divider"/>

## 📖 À propos

**RentWheels** est une application de bureau développée en **JavaFX** qui simplifie la gestion de la location de véhicules. Elle permet à plusieurs agences de gérer leur propre flotte, leurs clients et leurs réservations, tout en offrant aux clients une interface intuitive et sécurisée pour réserver.

> 💡 Le projet met l'accent sur la **vérification automatique des documents** (permis de conduire et CIN) et sur la gestion du **cycle de vie complet** des réservations.

<div align="center">

| 🏢 Multi-agences | 🛡️ Sécurisé | 🧠 Intelligent | 📈 Analytique |
|:---:|:---:|:---:|:---:|
| Chaque agence gère sa flotte et ses clients | Rôles, BCrypt, validations métier | Contrôle auto. du permis, anti-fraude | KPIs et graphiques en temps réel |

</div>

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%" alt="divider"/>

## ✨ Fonctionnalités

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>🔐 Authentification & rôles</h3>
      Système sécurisé avec trois rôles : <code>ADMIN</code>, <code>AGENCE</code>, <code>CUSTOMER</code>.
    </td>
    <td width="50%" valign="top">
      <h3>🚙 Gestion de flotte</h3>
      CRUD complet des marques et véhicules (voitures et camions). Suivi de la maintenance et de l'assurance.
    </td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📄 Vérification des documents</h3>
      Upload sécurisé de la CIN et du permis. Contrôle automatique de la catégorie requise : <b>B</b> pour une voiture, <b>C</b> pour un camion.
    </td>
    <td valign="top">
      <h3>📅 Gestion des réservations</h3>
      Cycle de vie complet <code>Pending</code> → <code>In Progress</code> → <code>Finished</code>, avec avance et paiement du solde.
    </td>
  </tr>
  <tr>
    <td valign="top">
      <h3>💥 Gestion des dommages</h3>
      Suivi des accidents par client, avec <b>blocage automatique</b> après 10 dommages.
    </td>
    <td valign="top">
      <h3>📊 Tableau de bord analytique</h3>
      KPIs en temps réel (revenus, véhicules disponibles, clients…) et graphiques de répartition.
    </td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>💳 Paiement</h3>
      Interface de simulation de paiement par carte bancaire.
    </td>
  </tr>
</table>

### 🔄 Cycle de vie d'une réservation

<div align="center">
  <img src="docs/reservation-lifecycle.svg" alt="Cycle de vie d'une réservation : Pending, In Progress, Finished" width="100%"/>
</div>

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%" alt="divider"/>

## 🏗️ Architecture

Architecture **MVC** avec **Repository Pattern** et couche **Service** pour la logique métier.

<div align="center">
  <img src="docs/architecture.svg" alt="Architecture : Vues FXML, Controllers, Services, Repositories, Hibernate, MySQL" width="100%"/>
</div>

<details>
<summary><b>📂 Structure du projet</b></summary>

```text
src/main/java/org/team/rentwheels
├── controllers/     # Événements de l'interface (login, car, brand, reservation…)
├── models/          # Entités JPA et enums
├── repositories/    # Accès aux données
├── services/        # Logique métier (validation, calculs, sécurité)
├── exception/       # Exceptions personnalisées
└── utils/           # Utilitaires
src/main/resources
├── fxml/            # Interfaces graphiques
└── style/           # Feuilles de style CSS
```

</details>

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%" alt="divider"/>

## 🛠️ Stack technique

<div align="center">

![Java](https://img.shields.io/badge/Java_21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX_21-2563EB?style=for-the-badge&logo=java&logoColor=white)
![CSS](https://img.shields.io/badge/CSS_custom-1572B6?style=for-the-badge&logo=css3&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL_8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

</div>

| Couche | Technologie |
|---|---|
| **Langage** | Java 21 |
| **Interface** | JavaFX 21, CSS personnalisé, JFoenix |
| **ORM** | Hibernate / JPA (Jakarta Persistence) |
| **Base de données** | MySQL 8.0 |
| **Sécurité** | jBCrypt |
| **Architecture** | MVC + Repository Pattern |
| **Build** | Maven |

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%" alt="divider"/>

## 🚀 Installation & démarrage

**Prérequis** : JDK 21+, MySQL 8.0+, Maven (ou le wrapper `mvnw` inclus).

<details open>
<summary><b>1️⃣ Cloner le dépôt</b></summary>

```bash
git clone https://github.com/oussamaachahbar/RENT_CAR_JAVA.git
cd RENT_CAR_JAVA
```

</details>

<details>
<summary><b>2️⃣ Configurer la base de données</b></summary>

Dans MySQL Workbench ou en terminal, exécutez le script fourni :

```sql
SOURCE rentwheels.sql;
```

> Le script crée la base et insère les données de test. Utilisez le chemin absolu si besoin.

</details>

<details>
<summary><b>3️⃣ Configurer la connexion</b></summary>

Ouvrez `src/main/java/org/team/rentwheels/DatabaseConnection.java` (ou le fichier de configuration équivalent) et modifiez l'URL, l'utilisateur (`root` par défaut) et le mot de passe.

</details>

<details>
<summary><b>4️⃣ Lancer l'application</b></summary>

```bash
./mvnw clean javafx:run
```

Ou exécutez la classe `Launcher` depuis IntelliJ IDEA.

</details>

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%" alt="divider"/>

## 🔑 Comptes de test

| Rôle | Email | Mot de passe |
|---|---|---|
| 👑 Admin (Casablanca) | `admin.casa@rentwheels.ma` | `password` |
| 👤 Client | `oussama.achahbar@gmail.com` | `password` |
| 👤 Client | `jawad.arbahi@gmail.com` | `password` |

> ⚠️ Comptes de développement uniquement.

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%" alt="divider"/>

<div align="center">

### 👨‍💻 Auteur

**Oussama Achahbar**

[![GitHub](https://img.shields.io/badge/GitHub-@oussamaachahbar-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/oussamaachahbar)

<sub>Développé avec ❤️ et beaucoup de ☕</sub>

⭐ **Un petit coup d'étoile fait toujours plaisir !** ⭐

<img src="https://capsule-render.vercel.app/api?type=waving&color=gradient&customColorList=12,14,18,24&height=120&section=footer" width="100%" alt="footer"/>

</div>
