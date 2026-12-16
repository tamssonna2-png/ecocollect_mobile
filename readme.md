# EcoCollecte — Plateforme mobile de gestion de la collecte des déchets ménagers

**Cours :** INF 4077 — Mobile Application Development (UY1, Département d'Informatique)  
**Session :** 2026–2027  
**Encadreur :** Dr Azanzi Jiomekong  

---

## 1. Présentation
**EcoCollecte** est une application mobile Android connectée à une API REST Django permettant de digitaliser la gestion des collectes de déchets ménagers : inscription sécurisée avec vérification OTP par e-mail, abonnements (Standard et VIP), choix des créneaux de collecte (ou proposition d'horaires personnalisés), calcul automatique du quota hebdomadaire et des frais d'excédent, collectes à la demande, paiements simulés, tableaux de bord adaptés au profil et assistant chatbot évaluable.

---

## 2. Cas d'utilisation principaux (Use Cases)

| Acteur | Cas d'utilisation couverts | Description |
|---|---|---|
| **Client (Standard / VIP)** | S'inscrire, vérifier son e-mail (OTP), se connecter, gérer son profil | Création de compte avec confirmation du mot de passe (min. 8 caractères), saisie libre du quartier/adresse et validation par code OTP reçu par e-mail. |
| **Client** | Souscrire à un service & payer | Choix entre **Standard** (5 000 FCFA/mois, 20 kg/semaine, max 2 jours) et **VIP** (15 000 FCFA/mois, illimité, prioritaire, max 3 jours) avec paiement simulé. |
| **Client** | Choisir ses jours/horaires de collecte | Sélection parmi les créneaux disponibles de sa zone ou ajout d'un créneau personnalisé (jour et plage horaire). |
| **Client** | Demander une collecte à la demande & consulter ses paiements | Demande ponctuelle hors planning (gratuite pour VIP, `1 000 FCFA + 150 FCFA/kg` pour Standard) et règlement des frais. |
| **Client** | Poser des questions au chatbot | Assistance sur les tarifs, quotas, paiements et collectes. |
| **Agent de collecte** | Consulter ses tournées & enregistrer une collecte | Visualisation des collectes assignées, saisie du poids collecté (kg) et validation du statut (`FAITE`), déclenchant le calcul automatique de l'excédent. |
| **Administrateur** | Tableau de bord global, gestion des agents & évaluation du chatbot | Suivi des indicateurs (clients, agents, abonnements actifs, revenus, collectes), création de comptes Agents et lancement du benchmark du chatbot (`Exact Match` / `F1`). |

---

## 3. Architecture et technologies
- **Application mobile (APK) :** Android natif en Java (SDK 34, Gradle 8.5, stockage local `SharedPreferences` pour la session JWT et le cache hors-ligne du tableau de bord).
- **Backend API REST :** Django 5 + Django REST Framework + SimpleJWT, déployé en HTTPS sur **Vercel**.
- **URL de l'API en production :** `https://ecocollecte-backend.vercel.app/api/v1/`
- **Base de données :** PostgreSQL hébergé sur **Neon**.
- **Notifications & OTP :** Envoi d'e-mails via SMTP Gmail (code OTP à 6 chiffres à l'inscription, reçus de paiement, mises à jour de collecte et notifications administrateur).
- **Chatbot :** Modèle Gemini (`gemini-3.5-flash-lite` avec cascade de secours et repli automatique sur moteur FAQ par similarité), accompagné d'un endpoint d'évaluation (`POST /api/v1/chatbot/evaluate/`).

---

## 4. Comptes de test
Mot de passe commun pour les comptes pré-enregistrés : **`password123`**

| Profil | E-mail | Rôle | Accès |
|---|---|---|---|
| Client | `client@ecocollecte.cm` | `CLIENT` | Tableau de bord client, souscription, créneaux, quota, à la demande, paiement, chatbot |
| Agent | `agent@ecocollecte.cm` | `AGENT` | Tournées du jour, saisie du poids collecté et validation des collectes |
| Administrateur | `admin@ecocollecte.cm` | `ADMIN` | KPIs globaux, création de nouveaux comptes Agents, benchmark du chatbot |

*(Vous pouvez également créer un nouveau compte Client directement depuis l'écran d'inscription de l'application, puis le valider avec le code OTP envoyé à votre adresse e-mail. Les comptes Agents sont créés par l'Administrateur depuis son tableau de bord pour des raisons de sécurité.)*

---

## 5. Fonctionnalités réalisées
1. **Authentification & Sécurité :** Inscription avec double saisie du mot de passe (minimum 8 caractères), vérification OTP par e-mail, authentification JWT (`access` / `refresh`), contrôle d'accès par rôle (`CLIENT`, `AGENT`, `ADMIN`).
2. **Abonnements & Créneaux :** Souscription Standard / VIP, sélection de créneaux existants ou saisie d'un jour et horaire personnalisés dans le respect de la limite du forfait.
3. **Calcul automatique de la quantité et des frais :** Somme hebdomadaire des collectes `FAITE` ; pour les clients Standard, calcul automatique des frais supplémentaires au-delà de 20 kg (`excédent × 150 FCFA/kg`).
4. **Paiements simulés & Notifications :** Règlement simulé (Mobile Money / Carte) avec référence unique (`ECO-XXXXXXXX`), activation automatique de l'abonnement et envoi d'un reçu par e-mail au client et à l'administrateur.
5. **Tableaux de bord par profil :** Vues dédiées Client, Agent et Administrateur, avec mise en cache locale pour consultation hors-ligne.
6. **Chatbot & Évaluation :** Questions-réponses sur le service et évaluation automatisée par métriques `Exact Match`, `F1-score` et taux de prudence.

---

## 6. Installation de l'APK
1. Copiez le fichier **`EcoCollecte.apk`** (ou `app-debug.apk`) sur un smartphone Android (Android 7.0 / API 24 ou supérieur).
2. Autorisez l'installation depuis des sources inconnues si demandé, puis ouvrez le fichier APK pour l'installer.
3. Ou depuis un PC avec ADB :
   ```bash
   adb install -r EcoCollecte.apk
   ```

---

## 7. Limites connues (MVP)
- Les paiements Mobile Money / Carte sont simulés dans le cadre académique (aucun débit réel).
- La gestion CRUD avancée des zones et des offres tarifaires s'effectue via l'API REST ou l'interface d'administration Django (`/admin/`).
