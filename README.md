# SmartStock v1.3 — Solution Professionnelle de Gestion Commerciale

**Concepteur & Développeur Principal :** Arsène KAPEND A KALEND  
**Contact Direct / WhatsApp :** +243 977811446  
**Ville :** Kolwezi, République Démocratique du Congo  
**Version :** 1.3 (Build 4 - Release Certifiée)

---

## 📱 Présentation Générale

**SmartStock** est une application Android moderne, rapide et autonome conçue pour les commerces de détail, alimentations, dépôts et boutiques en RDC et en Afrique subsaharienne.

Elle fonctionne **à 100% hors-ligne (sans connexion Internet requise)** avec une base de données locale Room SQLite sécurisée.

---

## ✨ Fonctionnalités Majeures

### 1. 🔄 Mouvement de Stock & Approvisionnement
- **Entrées de Stock (Achat Marché) :** Enregistrement rapide par code article (ex: 2530), désignation, quantité achetée, prix de vente unitaire et prix d'achat.
- **Suivi des Ventes par Jour :** L'application suit automatiquement les ventes de la semaine jour par jour :
  - *Lundi : vous vendez 3 => il reste 9*
  - *Mardi : vous vendez 3 => il reste 6*
  - *Mercredi : vous vendez 3 => il reste 3*
- **Valorisation du Stock en FC :**
  - Valeur du stock restant par article en temps réel (ex: 3 × 25.000 FC = 75.000 FC).
  - Valeur marchande totale de la boutique calculée automatiquement en Franc Congolais (FC) et en Dollar ($ USD).

### 2. 📋 Clôture de Semaine (Bilan Hebdomadaire du Samedi)
- Bouton **« CLÔTURE DE SEMAINE »** pour figer les résultats :
  - Code article (ex: 2530)
  - Stock début
  - Quantité vendue
  - Clôture (Stock restant)
  - Argent vendu (FC & $)
  - Reste en boutique (FC & $)
- Archivage permanent de chaque semaine dans l'historique des clôtures.

### 3. 📑 Export PDF Officiel & Partage WhatsApp
- **Export PDF HD :** Génération instantanée d'un bilan officiel multi-colonnes conforme aux normes comptables.
- **Envoi WhatsApp en 1 clic :** Partage direct du fichier PDF généré vers vos contacts ou groupes WhatsApp.
- **Impression Directe :** Compatible avec les imprimantes réseau, Bluetooth et thermiques Android.

### 4. 🛒 Caisse & Encaissement (POS)
- **Vente Comptant (Cash) :** Ticket de caisse thermique immédiat.
- **Vente à Crédit (Madeni) :** Association à un client avec acompte éventuel et suivi du carnet de dettes.

### 5. 👥 Carnet des Dettes & Remboursements
- Fiches clients détaillées avec plafond de crédit.
- Enregistrement des remboursements partiels ou complets (statuts *EN COURS* et *SOLDÉ*).

### 6. 💱 Multi-Devises (CDF / USD)
- Gestion simultanée en Francs Congolais (FC) et Dollars américains ($ USD).
- Taux de change configurable instantanément.

### 7. 🔑 Système de Licences Hors-Ligne
- Protection par licence cryptographique avec registre de 5 000 codes d'activation annuels.

---

## 📂 Contenu de ce Package ZIP

1. **`SmartStock.apk`** : Fichier d'installation universel signé et prêt pour Android 7.0 à 15+.
2. **Code Source Complet** : Projet Android Studio complet (`app/`, `gradle/`, `build.gradle.kts`, `settings.gradle.kts`).
3. **`DOCUMENTATION_APPLICATION_SMARTSTOCK.pdf`** : Manuel d'utilisation illustré complet.
4. **`REGISTRE_OFFICIEL_5000_CODES_CONCEPTEUR.pdf`** : Registre PDF officiel des 5 000 codes de licence.
5. **`REGISTRE_5000_CODES_CONCEPTEUR.csv`** : Fichier tableur Excel/CSV des codes de licence.

---

## 🚀 Compilation Automatique sur GitHub (APK Final)

Ce dépôt inclut un workflow GitHub Actions (`.github/workflows/build-apk.yml`) prêt à l'emploi :
1. Dès que vous exportez ou poussez le projet sur **GitHub**, la compilation Android se lance automatiquement (tests unitaires + génération de `SmartStock.apk` signé).
2. Pour télécharger votre APK compilé sur GitHub :
   - Ouvrez votre dépôt sur GitHub et cliquez sur l'onglet **Actions** &rarr; sélectionnez la dernière exécution verte &rarr; téléchargez **`SmartStock-APK`** dans **Artifacts**.
   - Ou ouvrez l'onglet **Releases** à droite de votre dépôt pour télécharger directement **`SmartStock.apk`**.

---

## 💻 Ouverture dans Android Studio

1. Décompressez l'archive `SmartStock_Projet_Complet.zip` (ou clonez le dépôt GitHub).
2. Ouvrez **Android Studio** (Koala, Ladybug ou version plus récente).
3. Choisissez **File > Open...** et sélectionnez le dossier du projet.
4. Laissez Gradle synchroniser les dépendances (JDK 21 configuré).
5. Cliquez sur **Run (▶)** ou exécutez `./gradlew assembleRelease` pour générer l'APK.

---

## 📲 Installation Directe sur Smartphone

1. Transférez le fichier **`SmartStock.apk`** sur votre téléphone (par câble USB, WhatsApp ou téléchargement direct).
2. Appuyez sur le fichier **SmartStock.apk**.
3. Si Android vous demande d'autoriser l'installation depuis cette source, validez dans les Paramètres.
4. Appuyez sur **Installer** puis **Ouvrir**.

---
*Développé avec passion pour le commerce congolais • Arsène KAPEND A KALEND*
