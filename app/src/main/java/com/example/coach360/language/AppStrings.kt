package com.example.coach360.language

import androidx.compose.runtime.Composable

object appstrings {
    private val isAr @Composable get() = LanguageManager.isArabic

    // Dialogs
    val appLang @Composable get() = if (isAr) "اختر لغة العرض" else "Select Language"
    val aiLang @Composable get() = if (isAr) "اختر لغة التقرير" else "Report Language"
    val appTheme @Composable get() = if (isAr) "اختر مظهر التطبيق" else "Select App Theme"

    // Bottom Navigation
    val navHome @Composable get() = if (isAr) "الرئيسية" else "Home"
    val navReports @Composable get() = if (isAr) "التقارير" else "Reports"
    val navChef @Composable get() = if (isAr) "الشيف" else "AI Chef"
    val navChat @Composable get() = if (isAr) "الرسائل" else "Chat"
    val navGyms @Composable get() = if (isAr) "الصالات" else "Gyms"

    // Main Page
    val mainName@Composable get() = if (isAr) "مرحبًا بك" else "Welcome"
    val mainKcal @Composable get() = if (isAr) "السعرات" else "Kcal"
    val mainFats @Composable get() = if (isAr) "الدهون" else "Fats"
    val mainCarbs @Composable get() = if (isAr) "الكارب" else "Carbs"
    val mainProtien @Composable get() = if (isAr) "البروتين" else "Protein"
    val mainFoodTitle @Composable get() = if (isAr) "قاعدة بيانات الأطعمة" else "Food Database"
    val mainFoodSub @Composable get() = if (isAr) "تتبع السعرات • اختيار الطعام" else "Track Calories • Choose Food"

    val mainWeightTitle @Composable get() = if (isAr) "سجل الوزن" else "Weight Log"
    val mainWeightSub @Composable get() = if (isAr) "حدد هدفك • تقرير الذكاء الاصطناعي " else "Set Your Goal • AI Report"

    val mainExerciseTitle @Composable get() = if (isAr) "التمارين الرياضية" else "Body Exercise"
    val mainExerciseSub @Composable get() = if (isAr) "مجسم بشري • تمارين رياضية" else "3D Human Body • AI Workouts"

    val mainNavigationTitle @Composable get() = if (isAr) "الأماكن القريبة" else "Navigation"
    val mainNavigationSub @Composable get() = if (isAr) "صالات رياضية • مطاعم • متاجر" else "Gyms • Restaurants • Stores"

    val mainGalleryTitle @Composable get() = if (isAr) "معرض الصور" else "My Gallery"
    val mainGallerySub @Composable get() = if (isAr) "صورك • تقدمك • المقارنة" else "Photos • Your Progress • Compare"

    // Main Page
    val reportTop @Composable get() = if (isAr) "التقارير" else "Reports"
    val reportCal @Composable get() = if (isAr) "السعرات" else "Calories"
    val reportWei @Composable get() = if (isAr) "الوزن" else "Weight"
    val reportMac @Composable get() = if (isAr) "العناصر" else "Nutritious"
    val reportDay0 @Composable get() = if (isAr) "اليوم" else "Today"
    val reportDay1 @Composable get() = if (isAr) "3 أيام" else "3 Days"
    val reportDay2 @Composable get() = if (isAr) "7 أيام" else "7 Days"
    val reportAll @Composable get() = if (isAr) "كل الوقت" else "All Time"
    val reportCalorie @Composable get() = if (isAr) "سجل السعرات الحرارية" else "Calorie Intake Log"
    val reportCalTarget @Composable get() = if (isAr) "الهدف" else "Target"
    val reportNoCal @Composable get() = if (isAr) "لا توجد سجلات سعرات متاحة" else "No calories logs available"
    val reportFoodHistory @Composable get() = if (isAr) "سجل الطعام" else "Food History"
    val reportNoFood @Composable get() = if (isAr) "لم يتم تسجيل أي أطعمة" else "No foods recorded for this period"
    val reportAvgCal @Composable get() = if (isAr) "متوسط السعرات الحرارية اليومية" else "Avg Daily Calories"
    val reportFoodCard @Composable get() = if (isAr) "سعرة" else "kcal"

    val reportWeight @Composable get() = if (isAr) "سجل الوزن" else "Weight Log"
    val reportNoWeight @Composable get() = if (isAr) "لا توجد بيانات للوزن" else "No weight data available"

    // Settings Screen Example
    val settingsTitle @Composable get() = if (isAr) "الإعدادات" else "Settings"
    val settingAccount @Composable get() = if (isAr) "الحساب" else "Account"
    val settingGeneral @Composable get() = if (isAr) "عام" else "General"
    val themeTitle @Composable get() = if (isAr) "المظهر" else "Theme"
    val darkMode @Composable get() = if (isAr) "الوضع الداكن" else "Dark Mode"
    val lightMode @Composable get() = if (isAr) "الوضع الفاتح" else "Light Mode"
    val languageTitle @Composable get() = if (isAr) "اللغة" else "Language"
    val about @Composable get() = if (isAr) "حول" else "About"
    val aboutSub @Composable get() = if (isAr) "معلومات حول التطبيق" else "About The App"
    val notification @Composable get() = if (isAr) "التنبيهات" else "Notifications"
    val notificationSub @Composable get() = if (isAr) "التذكيرات والتنبيهات" else "Reminders & Alerts"
    val yourProfile @Composable get() = if (isAr) "الملف الشخصي" else "Your Profile"
    val yourProfileSub @Composable get() = if (isAr) "تعديل الملف الشخصي" else "Edit Profile"
    val signOut @Composable get() = if (isAr) "تسجيل الخروج" else "Sign Out"
}
