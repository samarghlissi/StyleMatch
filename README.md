# StyleMatch

Application Android (Kotlin, Jetpack Compose) qui numérise votre garde-robe et propose chaque jour
des tenues **complètes, variées et adaptées** à la météo, à l'occasion et à l'harmonie des couleurs.

## Fonctionnalités
- **Garde-robe** : ajout d'un vêtement avec photo (galerie ou appareil photo), nom, catégorie, couleur,
  chaleur (léger / moyen / chaud) et occasion. Suppression possible.
- **Catégories** : haut, bas, short, jupe, robe, chaussures, veste, sac à main, hijab.
- **Météo en direct** (Open-Meteo) avec position GPS en option.
- **Tenues recommandées** selon l'occasion (Casual, Travail, Sport, Soirée).
- **J'aime / Bof** : le moteur apprend vos goûts.
- **Calendrier** : planifier ou annuler une tenue par jour, lecture de l'agenda du téléphone.
- **Notification du matin** (8 h) avec la tenue du jour.
- Données **100 % locales** (Room) : pas de compte, pas de serveur, pas de cloud.

## Lancer le projet
1. Android Studio (Koala ou plus récent) > **File > Open** > choisir le dossier `StyleMatch`.
2. Attendre le **Gradle Sync** (connexion Internet requise la première fois).
3. Créer un émulateur (API 26 ou plus) puis cliquer sur **Run** ▶.
4. Dans **Garde-robe**, ajouter vos vêtements ou charger les vêtements de démonstration.
5. Tests : clic droit sur `OutfitRecommenderTest` > **Run**.

> Si vous aviez installé une ancienne version, désinstallez l'application de l'émulateur
> (le schéma de la base de données a changé).

## Règles de recommandation
Une tenue = **(haut + bas / jupe / short) ou robe** + chaussures + veste selon la météo + sac et hijab s'ils existent.

| Température | Veste | Bas autorisés |
|---|---|---|
| Moins de 14 °C ou pluie | **Obligatoire** (si vous en avez une) | Pantalon, jupe, robe ; pas de short |
| 14 à 22 °C | **Facultative** : tenues avec et sans veste | Pantalon, jupe, robe ; short seulement à partir de 20 °C |
| Plus de 22 °C | Aucune (sauf pluie) | Tous ; shorts, robes et jupes favorisés dès 24 °C |

**Score d'une tenue** = adéquation météo + harmonie des couleurs − pénalité d'occasion + goûts appris + petit aléa du jour.
- **Couleurs** : toutes les pièces sont comparées entre elles. Les neutres (noir, blanc, gris, beige, argent, doré) vont avec tout ; les paires qui jurent et plus de 2 couleurs vives sont pénalisées.
- **Occasion** : seules les pièces de l'occasion choisie sont utilisées. Une pièce « Casual » peut dépanner pour Travail et Soirée (petite pénalité). Sport reste strict.
- **Variété** : au plus 2 tenues avec la même base (haut + bas + chaussures), pénalité pour les pièces déjà proposées, et bonus pour montrer chaque type (pantalon, jupe, robe, short).

> Pour obtenir plus de tenues différentes, ajoutez plusieurs hauts, plusieurs bas et plusieurs paires de chaussures **pour la même occasion**.

## Architecture (MVVM)
```
app/src/main/java/com/example/stylematch/
├── data/     Room (ClothingItem, PlannedOutfit, ItemPreference, DAO, AppDatabase),
│             Retrofit (WeatherApi), LocationHelper, CalendarReader, ImageStorage, MorningWorker
├── domain/   OutfitRecommender (algorithme), AgendaOccasion (agenda -> occasion)
└── ui/       StyleViewModel + écrans Compose (garde-robe, ajout, tenues, calendrier, réglages)
```
Flux : Room → `Flow` → `StateFlow` du ViewModel → écrans Compose. L'algorithme est dans `domain/`,
sans dépendance Android, donc testable rapidement.

## Fonctions avancées
| Fonction | Où la trouver | Permission |
|---|---|---|
| Appareil photo | Garde-robe > + > « Prendre une photo » | aucune |
| Position GPS | Tenues > icône 📍 | localisation |
| Notification du matin (8 h) | Réglages > interrupteur | notifications (Android 13+) |
| Agenda | Calendrier > « Lire mon agenda » (réunion = Travail, yoga = Sport, mariage = Soirée…) | agenda |
| J'aime / Bof | Tenues > 👍 / 👎 | aucune |

## Tester dans l'émulateur
- **GPS** : `...` (Extended controls) > **Location** > choisir un point > Send.
- **Agenda** : ouvrir l'application Calendrier de l'émulateur et créer un événement (ex. « Réunion »).
- **Caméra** : l'émulateur propose une caméra virtuelle.
- **Météo** : sans internet, l'application reste utilisable (20 °C par défaut).

## Tests
`OutfitRecommenderTest` : 27 tests unitaires (météo, veste obligatoire / facultative, shorts, robes, jupes,
couleurs, variété des tenues, occasion, agenda, goûts appris).

## Technologies
Kotlin · Jetpack Compose (Material 3) · Room + KSP · Retrofit + Gson · WorkManager · Coil · Open-Meteo.

## Limites et perspectives
- Règles de couleurs définies à la main.
- Une seule position météo à la fois (pas de prévisions sur plusieurs jours).
- Pistes : prévisions de la semaine, historique des tenues portées, détection automatique de la couleur depuis la photo, modification d'un vêtement, mode sombre.
