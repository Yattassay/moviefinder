# 5.5 : protéger les modèles lus par Gson et Room
# (R8 renomme les champs, ce qui casserait le décodage JSON)
-keep class ml.univ.moviefinder.model.** { *; }
-keepattributes Signature
-keepattributes *Annotation*

# 5.5 : Room instancie AppDatabase_Impl par réflexion (constructeur sans argument) :
# sans cette règle, R8 le supprime et l'ouverture de la base plante en release
-keep class * extends androidx.room.RoomDatabase { <init>(); }
