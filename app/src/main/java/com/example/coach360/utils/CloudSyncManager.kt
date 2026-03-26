package com.example.coach360.utils

import android.content.Context
import com.example.coach360.data.body.FavoriteExerciseEntity
import com.example.coach360.data.chef.ChefArchiveEntity
import com.example.coach360.data.food.FoodEntity
import com.example.coach360.data.food.FoodLogEntry
import com.example.coach360.data.weightlog.DailyLogEntity
import com.example.coach360.database.AppDatabase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object CloudSyncManager {

    suspend fun syncAll(context: Context, userStore: UserStore) = withContext(Dispatchers.IO) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@withContext
        val db = AppDatabase.getDatabase(context)
        val firestore = FirebaseFirestore.getInstance()
        val syncRef = firestore.collection("Users").document(uid).collection("SyncedData").document("Backup")

        try {
            val logs = db.dailyLogDao().getAllLogs()
            val favoriteFoods = db.foodDao().getFavoriteFoods().firstOrNull() ?: emptyList()
            val foodLogs = db.foodDao().getAllFoodLogs()
            val favoriteExercises = db.favoriteExerciseDao().getAllFavorites().firstOrNull() ?: emptyList()
            val chefArchives = db.chefArchiveDao().getAllArchives().firstOrNull() ?: emptyList()
            val customFoods = db.foodDao().getCustomFoods()

            // Backup the live dashboard stats too!
            val liveStats = userStore.userFlow.firstOrNull() ?: UserData()

            val syncData = hashMapOf(
                "lastSync" to System.currentTimeMillis(),
                "dailyLogs" to logs,
                "favoriteFoods" to favoriteFoods,
                "foodLogs" to foodLogs,
                "favoriteExercises" to favoriteExercises,
                "chefArchives" to chefArchives,
                "customFoods" to customFoods,
                "liveStats" to mapOf(
                    "consumedCalories" to liveStats.consumedCalories,
                    "consumedProtein" to liveStats.consumedProtein,
                    "consumedCarbs" to liveStats.consumedCarbs,
                    "consumedFats" to liveStats.consumedFats,
                    "lastLogDate" to liveStats.lastLogDate,
                    "goalWeight" to liveStats.goalWeight
                )
            )

            syncRef.set(syncData, SetOptions.merge()).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun restoreAll(context: Context, userStore: UserStore) = withContext(Dispatchers.IO) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@withContext
        val db = AppDatabase.getDatabase(context)
        val firestore = FirebaseFirestore.getInstance()
        val syncRef = firestore.collection("Users").document(uid).collection("SyncedData").document("Backup")

        try {
            val snapshot = syncRef.get().await()
            if (snapshot.exists()) {
                // 1. Restore Live Dashboard Stats & Goal Weight
                val liveStats = snapshot.get("liveStats") as? Map<String, Any>
                if (liveStats != null) {
                    userStore.updateUserData { current ->
                        current.copy(
                            consumedCalories = (liveStats["consumedCalories"] as? Number)?.toInt() ?: 0,
                            consumedProtein = (liveStats["consumedProtein"] as? Number)?.toDouble() ?: 0.0,
                            consumedCarbs = (liveStats["consumedCarbs"] as? Number)?.toDouble() ?: 0.0,
                            consumedFats = (liveStats["consumedFats"] as? Number)?.toDouble() ?: 0.0,
                            lastLogDate = liveStats["lastLogDate"] as? String ?: "",
                            goalWeight = (liveStats["goalWeight"] as? Number)?.toDouble() ?: 0.0
                        )
                    }
                }
                // 2. Restore DB Tables
                val dailyLogs = snapshot.get("dailyLogs") as? List<Map<String, Any>> ?: emptyList()
                dailyLogs.forEach { map ->
                    db.dailyLogDao().insertLog(
                        DailyLogEntity(
                            date = map["date"] as String,
                            weight = (map["weight"] as Number).toDouble(),
                            calories = (map["calories"] as Number).toInt(),
                            protein = (map["protein"] as Number).toDouble(),
                            carbs = (map["carbs"] as Number).toDouble(),
                            fats = (map["fats"] as Number).toDouble()
                        )
                    )
                }
                val foodLogs = snapshot.get("foodLogs") as? List<Map<String, Any>> ?: emptyList()
                foodLogs.forEach { map ->
                    db.foodDao().insertFoodLog(
                        FoodLogEntry(
                            date = map["date"] as String,
                            foodName = map["foodName"] as String,
                            calories = (map["calories"] as Number).toInt(),
                            protein = (map["protein"] as Number).toDouble(),
                            carbs = (map["carbs"] as Number).toDouble(),
                            fat = (map["fat"] as Number).toDouble(),
                            amount = (map["amount"] as Number).toDouble(),
                            unitType = map["unitType"] as String
                        )
                    )
                }
                val favExercises = snapshot.get("favoriteExercises") as? List<Map<String, Any>> ?: emptyList()
                favExercises.forEach { map ->
                    db.favoriteExerciseDao().insertFavorite(
                        FavoriteExerciseEntity(
                            name = map["name"] as String,
                            description = map["description"] as String,
                            imageRes = (map["imageRes"] as? Number)?.toInt()
                        )
                    )
                }

                val favoriteFoods = snapshot.get("favoriteFoods") as? List<Map<String, Any>> ?: emptyList()
                val sqliteDb = db.openHelper.writableDatabase
                favoriteFoods.forEach { map ->
                    val foodName = map["name"] as? String
                    if (foodName != null) {
                        // Find the food by name and mark it as favorite
                        sqliteDb.execSQL("UPDATE foods SET isFavorite = 1 WHERE name = '$foodName'")
                    }
                }
                val chefArchives = snapshot.get("chefArchives") as? List<Map<String, Any>> ?: emptyList()
                chefArchives.forEach { map ->
                    db.chefArchiveDao().insert(
                        ChefArchiveEntity(
                            content = map["content"] as String,
                            dateSaved = map["dateSaved"] as String
                        )
                    )
                }
                val customFoodsMap = snapshot.get("customFoods") as? List<Map<String, Any>> ?: emptyList()
                customFoodsMap.forEach { map ->
                    db.foodDao().insertFood(
                        FoodEntity(
                            name = map["name"] as String,
                            calories = (map["calories"] as Number).toDouble(),
                            protein = (map["protein"] as Number).toDouble(),
                            carbs = (map["carbs"] as Number).toDouble(),
                            fat = (map["fat"] as Number).toDouble(),
                            unitWeight = (map["unitWeight"] as? Number)?.toDouble(),
                            unitType = map["unitType"] as? String,
                            isFavorite = map["isFavorite"] as? Boolean ?: false,
                            isCustom = true
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}