# Réponses — Séance 1 (atelier 1.4)

## Q1. Quelle balise du manifeste indique l'écran lancé au démarrage de l'application ?

C'est la balise `<intent-filter>` placée dans l'`<activity>` de `MainActivity`. Elle contient :

```xml
<action android:name="android.intent.action.MAIN" />
<category android:name="android.intent.category.LAUNCHER" />
```

- `action.MAIN` indique que cette activité est le point d'entrée principal de l'application.
- `category.LAUNCHER` indique qu'elle doit apparaître dans le lanceur d'applications (l'icône de l'écran d'accueil du téléphone).

L'activité qui porte ce filtre est celle qui s'ouvre quand l'utilisateur touche l'icône. L'attribut `android:exported="true"` est obligatoire pour qu'elle puisse être lancée depuis l'extérieur de l'application.

## Q2. Valeurs de `minSdk`, `targetSdk` et `compileSdk` et leur signification

Dans `app/build.gradle.kts` :

| Propriété | Valeur | Signification |
|---|---|---|
| `minSdk` | 24 (Android 7.0) | Version **minimale** d'Android sur laquelle l'application peut être installée. Les appareils plus anciens ne peuvent pas l'installer. |
| `targetSdk` | 37 | Version d'Android pour laquelle l'application a été **conçue et testée**. Le système applique les comportements de cette version (permissions, restrictions, affichage bord à bord…). |
| `compileSdk` | 37 | Version du SDK Android **utilisée pour compiler** le code. Elle détermine les API accessibles dans le code. Elle doit être supérieure ou égale à `targetSdk`. |

## Q3. Que contient le dossier `res/mipmap-*` et pourquoi existe-t-il plusieurs versions ?

Les dossiers `mipmap-*` contiennent l'**icône de lancement** de l'application (`ic_launcher` et sa version ronde `ic_launcher_round`).

Il existe plusieurs versions parce que les écrans Android ont des **densités de pixels** différentes. Chaque dossier contient la même icône à une résolution adaptée :

| Dossier | Densité |
|---|---|
| `mipmap-mdpi` | ~160 dpi (référence ×1) |
| `mipmap-hdpi` | ~240 dpi (×1,5) |
| `mipmap-xhdpi` | ~320 dpi (×2) |
| `mipmap-xxhdpi` | ~480 dpi (×3) |
| `mipmap-xxxhdpi` | ~640 dpi (×4) |
| `mipmap-anydpi-v26` | Icône **adaptative** vectorielle (XML) pour Android 8.0 (API 26) et plus : premier plan + arrière-plan, quelle que soit la densité |

Android choisit automatiquement le dossier qui correspond à l'écran de l'appareil. L'icône reste ainsi nette sans être inutilement lourde.

# Réponses — Séance 3 (atelier 3.1)

## Q1. Callbacks du cycle de vie de `MainActivity` observés dans Logcat (filtre `tag:MovieFinder`)

| Action | Callbacks observés |
|---|---|
| Lancement de l'application | `onCreate` → `onStart` → `onResume` |
| Bouton Home | `onPause` → `onStop` |
| Retour à l'application depuis les applications récentes | `onStart` → `onResume` (pas de `onCreate` : l'activité existait encore) |
| Bouton Retour | `onPause` → `onStop` (pas de `onDestroy` : depuis Android 12, l'activité racine passe en arrière-plan au lieu d'être détruite) |
| **Rotation de l'écran** | `onPause` → `onStop` → `onDestroy` → `onCreate` → `onStart` → `onResume` |

À la rotation, l'activité est **détruite puis recréée** : ses champs sont perdus et, sans ViewModel, la liste filtrée revenait à l'état initial. Depuis l'atelier 3.2, la liste est conservée dans `MoviesViewModel`, qui survit à la recréation de l'activité.

# Réponses — Séance 5 (atelier 5.3)

## Q1. Tableau de robustesse : scénarios d'échec

| Scénario | Comportement attendu | Constaté |
|---|---|---|
| Mode avion, puis recherche | Message clair, pas de plantage | OK : « Connexion impossible. Vérifiez votre réseau. », pas de plantage |
| Clé API volontairement fausse | Message « Clé API invalide... » | OK : « Clé API invalide ou non activée », pas de plantage |
| Titre introuvable (zzzzzz) | Message « Movie not found! » ou équivalent | OK : « Movie not found! » |
| Film sans affiche (N/A) | Image par défaut affichée | OK : image par défaut affichée |
| Rotation pendant le chargement | Pas de plantage ; état cohérent | OK : pas de plantage ; résultats affichés en 2 colonnes après rotation |
| Détail d'un film aux champs N/A | « Non renseigné » affiché | OK : couvert par le test unitaire `valueOrDefault_na_returnsDefault` (`MovieFormatter.valueOrDefault("N/A")` renvoie « Non renseigné ») |
| Application relancée hors ligne | Favoris toujours accessibles | OK : la liste des favoris s'affiche en mode avion |

## Q2. Défauts corrigés

1. **Le détail était perdu à la rotation.** `DetailActivity` appelait l'API directement dans `onCreate` : à chaque rotation, l'écran redevenait vide puis une nouvelle requête partait. Le chargement passe maintenant par `viewmodel/DetailViewModel`, qui survit à la recréation de l'activité : le film reste affiché sans nouvel appel réseau. Le message d'erreur est affiché dans l'écran (`tvDetailError`) au lieu d'un `Toast`, il reste donc visible après une rotation. **Vérifié sur l'émulateur :** après rotation, le détail est conservé.
2. **Le détail d'un favori était vide hors connexion.** Depuis l'écran Favoris en mode avion, le détail n'affichait qu'un `Toast` « Connexion impossible » alors que le film complet (genre, réalisateur, résumé…) est enregistré dans Room. Si l'appel réseau échoue, `DetailViewModel` lit maintenant la copie locale (`FavoriteDao.findById`, exécutée sur `AppDatabase.IO`) ; l'erreur n'est affichée que si le film n'est pas un favori. **Vérifié sur l'émulateur :** en mode avion, le détail d'un favori affiche toutes ses informations depuis Room.
3. **La touche « Rechercher » du clavier ne faisait rien.** Le champ déclare `imeOptions="actionSearch"`, mais aucun écouteur ne lançait la recherche : il fallait toucher le bouton. `MainActivity` écoute maintenant l'action du clavier (`setOnEditorActionListener`, `IME_ACTION_SEARCH` ou touche Entrée) et appelle la même méthode que le bouton, contrôle du champ vide compris. **Vérifié sur l'émulateur :** la touche Entrée du clavier lance la recherche.
4. **Boutons actifs alors que le détail n'était pas chargé.** Hors ligne, sur un film non favori, « Ajouter aux favoris » restait affiché sans rien faire au clic et « Partager » aurait envoyé « Je te conseille : null ». `DetailActivity` désactive maintenant ces deux boutons tant que le film n'est pas chargé ; le retrait d'un favori reste toujours possible. **Vérifié sur l'émulateur :** hors ligne, sur un film non favori, les boutons Favori et Partager sont grisés et le message « Connexion impossible » s'affiche.

Petite correction associée : `MovieAdapter` utilise aussi `MovieFormatter.hasPoster` pour décider d'afficher l'image par défaut (même règle que l'écran de détail ; une adresse vide n'est plus envoyée à Glide).

# Réponses — Séance 5 (atelier 5.4)

## Q1. Permissions et sécurité

| Sujet | À vérifier dans MovieFinder |
|---|---|
| Permission INTERNET | Déclarée dans `AndroidManifest.xml` (`android.permission.INTERNET`). C'est une permission « normale » : accordée à l'installation, sans fenêtre de demande. Aucune autre permission n'est nécessaire. |
| Permissions dangereuses | Aucune. Caméra, localisation, contacts… exigent une demande à l'exécution ; MovieFinder n'en utilise aucune : c'est la meilleure situation. |
| HTTPS | L'API est appelée en `https://` (`baseUrl("https://www.omdbapi.com/")` dans `ApiClient`), les affiches aussi (`https://m.media-amazon.com/...`) : le trafic est chiffré. Android bloque le HTTP en clair par défaut et le manifeste ne l'autorise pas (pas de `usesCleartextTraffic`). |
| Clé API | Hors de Git : stockée dans `local.properties` (ignoré par `.gitignore`) et injectée dans `BuildConfig.OMDB_API_KEY` à la compilation. Vérifié : la clé n'apparaît dans aucun fichier suivi ni dans l'historique (`git log -p`). Elle reste extractible de l'APK : ne jamais publier une clé payante dans une application. |
| Données locales | La base Room (`moviefinder.db`) est privée à l'application (dossier interne, inaccessible aux autres applications). Elle ne contient que des favoris (titre, année, affiche, résumé…) : aucune donnée sensible. |
