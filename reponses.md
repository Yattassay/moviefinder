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
