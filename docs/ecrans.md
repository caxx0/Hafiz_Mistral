# Hafiz — board des écrans

Navigation basse (Accueil, Sourates, Progrès, Famille, Réglages) sur les écrans principaux. Thème et langue appliqués depuis le profil actif.

1. **Onboarding** (3 écrans) : langue → guide → prénom. `OnboardingScreen`.
2. **Profils** : liste, création (prénom/guide/PIN), saisie du PIN. `ProfilesScreen`.
3. **Accueil** : salutation, mascotte, carte objectif (barre + choix 5/10/20), stats, défis avec progression, coffre à points, actions rapides. `HomeScreen`.
4. **Sourates / Juz'** : 114 sourates ou 30 juz'. `SurahListScreen`.
5. **Lecture** : versets (taille 85–140 %), traduction/phonétique, marque-pages, boutons Écouter / Mémoriser / Enregistrer / Boucle / Oreille. `ReaderScreen`.
6. **Écoute** : lecteur verset par verset, vitesses, récitateurs, téléchargement hors connexion, notification. `PlayerScreen` + `AudioPlayerService`.
7. **Mémorisation** : longueur de séance, étapes guidées, auto-évaluation, confettis en fin. `MemorizationScreen`.
8. **Enregistrement vocal** : enregistrer / réécouter / effacer (fichier effacé à la fermeture). `RecorderScreen`.
9. **Répétition en boucle** : passage (départ + nombre de versets ≤ 20), répétitions, arrêt auto par durée. `LoopScreen`.
10. **Exercice à l'oreille** : écouter un verset, choisir le suivant, score. `EarScreen`.
11. **Progrès** : stats, badges, **jardin Jannah animé**. `ProgressScreen` + `JannahGarden`.
12. **Famille** : objectif semaine, résumé parents (barrière de calcul), suppression. `FamilyScreen`.
13. **Réglages** : 10 thèmes, rappel quotidien (heure + permission), export/import sauvegarde, sources. `SettingsScreen`.

Systèmes annexes : `ReminderScheduler`/`ReminderReceiver` (rappel planifié), `ReminderWidgetProvider` et `ProgressWidgetProvider` (2 widgets redimensionnables).
