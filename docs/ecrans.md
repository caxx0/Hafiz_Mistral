# Hafiz — board des écrans

1. **Onboarding** (3 écrans sans défilement) : choix de la langue → choix du guide (mascotte fille/garçon) → prénom. `OnboardingScreen`.
2. **Profils** : liste des profils (8 max), création avec prénom/guide/code PIN facultatif, saisie du PIN. `ProfilesScreen`.
3. **Accueil** : salutation, mascotte animée, points, série de jours, objectif quotidien, défis du jour, accès aux fonctions. `HomeScreen`.
4. **Sourates / Juz'** : liste des 114 sourates ou des 30 juz'. `SurahListScreen`.
5. **Lecture** : versets arabes (taille 85–140 %), traduction et phonétique activables, marque-page par verset, boutons Écouter/Mémoriser. `ReaderScreen`.
6. **Écoute** : lecteur verset par verset, play/pause, précédent/suivant, vitesses 0,75×/1×/1,25×, choix du récitateur, téléchargement/suppression hors connexion, notification en arrière-plan. `PlayerScreen` + `AudioPlayerService`.
7. **Mémorisation** : choix de la longueur de séance, étapes écouter, mots cachés, verset suivant, ordre des mots, récitation, auto-évaluation, écran de fin avec mascotte célébrante. `MemorizationScreen`.
8. **Progrès** : niveau, points, série, badges, jardin Jannah (rivière, arbres, fleurs, papillons) qui grandit. `ProgressScreen`.
9. **Famille** : objectif de la semaine, points par profil, barrière parentale (calcul), résumé parents, suppression de profil. `FamilyScreen`.
10. **Réglages** : 10 thèmes, rappel quotidien, export/import de sauvegarde, sources et crédits. `SettingsScreen`.

Navigation : `MainActivity` (NavHost Compose). Thème et langue appliqués depuis le profil actif.
