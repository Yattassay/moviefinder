# MovieFinder

Application Android (Java) de recherche de films, réalisée dans le cadre du module de développement mobile Android. Elle interroge l'API [OMDb](https://www.omdbapi.com/) pour rechercher des films par titre, affiche leur fiche détaillée et permet d'enregistrer des favoris consultables hors connexion.

![Recherche « batman » dans MovieFinder](docs/capture-seance-5.png)

## Fonctionnalités

- **Recherche par titre** via l'API OMDb, avec affiches chargées par Glide (image par défaut si le film n'en a pas).
- **États de l'écran gérés** : roue de chargement, champ vide refusé, message d'erreur clair (« Connexion impossible », « Movie not found! », « Clé API invalide… »).
- **Fiche détaillée** : affiche, genre, réalisateur, durée, note IMDb et résumé ; « Non renseigné » à la place des valeurs absentes (`N/A`).
- **Favoris** stockés dans une base locale Room : ajout et retrait depuis la fiche, liste dédiée accessible depuis le menu, **disponible hors connexion** (y compris la fiche détaillée d'un favori).
- **Partage** d'un film vers une autre application (Intent implicite).
- **Rotation** prise en charge : la liste et la fiche détaillée sont conservées dans des ViewModel.
- Interface en **français** et en **anglais**, thème clair et sombre, affichage en 2 colonnes en paysage.

## Configuration de la clé OMDb

L'application a besoin d'une clé personnelle (gratuite) pour l'API OMDb. La clé **n'est pas dans le dépôt**.

1. Demander une clé sur <https://www.omdbapi.com/apikey.aspx> (offre *FREE*, 1 000 requêtes par jour) et l'**activer** avec le lien reçu par e-mail.
2. Ouvrir le fichier `local.properties` à la racine du projet (il est ignoré par Git) et ajouter la ligne :

   ```properties
   OMDB_API_KEY=votre_cle
   ```

3. Synchroniser Gradle (*Sync Now*). La clé est injectée à la compilation dans `BuildConfig.OMDB_API_KEY`.

> La clé reste extractible d'un APK : ne jamais utiliser une clé payante dans une application publiée.

## Compiler, tester, lancer

| Action | Commande |
|---|---|
| Compiler (debug) | `./gradlew assembleDebug` |
| Installer sur l'émulateur ou un appareil | `./gradlew installDebug` |
| Tests unitaires (JVM) | `./gradlew test` |
| Tests d'interface Espresso (émulateur requis, animations désactivées) | `./gradlew connectedAndroidTest` |
| Version release minifiée par R8 (à signer ensuite) | `./gradlew assembleRelease` |

Prérequis : Android Studio récent (AGP 9), JDK 17 ou plus, appareil Android 7.0 (API 24) ou plus.

## Architecture

1. **Interface** : `MainActivity` (recherche), `DetailActivity` (fiche), `FavoritesActivity` (favoris), avec ViewBinding et un `RecyclerView` alimenté par `MovieAdapter`.
2. **ViewModel** : `MoviesViewModel` et `DetailViewModel` exposent les données, le chargement et l'erreur en `LiveData` ; ils survivent à la rotation.
3. **Repository** : `MovieRepository` isole l'accès au réseau ; le ViewModel ne connaît pas Retrofit.
4. **Réseau** : Retrofit + Gson (`OmdbApi`, `ApiClient`) vers `https://www.omdbapi.com/` ; `Movie` et `SearchResponse` décrivent le JSON.
5. **Stockage local** : Room (`AppDatabase`, `FavoriteDao`) ; `Movie` est aussi l'entité de la table `favorites`.

## Tests

- **Tests unitaires** : `MovieFormatterTest` (valeurs absentes, affiche) et `SearchResponseParsingTest` (correspondance entre le JSON OMDb et le modèle).
- **Tests d'interface** : `MainActivityTest` (Espresso) vérifie la saisie et le clic sur le bouton de recherche, sans dépendre du réseau.

## Limites connues

- Seule la **première page** de résultats est chargée (10 films au plus par recherche).
- La clé API, embarquée dans l'APK, peut en être extraite ; une vraie application passerait par un serveur intermédiaire.
- « Non renseigné » est écrit en dur dans `MovieFormatter` : il n'est pas traduit en anglais.
- Hors favoris, la fiche détaillée nécessite une connexion ; les affiches des favoris ne s'affichent hors ligne que si Glide les a en cache.
- La base Room n'a pas de migration : modifier les champs de `Movie` impose de désinstaller l'application.
- Les tests d'interface ne vérifient pas l'affichage des résultats (il faudrait remplacer le repository par une fausse implémentation).
