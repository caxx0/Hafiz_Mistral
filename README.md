# Hafiz

Application Android native (Kotlin + Jetpack Compose / Material 3) pour lire et mémoriser le Qur'an en famille, guidée par une mascotte animée. Style ludique façon Duolingo.Aucune publicité, aucun traceur, données exclusivement sur le téléphone.

## Fonctionnalités implémentées

- Onboarding en 3 étapes : langue (fr, en, ar RTL, tr), guide (fille/garçon), prénom.
- Profils famille (8 max) avec code PIN facultatif de 4 chiffres (SHA-256 salé), redemandé après 1 minute hors application.
- Accueil : points, série de jours avec jokers, objectif quotidien (5/10/20), défis du jour, mascotte animée (animations réduites si le téléphone le demande).
- Lecture : 114 sourates et 30 juz', texte arabe othmani, traduction (Saheeh International en, Muhammad Hamidullah fr, Diyanet İşleri tr), phonétique, taille de texte 85–140 %, marque-pages par profil.
- Mémorisation : séances de 1/3/5/10/20 versets, étapes écouter → mots cachés (1/3 puis 2/3) → choix du verset suivant → remise en ordre des mots → récitation → auto-évaluation (À revoir / Hésitant / Je sais, « Je sais » masqué après une erreur), enchaînement en récitant depuis le début, révision espacée de Leitner (0, 1, 3, 7, 14, 30 jours), exercice à l'oreille, passage en boucle (20 versets max).
- Motivation : 10 niveaux, badges, jardin Jannah qui grandit avec les progrès.
- Famille : objectif commun de la semaine (aucun/100/250/500 points), résumé parents protégé par une question de calcul, suppression de profil.
- Écoute : service audio en arrière-plan avec notification (Media3), verset par verset, vitesses 0,75×/1×/1,25×, deux récitateurs (Al-Husary, Ash-Shuraim), téléchargement d'une sourate pour l'écoute hors connexion (fichiers locaux, supprimables).
- Réglages : 10 thèmes, rappel quotidien (heure mémorisée), export/import de sauvegarde JSON (fusion sans perte), sources et crédits.
- Tests unitaires des règles métier (points, séries/jokers, badges, niveaux, Leitner, session de mémorisation, famille/PIN, fusion de sauvegarde).

## Données coraniques

Textes récupérés depuis l'API Quran.com (texte othmani), traductions aux identifiants 20 (Saheeh International), 31 (Muhammad Hamidullah), 77 (Diyanet İşleri), translittération depuis la collection publique `arynzo/quran-english-transliterations-json`. Vérifié : **114 sourates, 6 236 versets** pour chaque texte. Les numéros de juz' proviennent de la même API. Rien n'a été inventé ni modifié.

**Droits :** les traductions et le texte peuvent avoir des conditions d'usage (certaines sont limited à un usage non commercial). À vérifier avant toute publication sur Google Play. Récitateurs : Al-Husary (quranicaudio.com), Ash-Shuraim (quran.foundation) — droits audio à vérifier également.

## Builder

Prérequis : JDK 17, SDK Android (platform 35, build-tools 35.0.1).

    ./gradlew :app:assembleDebug          # APK de test
    ./gradlew :app:testDebugUnitTest      # tests unitaires

Ou via GitHub Actions : onglet **Actions → Build**, qui exécute les tests et produit l'artefact `hafiz-apk-test` (APK debug signé avec la clé de debug — ne pas publier cet APK).

## Reste à régler avant publication

- Tests sur vrai Android (émulateur et téléphone) : lecture, audio en arrière-plan/écran verrouillé, notifications.
- Sauvegarde Google Drive (compte Google, dossier privé app Data) : seul l'export/import de fichier JSON est implémenté.
- Les **deux widgets Android** (rappel + progression) ne sont pas encore implémentés.
- Le **rappel quotidien** stocke l'heure mais n'est pas encore planifié (AlarmManager/WorkManager + notification).
- Enregistrement de la voix pour se réécouter : non implémenté.
- Accessibilité (TalkBack, contentDescription), règles Google Play pour les enfants, politique de confidentialité.
- Droits des textes/traductions/audio à confirmer (voir ci-dessus).
- Board des écrans : voir `docs/ecrans.md`.
