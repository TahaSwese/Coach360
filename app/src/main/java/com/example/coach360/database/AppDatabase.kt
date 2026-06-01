package com.example.coach360.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.coach360.data.body.FavoriteExerciseDao
import com.example.coach360.data.chef.ChefArchiveDao
import com.example.coach360.data.chef.ChefArchiveEntity
import com.example.coach360.data.food.FoodDao
import com.example.coach360.data.food.FoodEntity
import com.example.coach360.data.food.FoodLogEntry
import com.example.coach360.data.weightlog.DailyLogDao
import com.example.coach360.data.weightlog.DailyLogEntity
import com.example.coach360.data.body.FavoriteExerciseEntity
import com.example.coach360.data.body.InBodyDao
import com.example.coach360.data.body.InBodyEntity
import com.example.coach360.data.gallery.GalleryDao
import com.example.coach360.data.gallery.ProgressPhotoEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        FoodEntity::class,
        DailyLogEntity::class,
        FoodLogEntry::class,
        ChefArchiveEntity::class,
        FavoriteExerciseEntity::class,
        ProgressPhotoEntity::class,
        InBodyEntity::class ],

    version = 23, exportSchema = false
)

abstract class AppDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao
    abstract fun dailyLogDao(): DailyLogDao
    abstract fun chefArchiveDao(): ChefArchiveDao
    abstract fun favoriteExerciseDao(): FavoriteExerciseDao
    abstract fun galleryDao(): GalleryDao
    abstract fun inBodyDao(): InBodyDao


    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                                context.applicationContext,
                                AppDatabase::class.java,
                                "food_database"
                            )
                    .addCallback(FoodDatabaseCallback(context))
                    .fallbackToDestructiveMigration(false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class FoodDatabaseCallback(
        private val context: Context
    ) : Callback() {

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            CoroutineScope(Dispatchers.IO).launch {
                repopulateDatabase(context)
            }
        }

        suspend fun repopulateDatabase(context: Context) {
            val dao = getDatabase(context).foodDao()
            // Safety check: Only populate if empty
            if (dao.getFoodCount() == 0) {
                try {
                    val inputStream = context.assets.open("food/food_data.json")
                    val jsonString = inputStream.bufferedReader().use { it.readText() }

                    val listType = object : TypeToken<List<FoodEntity>>() {}.type
                    // JSON parsing happens here
                    val rawFoods: List<FoodEntity> = Gson().fromJson(jsonString, listType)

                    // Process lists to ensure no null values crash the app
                    val finalFoods = rawFoods.map { food ->
                        smartCategorize(food)
                    }
                    dao.insertAll(finalFoods)

                } catch (_: Exception) {}
            }
        }

        /**
         * Smart Auto-Filler
         * - Sets 'unitType' (Cup, Tbsp, Piece, Scoop)
         * - Sets 'unitWeight' ONLY IF it is missing in the JSON
         *EDIT IN THE FUTURE IF YOU WANNA ADD ANOTHER SMART CATEGORIZE
         **/
        private fun smartCategorize(food: FoodEntity): FoodEntity {
            // SAFE DEFAULTS: If JSON didn't have these, use "piece" and false
            val safeType = food.unitType ?: "piece"
            val safeFav = false

            // Re-create the object to apply defaults safely
            var newFood = food.copy(unitType = safeType, isFavorite = safeFav)

            val lowerName = newFood.name.lowercase()

            // 1. Liquids
            if (lowerName.contains("milk") || lowerName.contains("juice") ||
                lowerName.contains("soda") || lowerName.contains("coffee")) {
                newFood = newFood.copy(unitType = "cup", unitWeight = newFood.unitWeight ?: 240.0)
            }
            // 2. Tablespoons
            else if (lowerName.contains("oil") || lowerName.contains("butter") ||
                lowerName.contains("mayo") || lowerName.contains("ketchup") ||
                lowerName.contains("mustard") || lowerName.contains("vinegar") ||
                lowerName.contains("yogurt") || lowerName.contains("cream") ||
                lowerName.contains("syrup") || lowerName.contains("honey")) {
                newFood = newFood.copy(unitType = "tbsp", unitWeight = newFood.unitWeight ?: 14.0)
            }
            // 3. Slices
            else if (lowerName.contains("bread") || lowerName.contains("pizza")) {
                newFood = newFood.copy(unitType = "slice", unitWeight = newFood.unitWeight ?: 35.0)
            }
            // 4. Missing Piece Defaults
            else if (newFood.unitWeight == null) {
                if (lowerName.contains("egg")) newFood = newFood.copy(unitType = "piece", unitWeight = 50.0)
                else if (lowerName.contains("banana")) newFood = newFood.copy(unitType = "piece", unitWeight = 118.0)
                else if (lowerName.contains("potato")) newFood = newFood.copy(unitType = "piece", unitWeight = null)
                else if (lowerName.contains("apple")) newFood = newFood.copy(unitType = "piece", unitWeight = 180.0)
                else if (lowerName.contains("chicken breast")) newFood = newFood.copy(unitType = "piece", unitWeight = 200.0)
            }
            return newFood
        }
    }
}