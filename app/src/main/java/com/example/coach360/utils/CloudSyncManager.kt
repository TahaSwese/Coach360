package com.example.coach360.utils

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.example.coach360.data.body.FavoriteExerciseEntity
import com.example.coach360.data.chef.ChefArchiveEntity
import com.example.coach360.data.food.FoodEntity
import com.example.coach360.data.food.FoodLogEntry
import com.example.coach360.data.gallery.ProgressPhotoEntity
import com.example.coach360.data.weightlog.DailyLogEntity
import com.example.coach360.database.AppDatabase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

object CloudSyncManager {

    @SuppressLint("StaticFieldLeak")
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun syncAll(context: Context, userStore: UserStore) {
        val uid = auth.currentUser?.uid ?: return
        val db = AppDatabase.getDatabase(context)

        withContext(Dispatchers.IO) {
            try {
                // Run all 7 sync tasks IN PARALLEL to save massive amounts of time
                val jobs = listOf(
                    launch {
                        val userData = userStore.userFlow.first()
                        val userUpdates = mapOf(
                            "consumedCalories" to userData.consumedCalories,
                            "consumedProtein" to userData.consumedProtein,
                            "consumedCarbs" to userData.consumedCarbs,
                            "consumedFats" to userData.consumedFats
                        )
                        firestore.collection("Users").document(uid).set(userUpdates, SetOptions.merge()).await()
                    },
                    launch {
                        val foodBatch = firestore.batch()

                        val favFoods = db.foodDao().getFavoriteFoods().first()
                        val customFoods = db.foodDao().getCustomFoods()
                        val allFoodsToSync = (favFoods + customFoods).distinctBy { it.name }

                        if (allFoodsToSync.isNotEmpty()) {
                            allFoodsToSync.forEach { food ->
                                val safeId = food.name.replace("/", "_")
                                val ref = firestore.collection("Users").document(uid).collection("SavedFoods").document(safeId)
                                val cloudMap = hashMapOf(
                                    "name" to food.name, "calories" to food.calories, "protein" to food.protein,
                                    "carbs" to food.carbs, "fat" to food.fat, "servingUnit" to food.servingUnit,
                                    "unitWeight" to food.unitWeight, "unitType" to food.unitType,
                                    "isFavorite" to food.isFavorite, "isCustom" to food.isCustom
                                )
                                foodBatch.set(ref, cloudMap, SetOptions.merge())
                            }
                        }
                        foodBatch.commit().await()
                    },
                    launch {
                        val exerciseBatch = firestore.batch()

                        val favExercises = db.favoriteExerciseDao().getAllFavorites().first()
                        if (favExercises.isNotEmpty()) {
                            favExercises.forEach { exercise ->
                                val safeId = exercise.name.replace("/", "_")
                                val ref = firestore.collection("Users").document(uid).collection("FavoriteExercises").document(safeId)
                                exerciseBatch.set(ref, exercise, SetOptions.merge())
                            }
                        }
                        exerciseBatch.commit().await()
                    },
                    launch {
                        val dailyLogs = db.dailyLogDao().getAllLogs()
                        if (dailyLogs.isNotEmpty()) {
                            val dailyBatch = firestore.batch()
                            dailyLogs.forEach { log ->
                                val ref = firestore.collection("Users").document(uid).collection("DailyLogs").document(log.date)
                                dailyBatch.set(ref, log, SetOptions.merge())
                            }
                            dailyBatch.commit().await()
                        }
                    },
                    launch {
                        val foodLogBatch = firestore.batch()

                        val foodLogs = db.foodDao().getAllFoodLogs()
                        if (foodLogs.isNotEmpty()) {
                            foodLogs.forEach { log ->
                                val safeId = "${log.date}_${log.id}"
                                val ref = firestore.collection("Users").document(uid).collection("FoodLogs").document(safeId)
                                foodLogBatch.set(ref, log, SetOptions.merge())
                            }
                        }
                        foodLogBatch.commit().await()
                    },
                    launch {
                        val archiveBatch = firestore.batch()

                        val archives = db.chefArchiveDao().getAllArchives().first()
                        if (archives.isNotEmpty()) {
                            archives.forEach { arch ->
                                val safeId = "archive_${arch.id}"
                                val ref = firestore.collection("Users").document(uid).collection("ChefArchives").document(safeId)
                                archiveBatch.set(ref, hashMapOf("content" to arch.content, "dateSaved" to arch.dateSaved), SetOptions.merge())
                            }
                        }
                        archiveBatch.commit().await()
                    },
                    launch {
                        val photoBatch = firestore.batch()

                        val photos = db.galleryDao().getUserPhotos(uid).first()
                        if (photos.isNotEmpty()) {
                            photos.forEach { photo ->
                                val file = File(photo.filePath)
                                if (file.exists()) {
                                    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                                    if (bitmap != null) {
                                        val baos = ByteArrayOutputStream()
                                        bitmap.compress(Bitmap.CompressFormat.JPEG, 40, baos)
                                        val base64Image = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)

                                        val cloudPhotoData = hashMapOf(
                                            "dateAdded" to photo.dateAdded, "timestamp" to photo.timestamp,
                                            "note" to photo.note, "imageData" to base64Image
                                        )
                                        val safeId = "photo_${photo.timestamp}_${photo.id}"
                                        val ref = firestore.collection("Users").document(uid).collection("ProgressPhotos").document(safeId)
                                        photoBatch.set(ref, cloudPhotoData, SetOptions.merge())
                                    }
                                }
                            }
                        }
                        photoBatch.commit().await()
                    }
                )
                jobs.joinAll() // Wait for all parallel tasks to finish together
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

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
                sqlDb.execSQL("DELETE FROM progress_photos") // Prevents Gallery duplicates

                // 3. FETCH EVERYTHING CONCURRENTLY (Lightning fast!)
                val foodsDef = async { firestore.collection("Users").document(uid).collection("SavedFoods").get().await() }
                val execsDef = async { firestore.collection("Users").document(uid).collection("FavoriteExercises").get().await() }
                val dailyDef = async { firestore.collection("Users").document(uid).collection("DailyLogs").get().await() }
                val foodLogDef = async { firestore.collection("Users").document(uid).collection("FoodLogs").get().await() }
                val chefDef = async { firestore.collection("Users").document(uid).collection("ChefArchives").get().await() }
                val photosDef = async { firestore.collection("Users").document(uid).collection("ProgressPhotos").get().await() }

                val foodsSnapshot = foodsDef.await()
                val exercisesSnapshot = execsDef.await()
                val dailySnapshot = dailyDef.await()
                val foodLogSnapshot = foodLogDef.await()
                val chefSnap = chefDef.await()
                val photosSnapshot = photosDef.await()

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
                    val base64Image = doc.getString("imageData") ?: ""
                    val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    val dateAdded = doc.getString("dateAdded") ?: ""
                    val note = doc.getString("note") ?: ""

                    if (base64Image.isNotEmpty()) {
                        val imageBytes = Base64.decode(base64Image, Base64.NO_WRAP)
                        val newFile = File(context.filesDir, "BODY_SYNC_${doc.id}.jpg")

                        // Save image physically ONLY if it doesn't already exist locally
                        if (!newFile.exists()) {
                            FileOutputStream(newFile).use { it.write(imageBytes) }
                        }

                        // ALWAYS insert into the DB because we wiped the local table earlier!
                        db.galleryDao().insertPhoto(ProgressPhotoEntity(0, newFile.absolutePath, dateAdded, timestamp, note, uid))
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}