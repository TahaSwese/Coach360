package com.example.coach360.utils.app

import android.annotation.SuppressLint
import android.content.Context
import com.example.coach360.data.body.FavoriteExerciseEntity
import com.example.coach360.data.chef.ChefArchiveEntity
import com.example.coach360.data.food.FoodEntity
import com.example.coach360.data.food.FoodLogEntry
import com.example.coach360.data.gallery.ProgressPhotoEntity
import com.example.coach360.data.weightlog.DailyLogEntity
import com.example.coach360.database.AppDatabase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@Suppress("unused")
object CloudSyncManager {

    @SuppressLint("StaticFieldLeak")
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun restoreAll(context: Context, userStore: UserStore) {
        val uid = auth.currentUser?.uid ?: return
        val db = AppDatabase.getDatabase(context)

        withContext(Dispatchers.IO) {
            try {
                // 1. Wait for the background JSON parsing to finish before restoring Cloud Foods!
                val initialCount = db.foodDao().getFoodCount()
                if (initialCount == 0) {
                    var retries = 0
                    while (db.foodDao().getFoodCount() == 0 && retries < 15) {
                        delay(100)
                        retries++
                    }
                }

                // 2. WIPE LOCAL DYNAMIC TABLES FIRST TO PREVENT DUPLICATES
                val sqlDb = db.openHelper.writableDatabase
                sqlDb.execSQL("DELETE FROM food_logs")
                sqlDb.execSQL("DELETE FROM chef_archives")
                sqlDb.execSQL("DELETE FROM favorite_exercises")
                sqlDb.execSQL("UPDATE foods SET isFavorite = 0")
                sqlDb.execSQL("DELETE FROM foods WHERE isCustom = 1")
                sqlDb.execSQL("DELETE FROM progress_photos")
                sqlDb.execSQL("DELETE FROM inbody_records")

                // 3. FETCH EVERYTHING CONCURRENTLY (Lightning fast!)
                val foodsDef =   async { firestore.collection("Users").document(uid).collection("SavedFoods").get().await() }
                val execsDef =   async { firestore.collection("Users").document(uid).collection("FavoriteExercises").get().await() }
                val dailyDef =   async { firestore.collection("Users").document(uid).collection("DailyLogs").get().await() }
                val foodLogDef = async { firestore.collection("Users").document(uid).collection("FoodLogs").get().await() }
                val chefDef =    async { firestore.collection("Users").document(uid).collection("ChefArchives").get().await() }
                val photosDef =  async { firestore.collection("Users").document(uid).collection("ProgressPhotos").get().await() }
                val inbodyDef =  async { firestore.collection("Users").document(uid).collection("InBodyRecords").get().await() }

                val foodsSnapshot = foodsDef.await()
                val exercisesSnapshot = execsDef.await()
                val dailySnapshot = dailyDef.await()
                val foodLogSnapshot = foodLogDef.await()
                val chefSnap = chefDef.await()
                val photosSnapshot = photosDef.await()
                val inbodySnapshot = inbodyDef.await()

                // 4. RESTORE FOODS (Hyper-Optimized In-Memory Search)
                // Fetch all local foods exactly ONCE (Takes ~5 milliseconds) instead of searching the DB 100 times.
                val allLocalFoods = db.foodDao().getAllFoodsLimit(5000).first()

                foodsSnapshot.documents.forEach { doc ->
                    val name = doc.getString("name") ?: ""
                    val cals = doc.getDouble("calories") ?: 0.0
                    val prot = doc.getDouble("protein") ?: 0.0
                    val carbs = doc.getDouble("carbs") ?: 0.0
                    val fat = doc.getDouble("fat") ?: 0.0
                    val serving = doc.getString("servingUnit") ?: "100g"
                    val weight = doc.getDouble("unitWeight")
                    val uType = doc.getString("unitType") ?: "piece"
                    // Check both old and new Firebase variable names
                    val isFav = doc.getBoolean("isFavorite") ?: doc.getBoolean("favorite") ?: false
                    val isCust = doc.getBoolean("isCustom") ?: doc.getBoolean("custom") ?: false

                    if (name.isNotEmpty()) {
                        val exactMatch = allLocalFoods.find { it.name.equals(name, ignoreCase = true) }
                        if (exactMatch != null && !isCust) {
                            db.foodDao().updateFavorite(exactMatch.id, isFav)
                        } else if (exactMatch == null) {
                            db.foodDao().insertFood(FoodEntity(0, name, cals, prot, carbs, fat, serving, weight, uType, isFav, isCust))
                        }
                    }
                }

                // 5. RESTORE FAVORITE EXERCISES
                exercisesSnapshot.documents.forEach { doc ->
                    val name = doc.getString("name") ?: ""
                    val desc = doc.getString("description") ?: ""
                    val imageRes = doc.getLong("imageRes")?.toInt()

                    if (name.isNotEmpty()) {
                        db.favoriteExerciseDao().insertFavorite(FavoriteExerciseEntity(name, desc, imageRes))
                    }
                }

                // 6. RESTORE DAILY LOGS (Weight/Macros history)
                dailySnapshot.documents.forEach { doc ->
                    val date = doc.getString("date") ?: doc.id
                    val weight = doc.getDouble("weight") ?: 0.0
                    val cals = doc.getLong("calories")?.toInt() ?: 0
                    val prot = doc.getDouble("protein") ?: 0.0
                    val carbs = doc.getDouble("carbs") ?: 0.0
                    val fats = doc.getDouble("fats") ?: 0.0
                    db.dailyLogDao().insertLog(DailyLogEntity(date, weight, cals, prot, carbs, fats))
                }

                // 7. RESTORE FOOD LOGS (Reports History)
                foodLogSnapshot.documents.forEach { doc ->
                    val date = doc.getString("date") ?: ""
                    val foodName = doc.getString("foodName") ?: ""
                    val cals = doc.getLong("calories")?.toInt() ?: 0
                    val prot = doc.getDouble("protein") ?: 0.0
                    val carbs = doc.getDouble("carbs") ?: 0.0
                    val fat = doc.getDouble("fat") ?: 0.0
                    val amount = doc.getDouble("amount") ?: 0.0
                    val uType = doc.getString("unitType") ?: ""

                    if (date.isNotEmpty() && foodName.isNotEmpty()) {
                        db.foodDao().insertFoodLog(FoodLogEntry(0, date, foodName, cals, prot, carbs, fat, amount, uType))
                    }
                }

                // 8. RESTORE CHEF ARCHIVES (Saved Recipes)
                chefSnap.documents.forEach { doc ->
                    val content = doc.getString("content") ?: ""
                    val dateSaved = doc.getString("dateSaved") ?: ""
                    if (content.isNotEmpty()) {
                        db.chefArchiveDao().insert(ChefArchiveEntity(0, content, dateSaved))
                    }
                }

                    // 9. RESTORE GALLERY PROGRESS PHOTOS
                photosSnapshot.documents.forEach { doc ->
                    val imageUrl = doc.getString("imageUrl") ?: ""
                    val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    val dateAdded = doc.getString("dateAdded") ?: ""
                    val note = doc.getString("note") ?: ""

                    // If it has a Cloudinary URL, save it straight to the local database!
                    if (imageUrl.isNotEmpty()) {
                        db.galleryDao().insertPhoto(
                            ProgressPhotoEntity(
                                id = 0,
                                filePath = imageUrl,
                                dateAdded = dateAdded,
                                timestamp = timestamp,
                                note = note,
                                userId = uid
                            )
                        )
                    }
                }

                // 10. RESTORE INBODY RECORDS
                inbodySnapshot.documents.forEach { doc ->
                    val imageUrl = doc.getString("imageUrl") ?: ""
                    val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    val dateAdded = doc.getString("dateAdded") ?: ""

                    if (imageUrl.isNotEmpty()) {
                        db.inBodyDao().insertRecord(
                            com.example.coach360.data.body.InBodyEntity(
                                id = 0,
                                filePath = imageUrl,
                                dateAdded = dateAdded,
                                timestamp = timestamp,
                                userId = uid
                            )
                        )
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}