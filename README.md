# Hafiz

Application Android native (Kotlin + Jetpack Compose / Material 3) pour lire et mémoriser le Qur'an en famille, guidée par une mascotte animée. Design ludique façon Duolingo : boutons en relief, cartes, barre de navigation, confettis. Aucune publicité, aucun traceur, données exclusivement sur le téléphone.

## Fonctionnalités

- **Onboarding** 3 étapes : langue (fr, en, ar RTL, tr), guide (fille/garçon), prénom.
- **Profils famille** (8 max) avec code PIN facultatif de 4 chiffres (SHA-256 salé), redemandé après 1 minute hors application.
- **Accueil refondu** : mascotte animée, barre de progression de l'objectif quotidien (5/10/20 pts), cartes de stats (points, série, niveau), défis quotidiens interactifs avec barres de progression et **coffre à 20 points** à ouvrir.
- **Lecture** : 114 sourates et 30 juz', arabe othmani, traduction (Saheeh International en, Hamidullah fr, Diyanet tr), phonétique, taille 85–140 %, marque-pages par profil.
- **Mémorisation** : séances de 1/3/5/10/20 versets, étapes écouter → mots cachés (1/3 puis 2/3) → verset suivant → ordre des mots → récitation → auto-évaluation (« Je sais » masqué après erreur), enchaînement, **confettis** en fin de séance, révision Leitner (0, 1, 3, 7, 14, 30 j).
- **Exercices** : enregistrement de sa voix pour se réécouter (effacée à la fermeture, jamais envoyée), **répétition en boucle** d'un passage (20 versets max) avec arrêt automatique (répétitions ou durée 10/20/30 min), **exercice à l'oreille** (écouter un verset et trouver le suivant, avec score).
- **Écoute** : service audio en arrière-plan avec notification (Media3), vitesses 0,75×/1×/1,25×, récitateurs Al-Husary et Ash-Shuraim, téléchargement hors connexion supprimable.
- **Motivation** : 10 niveaux, badges, **jardin Jannah animé** (ciel dégradé, soleil, nuages, rivière avec reflets, arbres qui grandissent avec le niveau, palmiers, fleurs, papillons volants).
- **Famille** : objectif hebdomadaire (aucun/100/250/500), résumé parents protégé par question de calcul, suppression de profil.
- **Rappel quotidien planifié** (AlarmManager) : notification si la famille n'a pas tous atteint son objectif du jour.
- **2 widgets Android redimensionnables** : rappel (mascotte, série, message selon l'heure) et progression (points, série, objectif, semaine).
- **Réglages** : 10 thèmes, rappel (heure + permission notification), export/import de sauvegarde JSON avec fusion sans perte, sources et crédits.
- **36 tests unitaires** des règles métier.

## Ressources externes (libres de droits)

- **Polices** : Poppins (UI) et Amiri Quran (texte arabe), Google Fonts, licence OFL — `app/src/main/res/font/`.
- **Icônes** : Material Design Icons via Iconify, converties en VectorDrawable Android — `app/src/main/res/drawable/ic_*.xml` (barre de navigation, boutons, défis, marque-pages).
- **Animations Lottie** (LottieFiles, Lottie Simple License) avec `lottie-compose` : confettis de célébration en fin de séance de mémorisation et feux d'artifice quand l'objectif quotidien est atteint — `app/src/main/res/raw/`.

## Données coraniques

API Quran.com (texte othmani), traductions identifiants 20 (Saheeh International), 31 (Hamidullah), 77 (Diyanet İşleri), translittération : collection publique `arynzo/quran-english-transliterations-json`. Vérifié : **114 sourates, 6 236 versets** par texte. Rien d'inventé ni modifié.

**Droits :** conditions d'usage des traductions/texte/audio à vérifier avant publication sur Google Play. Récitateurs : Al-Husary (quranicaudio.com), Ash-Shuraim (quran.foundation).

## Builder

Prérequis : JDK 17, SDK Android (platform 35, build-tools 35.0.1).

    ./gradlew :app:assembleDebug          # APK de test
    ./gradlew :app:testDebugUnitTest      # tests unitaires

GitHub Actions (onglet **Actions → Build**) exécute les tests et produit l'artefact `hafiz-apk-test` (APK debug, ne pas publier).

## Reste à régler avant publication

- Tests sur vrai Android (émulateur/téléphone) : interface, audio en arrière-plan/écran verrouillé, widgets, rappel.
- Sauvegarde **Google Drive** (compte Google, dossier privé app Data) : seul l'export/import de fichier JSON est implémenté.
- L'alarme du rappel est **inexacte** (`setAndAllowWhileIdle`) pour éviter la permission d'alarme exacte.
- Droits des textes/traductions/audio à confirmer.
- Accessibilité (TalkBack, contentDescription), règles Google Play pour les enfants, politique de confidentialité.
- Board des écrans : `docs/ecrans.md`.
