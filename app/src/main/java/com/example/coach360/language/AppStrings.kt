package com.example.coach360.language

import androidx.compose.runtime.Composable

object appstrings {
    private val isAr @Composable get() = LanguageManager.isArabic
    val Me @Composable get() = if (isAr) "طه سويسي" else "Taha Swese"

    /** Dialogs **/
    val appLang @Composable get() = if (isAr) "اختر لغة العرض" else "Select Language"
    val aiLang @Composable get() = if (isAr) "اختر لغة التقرير" else "Report Language"
    val appTheme @Composable get() = if (isAr) "اختر مظهر التطبيق" else "Select App Theme"
    val SuccessDialog @Composable get() = if (isAr) "تم بنجاح!" else "Success"
    val Processing @Composable get() = if (isAr) "جاري المعالجة..." else "Processing..."
    val Cancel @Composable get() = if (isAr) "إلغاء" else "Cancel"
    val Delete @Composable get() = if (isAr) "حذف" else "Delete"
    val Yes @Composable get() = if (isAr) "نعم" else "Yes"
    val No @Composable get() = if (isAr) "لا" else "No"
    val unitKg @Composable get() = if (isAr) "كجم" else "Kg"
    val unitLbs @Composable get() = if (isAr) "رطل" else "Lbs"
    val unitCm @Composable get() = if (isAr) "سم" else "Cm"
    val unitFt @Composable get() = if (isAr) "قدم" else "Ft"
    val Exit @Composable get() = if (isAr) "مغادرة" else "Exit"


    /** Bottom Navigation **/
    val navHome @Composable get() = if (isAr) "الرئيسية" else "Home"
    val navReports @Composable get() = if (isAr) "التقارير" else "Reports"
    val navChef @Composable get() = if (isAr) "الشيف" else "AI Chef"
    val navChat @Composable get() = if (isAr) "الرسائل" else "Chat"
    val navGyms @Composable get() = if (isAr) "الصالات" else "Gyms"

    /** Main Page **/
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
    val mainLeaveTitle @Composable get() = if (isAr) "إغلاق التطبيق" else "Close App"
    val mainLeaveSub @Composable get() = if (isAr) "هل أنت متأكد من رغبتك في مغادرة التطبيق؟" else "Are you sure you want to leave the app?"

    /** Report Page **/
    val reportTop @Composable get() = if (isAr) "التقارير" else "Reports"
    val reportCal @Composable get() = if (isAr) "السعرات" else "Calories"
    val reportWei @Composable get() = if (isAr) "الوزن" else "Weight"
    val reportMac @Composable get() = if (isAr) "العناصر" else "Nutrition"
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
    val reportWeightChange @Composable get() = if (isAr) "تغيرات الوزن" else "Weight Change"
    val goalSurpassed @Composable get() = if (isAr) "تجاوزت الهدف! ⚠️" else "Goal Surpassed! ⚠️"
    val goalReached @Composable get() = if (isAr) "وصلت للهدف! 🎉" else "Goal Reached! 🎉"
    val goalAlmost @Composable get() = if (isAr) "اقتربت جداً 🔥" else "Almost There 🔥"
    val goalOnTrack @Composable get() = if (isAr) "في المسار الصحيح 🚀" else "On Track 🚀"
    val goalKeepPushing @Composable get() = if (isAr) "استمر بقوة 💪" else "Keep Pushing 💪"
    val goalHitTarget @Composable get() = if (isAr) "لقد وصلت إلى وزنك المستهدف!" else "You hit your target weight!"
    val goalStart @Composable get() = if (isAr) "البداية" else "Start"
    val goalTarget @Composable get() = if (isAr) "الهدف" else "Target"
    @Composable
    fun goalPastTarget(weight: String) = if (isAr) "لقد تجاوزت هدفك بـ $weight كج!" else "You are $weight kg past your target!"
    @Composable
    fun goalLeftToGain(weight: String) = if (isAr) "متبقي $weight كج لاكتسابه" else "$weight kg left to gain"
    @Composable
    fun goalLeftToLose(weight: String) = if (isAr) "متبقي $weight كج لخسارته" else "$weight kg left to lose"
    val macroToday @Composable get() = if (isAr) "اليوم" else "Today"
    val macroYesterday @Composable get() = if (isAr) "أمس" else "Yesterday"
    val macroDayView @Composable get() = if (isAr) "عرض الأيام" else "Day View"
    val macroLogMeals @Composable get() = if (isAr) "قم بتسجيل الوجبات لبدء حساب العناصر الغذائية" else "Log meals to start calculating macros"
    val macroTotal @Composable get() = if (isAr) "المجموع" else "Total"
    val macroGoal @Composable get() = if (isAr) "الهدف" else "Goal"
    val macroCarbs @Composable get() = if (isAr) "الكربوهيدرات" else "Carbohydrates"
    val macroFat @Composable get() = if (isAr) "الدهون" else "Fat"
    val macroProtein @Composable get() = if (isAr) "البروتين" else "Protein"
    @Composable
    fun macroNoData(date: String) = if (isAr) "لا توجد بيانات متاحة لـ $date" else "No data available for $date"

    /** Chef AI Screen **/
    val chefSmartAI @Composable get() = if (isAr) "الشيف الذكي" else "Smart Chef AI"
    val chefSavedRecipes @Composable get() = if (isAr) "الوصفات المحفوظة" else "Saved Recipes"
    val chefTitlePart1 @Composable get() = if (isAr) "التقط صورة لـ " else "Take a picture of your "
    val chefTitlePart2 @Composable get() = if (isAr) "طعامك\n" else "FOOD\n"
    val chefTitlePart3 @Composable get() = if (isAr) " وخذ " else " And Get AI  "
    val chefTitlePart4 @Composable get() = if (isAr) "وصفات" else "RECIPES"
    val chefTitlePart5 @Composable get() = if (isAr) " بالذكاء الاصطناعي" else ""
    val chefNoImage @Composable get() = if (isAr) "لم يتم تحديد صورة" else "No Image Selected"
    val chefCamera @Composable get() = if (isAr) "الكاميرا" else "Camera"
    val chefGallery @Composable get() = if (isAr) "المعرض" else "Gallery"
    val chefNoInternet @Composable get() = if (isAr) "لا يوجد اتصال بالإنترنت يرجى التحقق من الشبكة" else "No Internet Connection Please check your Wi-Fi"
    val chefAnalyze @Composable get() = if (isAr) "تحليل الطعام" else "Analyze Food"
    val chefAnalyzeText @Composable get() = if (isAr) "التحليل الذكي" else "AI Analysis"
    val chefAlreadySaved @Composable get() = if (isAr) "تم الحفظ بالفعل!" else "Already Saved!"
    val chefIsSaved @Composable get() = if (isAr) "تم حفظ الوصفة" else "Recipe is saved"
    val chefNoSavedRecipe @Composable get() = if (isAr) "لا توجد وصفات محفوظة" else "No Saved Recipes"
    val clickToShowMore @Composable get() = if (isAr) "انقر هنا لإظهار المزيد" else "Click here to show more"
    val deleteRecipeTitle @Composable get() = if (isAr) "حذف الوصفة" else "Delete Recipe"
    val deleteRecipeMsg @Composable get() = if (isAr) "هل أنت متأكد أنك تريد حذف هذه الوصفة؟" else "Are you sure you want to delete this recipe?"

    /** Chat Screen **/

    val chatMessagesTitle @Composable get() = if (isAr) "الرسائل" else "Messages"
    val chatMyChats @Composable get() = if (isAr) "محادثات" else "My Chats"
    val chatFindCoaches @Composable get() = if (isAr) "المدربين" else "Find Coaches"
    val chatSearchCoaches @Composable get() = if (isAr) "ابحث عن مدربين" else "Search Coaches"
    val chatSearchUsers @Composable get() = if (isAr) "ابحث عن مستخدمين" else "Search Users"
    val chatNoCoaches @Composable get() = if (isAr) "لم يتم العثور على مدربين" else "No coaches found"
    val chatNoMessages @Composable get() = if (isAr) "لا توجد رسائل بعد" else "No messages yet"
    val chatTapToChat @Composable get() = if (isAr) "اضغط للدردشة" else "Tap to chat"
    @Composable fun chatYou(msg: String) = if (isAr) "أنت: $msg" else "You: $msg"
    // Time & Dates
    val chatNow @Composable get() = if (isAr) "الآن" else "now"
    @Composable fun chatMinsAgo(m: Long) = if (isAr) "منذ $m د" else "${m}m ago"
    @Composable fun chatHoursAgo(h: Long) = if (isAr) "منذ $h س" else "${h}h ago"
    @Composable fun chatDaysAgo(d: Long) = if (isAr) "منذ $d ي" else "${d}d ago"
    val today @Composable get() = if (isAr) "اليوم" else "Today"
    val yesterday @Composable get() = if (isAr) "أمس" else "Yesterday"
    // Chat Actions & Input
    val chatImages @Composable get() = if (isAr) "صور" else "Images"
    val chatVideo @Composable get() = if (isAr) "فيديو" else "Video"
    val chatEditingMessage @Composable get() = if (isAr) "تعديل الرسالة" else "Editing Message"
    val chatInputPlaceholder @Composable get() = if (isAr) "Message" else "Message..."
    val chatEditedMark @Composable get() = if (isAr) "معدلة • " else "Edited • "
    val chatLoadOlder @Composable get() = if (isAr) "تحميل الرسائل السابقة" else "Load Older Messages"
    val chatCopied @Composable get() = if (isAr) "تم النسخ!" else "Copied!"
    val chatOk @Composable get() = if (isAr) "موافق" else "OK"
    val online @Composable get() = if (isAr) "متصل" else "Online"
    val offline @Composable get() = if (isAr) "غير متصل" else "Offline"
    val typing @Composable get() = if (isAr) "يكتب" else "typing"
    val chatClearChat @Composable get() = if (isAr) "مسح المحادثة" else "Clear Chat"
    val chatClearConfirmation @Composable get() = if (isAr) "هل أنت متأكد من رغبتك في مسح جميع الرسائل؟" else "Are you sure you want to delete all messages?"
    val chatYesDelete @Composable get() = if (isAr) "نعم، امسح" else "Yes, Delete"
    val chatNoCancel @Composable get() = if (isAr) "لا، ألغِ" else "No, Cancel"
    // Calls
    val chatMissedVideo @Composable get() = if (isAr) "مكالمة فيديو فائتة" else "Missed video call"
    val chatMissedVoice @Composable get() = if (isAr) "مكالمة صوتية فائتة" else "Missed voice call"
    val chatVideoCall @Composable get() = if (isAr) "مكالمة فيديو" else "Video call"
    val chatVoiceCall @Composable get() = if (isAr) "مكالمة صوتية" else "Voice call"
    val chatNoAnswer @Composable get() = if (isAr) "لم يتم الرد" else "No answer"
    @Composable fun chatCallDurationFull(m: Long, s: Long) = if (isAr) "$m د و $s ث" else "$m mins $s secs"
    @Composable fun chatCallDurationMins(m: Long) = if (isAr) "$m دقيقة" else "$m mins"
    @Composable fun chatCallDurationSecs(s: Long) = if (isAr) "$s ثانية" else "$s secs"
    // Dialogs & Profiles
    val chatDeleteUser @Composable get() = if (isAr) "حذف المستخدم" else "Delete User"
    val chatDeleteConvTitle @Composable get() = if (isAr) "حذف المحادثة" else "Delete Conversation"
    val chatDeleteConvMsg @Composable get() = if (isAr) "سيتم حذف جميع الرسائل في هذه المحادثة نهائياً. هل أنت متأكد؟" else "This will permanently delete all messages in this chat. Are you sure?"
    val chatDeleteMsgsTitle @Composable get() = if (isAr) "حذف الرسائل" else "Delete Messages"
    @Composable fun chatDeleteMsgsConfirm(count: Int) = if (isAr) "هل أنت متأكد من حذف $count رسالة؟" else "Are you sure you want to delete $count message(s)?"
    val profileFindUsers @Composable get() = if (isAr) "البحث عن مستخدمين" else "Find Users"
    val profileUserProfile @Composable get() = if (isAr) "الملف الشخصي" else "User Profile"
    val profileAge @Composable get() = if (isAr) "العمر" else "Age"
    val profileGender @Composable get() = if (isAr) "الجنس" else "Gender"
    val profileGoal @Composable get() = if (isAr) "الهدف" else "Goal"
    val profileMessageUser @Composable get() = if (isAr) "مراسلة" else "Message User"
    val profileCoachProfile @Composable get() = if (isAr) "ملف المدرب" else "Coach Profile"
    val profileYears @Composable get() = if (isAr) "سنوات" else "Years"
    val profileCertified @Composable get() = if (isAr) "معتمد" else "Certified"
    val profileRateCoach @Composable get() = if (isAr) "قيّم هذا المدرب" else "Rate this coach"
    val profileBio @Composable get() = if (isAr) "حول المستخدم" else "Bio"
    val profileNoBio @Composable get() = if (isAr) "لم يقم بإضافة نبذة بعد." else "This coach hasn't added a bio yet."
    val profileEditBio @Composable get() = if (isAr) "تعديل النبذة" else "Edit Bio"
    val profileEditBioHint @Composable get() = if (isAr) "اكتب نبذتك هنا..." else "Edit your bio..."
    val profileContactInfo @Composable get() = if (isAr) "معلومات التواصل" else "Contact Information"
    val profileHidden @Composable get() = if (isAr) "مخفي" else "Hidden"
    val profileMessageCoach @Composable get() = if (isAr) "مراسلة المدرب" else "Message Coach"
    val profileSave @Composable get() = if (isAr) "حفظ" else "Save"
    val profileRatings @Composable get() = if (isAr) "التقييم: " else "Ratings: "
    val profileSuccessUpdate @Composable get() = if (isAr) "تم التحديث بنجاح!" else "Bio Updated!"
    //  The Call Render
    val callRenderCallEnded @Composable get() = if (isAr) "انتهت المكالمة" else "Call Ended"
    val callRenderCallDeclined @Composable get() = if (isAr) "تم رفض المكالمة" else "Call Declined"
    val callRenderNoResponse @Composable get() = if (isAr) "لا يوجد رد" else "No Response"
    val callRenderMissedCall @Composable get() = if (isAr) "مكالمة فائتة" else "Missed Call"
    val callRenderCalling @Composable get() = if (isAr) "جاري الاتصال..." else "Calling..."
    val callRenderConnecting @Composable get() = if (isAr) "جاري التوصيل..." else "Connecting..."
    val callRenderIncomingVideo @Composable get() = if (isAr) "مكالمة فيديو واردة" else "Incoming video call"
    val callRenderIncomingVoice @Composable get() = if (isAr) "مكالمة صوتية واردة" else "Incoming voice call"
    val callRenderCancel @Composable get() = if (isAr) "إلغاء" else "Cancel"
    val callRenderDecline @Composable get() = if (isAr) "رفض" else "Decline"
    val callRenderAnswer @Composable get() = if (isAr) "رد" else "Answer"
    // Call Error Dialogs
    val chatNoInternet @Composable get() = if (isAr) "لا يوجد اتصال" else "No Connection"
    val chatNoInternetMsg @Composable get() = if (isAr) "يجب الاتصال بالإنترنت لإجراء المكالمات" else "Must connect to internet to make calls"
    val chatUserBusy @Composable get() = if (isAr) "المستخدم مشغول" else "User Busy"
    @Composable fun chatUserBusyMsg(name: String) = if (isAr) "$name حالياً في مكالمة أخرى" else "$name is currently in another call"

    /** Settings Screen **/
    val settingsTitle @Composable get() = if (isAr) "الإعدادات" else "Settings"
    val systemDefault @Composable get() = if (isAr) "تلقائي" else "System Default"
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
    val signOutTitle @Composable get() = if (isAr) "تسجيل الخروج" else "Sign Out"
    val signOutSub @Composable get() = if (isAr) "هل أنت متأكد من رغبتك في تسجيل الخروج؟" else "Are you sure you want to sign out?"

    /** Welcome One **/
    val welcomeOneTitle @Composable get() = if (isAr) "مرحبًا بك في\nCoach 360" else "Welcome To\nCoach 360"
    val welcomeOneTrackYour @Composable get() = if (isAr) "تتبع " else "Track Your "
    val welcomeOneNutrition @Composable get() = if (isAr) "غذائك" else "Nutrition"
    val welcomeOneTransformYour @Composable get() = if (isAr) " غيّر " else " Transform Your "
    val welcomeOneHealth @Composable get() = if (isAr) "صحتك" else "Health"
    val welcomeOneStayHealthy @Composable get() = if (isAr) "حافظ على صحتك من خلال تتبع سعراتك الحرارية" else "Stay healthy by tracking your calories"
    val welcomeOneGetStarted @Composable get() = if (isAr) "ابدأ الآن" else "Let's Get Started"
    val welcomeOneLeave @Composable get() = if (isAr) "خروج" else "Leave"

    /** Welcome Common / Navigation **/
    val welcomeNext @Composable get() = if (isAr) "التالي" else "Next"
    val welcomeBack @Composable get() = if (isAr) "رجوع" else "Back"
    val confirmBtn @Composable get() = if (isAr) "تأكيد" else "Confirm"
    val heightImperial @Composable get() = if (isAr) "الطول بالقدم" else "Height In Feet"
    val unitIn @Composable get() = if (isAr) "بوصة" else "in"

    /** Welcome Two **/
    val welcomeStep1Of4 @Composable get() = if (isAr) "الخطوة ١ من ٤" else "Step 1 of 4"
    val welcomeTwoTitle @Composable get() = if (isAr) "دعنا نحصل على إحصاءاتك البدنية!" else "Let's get your physical stats!"
    val welcomeSelectAge @Composable get() = if (isAr) "اختر العمر" else "Select Age"
    val welcomeWeight @Composable get() = if (isAr) "الوزن" else "Weight"
    val welcomeHeight @Composable get() = if (isAr) "الطول" else "Height"
    val welcomeYrs @Composable get() = if (isAr) "سنة" else "yrs"
    val welcomeSelectWeight @Composable get() = if (isAr) "اختر الوزن" else "Select Weight"
    val welcomeSelectHeight @Composable get() = if (isAr) "اختر الطول" else "Select Height"
    val welcomeWeightUnit @Composable get() = if (isAr) "وحدة الوزن" else "Weight Unit"
    val welcomeHeightUnit @Composable get() = if (isAr) "وحدة الطول" else "Height Unit"

    /** Welcome Three **/
    val welcomeStep2Of4 @Composable get() = if (isAr) "الخطوة ٢ من ٤" else "Step 2 of 4"
    val welcomeThreeTitle @Composable get() = if (isAr) "ما هو جنسك؟" else "What is your gender?"
    val welcomeMale @Composable get() = if (isAr) "ذكر" else "Male"
    val welcomeFemale @Composable get() = if (isAr) "أنثى" else "Female"

    /** Welcome Four **/
    val welcomeStep3Of4 @Composable get() = if (isAr) "الخطوة ٣ من ٤" else "Step 3 of 4"
    val welcomeFourTitle @Composable get() = if (isAr) "ما هو هدفك؟" else "What is your Goal?"
    val welcomeLoseWeight @Composable get() = if (isAr) "خسارة الوزن" else "Lose Weight"
    val welcomeBulkUp @Composable get() = if (isAr) "زيادة الوزن" else "Bulk Up"
    val welcomeMaintainWeight @Composable get() = if (isAr) "المحافظة على الوزن" else "Maintain Weight"

    /** Welcome Five **/
    val welcomeStep4Of4 @Composable get() = if (isAr) "الخطوة ٤ من ٤" else "Step 4 of 4"
    val welcomeFiveTitle @Composable get() = if (isAr) "ما هو مستوى نشاطك؟" else "How active are you?"
    val welcomeFiveSub @Composable get() = if (isAr) "يساعدنا هذا في حساب احتياجاتك اليومية من الطاقة بدقة" else "This helps us calculate your daily energy needs accurately"
    val welcomeFinishSetup @Composable get() = if (isAr) "إنهاء الإعداد" else "Finish Setup"
    val welcomeActivitySedentary @Composable get() = if (isAr) "خامل" else "Sedentary"
    val welcomeActivitySedentaryDesc @Composable get() = if (isAr) "نشاط قليل أو بدون تمارين" else "Little or no exercise"
    val welcomeActivityLight @Composable get() = if (isAr) "خفيف النشاط" else "Light"
    val welcomeActivityLightDesc @Composable get() = if (isAr) "تمارين من ١-٣ مرات في الأسبوع" else "Exercise 1-3 times/week"
    val welcomeActivityModerate @Composable get() = if (isAr) "متوسط النشاط" else "Moderate"
    val welcomeActivityModerateDesc @Composable get() = if (isAr) "تمارين من ٤-٥ مرات في الأسبوع" else "Exercise 4-5 times/week"
    val welcomeActivityVeryActive @Composable get() = if (isAr) "نشط جدًا" else "Very Active"
    val welcomeActivityVeryActiveDesc @Composable get() = if (isAr) "تمارين من ٦-٧ مرات في الأسبوع" else "Exercise 6-7 times/week"
    val welcomeActivityExtraActive @Composable get() = if (isAr) "نشط للغاية" else "Extra Active"
    val welcomeActivityExtraActiveDesc @Composable get() = if (isAr) "تمارين مكثفة يوميًا" else "Very intense daily"

    /** Login & Role Setup **/
    val loginSelectPlaceholder @Composable get() = if (isAr) "اختر..." else "Select..."
    val roleSetupTitle @Composable get() = if (isAr) "أكمل ملفك الشخصي" else "Complete Your Profile"
    val roleSetupSubtitle @Composable get() = if (isAr) "كيف ستستخدم التطبيق؟" else "How will you be using the app?"
    val roleSetupStandardUser @Composable get() = if (isAr) "مستخدم عادي" else "Standard User"
    val roleSetupPrivateCoach @Composable get() = if (isAr) "مدرب خاص" else "Private Coach"
    val roleSetupChooseUsername @Composable get() = if (isAr) "اختر اسم المستخدم" else "Choose a Username"
    val roleSetupSpecialty @Composable get() = if (isAr) "التخصص" else "Specialty"
    val roleSetupPhone @Composable get() = if (isAr) "رقم الهاتف" else "Phone Number"
    val roleSetupExperience @Composable get() = if (isAr) "سنوات الخبرة" else "Years of Experience"
    val roleSetupBio @Composable get() = if (isAr) "نبذة شخصية / عنك (اختياري)" else "Bio / About you (Optional)"
    val roleSetupContinue @Composable get() = if (isAr) "متابعة" else "Continue"
    val roleSetupSaveContinue @Composable get() = if (isAr) "حفظ ومتابعة" else "Save & Continue"
    val roleSetupExperiencePickerTitle @Composable get() = if (isAr) "سنوات الخبرة" else "Years of Experience"
    val roleSetupYrsSuffix @Composable get() = if (isAr) "سنة" else "yrs"
    @Composable fun roleSetupYears(yrs: String) = if (isAr) "$yrs سنوات" else "$yrs Years"

    //Error Messages
    val loginGoogleCancelled @Composable get() = if (isAr) "تم إلغاء تسجيل الدخول باستخدام جوجل" else "Google Sign-In Cancelled"
    val loginResetSent @Composable get() = if (isAr) "تم إرسال رابط إعادة تعيين كلمة المرور إلى بريدك الإلكتروني" else "Reset link sent to your email"
    val loginErrAlreadyExists @Composable get() = if (isAr) "هذا الحساب موجود بالفعل" else "This account already exists"
    val loginErrWeakPassword @Composable get() = if (isAr) "يجب أن تكون كلمة المرور مكونة من 6 أحرف على الأقل" else "Password must be at least 6 characters long"
    val loginErrInvalidEmail @Composable get() = if (isAr) "يرجى إدخال عنوان بريد إلكتروني صالح" else "Please enter a valid email address"
    val loginErrUserNotFound @Composable get() = if (isAr) "لا يوجد حساب مسجل بهذا البريد الإلكتروني" else "No account found with this email"
    val loginErrNetwork @Composable get() = if (isAr) "لا يوجد اتصال بالإنترنت" else "No internet connection"
    val loginErrIncorrectCredentials @Composable get() = if (isAr) "البريد الإلكتروني أو كلمة المرور غير صحيحة" else "Incorrect email or password"
    val loginErrGeneric @Composable get() = if (isAr) "فشل التحقق من الهوية. يرجى المحاولة مرة أخرى." else "Authentication failed. Please try again"

    //Main screen
    val loginBackToSignIn @Composable get() = if (isAr) "العودة لتسجيل الدخول" else "Back to Sign In"
    val loginWelcomeTitle @Composable get() = if (isAr) "مرحبًا" else "Welcome"
    val loginCreateAccountTitle @Composable get() = if (isAr) "إنشاء حساب" else "Create Account"
    val loginForgotPasswordTitle @Composable get() = if (isAr) "نسيت كلمة المرور؟" else "Forgot Password?"
    val loginSignupSubtitle @Composable get() = if (isAr) "ابدأ رحلتك الرياضية اليوم" else "Start your fitness journey today"
    val loginForgotSubtitle @Composable get() = if (isAr) "أدخل بريدك الإلكتروني وسنرسل لك رابطًا لإعادة تعيين كلمة المرور" else "Enter your email address and we'll send you a link to reset your password."
    val loginContinueGoogle @Composable get() = if (isAr) "المتابعة باستخدام جوجل" else "Continue with Google"
    val loginOrDivider @Composable get() = if (isAr) " أو " else " OR "
    val loginEmailLabel @Composable get() = if (isAr) "البريد الإلكتروني" else "Email Address"
    val loginPasswordLabel @Composable get() = if (isAr) "كلمة المرور" else "Password"
    val loginRememberMe @Composable get() = if (isAr) "تذكرني" else "Remember Me"
    val loginForgotPasswordLink @Composable get() = if (isAr) "نسيت كلمة المرور؟" else "Forgot Password?"
    val loginSignInBtn @Composable get() = if (isAr) "تسجيل الدخول" else "Sign In"
    val loginCreateAccountBtn @Composable get() = if (isAr) "إنشاء حساب" else "Create Account"
    val loginSendResetBtn @Composable get() = if (isAr) "إرسال رابط التعيين" else "Send Reset Link"
    val loginAlreadyHaveAccount @Composable get() = if (isAr) "لديك حساب بالفعل؟ " else "Already have an account? "
    val loginDontHaveAccount @Composable get() = if (isAr) "ليس لديك حساب؟ " else "Don't have an account? "
    val loginRememberPassword @Composable get() = if (isAr) "هل تتذكر كلمة المرور؟ " else "Remember your password? "
    val loginSignInToggle @Composable get() = if (isAr) "تسجيل الدخول" else "Sign In"
    val loginSignUpToggle @Composable get() = if (isAr) "إنشاء حساب" else "Sign Up"
    val loginTogglePasswordDesc @Composable get() = if (isAr) "تبديل رؤية كلمة المرور" else "Toggle Password"

    /** Base Activity **/
    val sessionExpiredTitle @Composable get() = if (isAr) "انتهت صلاحية الجلسة" else "Session Expired"
    val sessionExpiredMsg @Composable get() = if (isAr) "تم رصد عملية تسجيل دخول اخرى" else "Another login has been detected"
    val sessionExpiredOk @Composable get() = if (isAr) "موافق" else "OK"

    /** Food Activity & Food Functions **/
    val foodAddFood @Composable get() = if (isAr) "إضافة طعام" else "Add Food"
    val foodWelcomeText @Composable get() = if (isAr) "يمكنك الضغط على أيقونة 🍗 لإنشاء طعامك الخاص" else "You can click on the 🍗 Icon to make your own custom food"
    val foodSearchPlaceholder @Composable get() = if (isAr) "ابحث عن طعام..." else "Search for food..."
    val foodNoFoodsFound @Composable get() = if (isAr) "لم يتم العثور على أطعمة" else "No foods found"
    val foodRestoreDbTitle @Composable get() = if (isAr) "استعادة قاعدة البيانات" else "Restore Database"
    val foodRestoreDbMsg @Composable get() = if (isAr) "هل أنت متأكد من رغبتك في استعادة قاعدة البيانات الافتراضية؟ سيؤدي هذا إلى مسح كل شيء" else "Are you sure you want to restore to the default database? This will clean everything"
    val foodDbRestoredMsg @Composable get() = if (isAr) "تمت استعادة قاعدة البيانات" else "Database Restored"
    val foodKcalUnit @Composable get() = if (isAr) "سعرة" else "kcal"
    val foodPer100g @Composable get() = if (isAr) "لكل 100 جم" else "per 100g"
    val foodGramsTab @Composable get() = if (isAr) "جرام" else "Grams"
    val foodWeightGrams @Composable get() = if (isAr) "الوزن (جرام)" else "Weight (grams)"
    val foodAddBtn @Composable get() = if (isAr) "إضافة" else "ADD"
    val foodEditDeleteLink @Composable get() = if (isAr) "تعديل أو حذف هذا العنصر" else "Edit or Delete this item"
    val foodEditFoodTitle @Composable get() = if (isAr) "تعديل طعام" else "Edit Food"
    val foodCreateFoodTitle @Composable get() = if (isAr) "إنشاء طعام جديد" else "Create New Food"
    val foodValuesPer100g @Composable get() = if (isAr) "القيم لكل 100 جم" else "Values per 100g"
    val foodNameLabel @Composable get() = if (isAr) "اسم الطعام" else "Food Name"
    val foodProtG @Composable get() = if (isAr) "بروتين (جم)" else "Prot(g)"
    val foodCarbG @Composable get() = if (isAr) "الكارب (جم)" else "Carb(g)"
    val foodFatG @Composable get() = if (isAr) "دهون (جم)" else "Fat(g)"
    val foodUnitWeightLabel @Composable get() = if (isAr) "وزن القطعة الواحدة (اختياري)" else "Weight of 1 Piece (Optional)"
    val foodUnitWeightPlaceholder @Composable get() = if (isAr) "مثال: 200 للقطعة الواحدة" else "e.g. 200 for per piece"
    val foodUpdateBtn @Composable get() = if (isAr) "تحديث" else "Update"
    val foodCreateBtn @Composable get() = if (isAr) "إنشاء" else "Create"
    val foodFavoritesTitle @Composable get() = if (isAr) "المفضلة" else "Favorites"
    fun foodUnitLabel(unit: String) = if (LanguageManager.isArabic) { if (unit.equals("piece", true)) "قطعة" else unit } else unit
    fun foodConsumedToast(amount: String, unit: String, name: String) = if (LanguageManager.isArabic) "تم استهلاك $amount $unit من $name" else "Consumed $amount $unit of $name"
    @Composable fun foodMacrosFormatter(p: Int, c: Int, f: Int) = if (isAr) "ب:$p ك:$c د:$f" else "P:$p C:$c F:$f"
    @Composable fun foodHowManyPieces(unit: String) = if (isAr) "كم عدد الـ ${if (unit.equals("piece", true)) "قطع" else unit}؟" else "How many ${unit.lowercase()}s?"
    @Composable fun foodTotalKcal(kcal: Int) = if (isAr) "المجموع: $kcal سعرة" else "Total: $kcal kcal"

    /** Weight Activity & Weight Functions **/
    val weightJourneyTitle @Composable get() = if (isAr) "سجل الوزن" else "Weight Journey"
    val weightCurrent @Composable get() = if (isAr) "الوزن الحالي" else "Current"
    val weightGoal @Composable get() = if (isAr) "الهدف" else "Goal"
    val weightTarget @Composable get() = if (isAr) "الهدف" else "Target"
    val weightUpdateLog @Composable get() = if (isAr) "تحديث السجل" else "Update Log"
    val weightWeighIn @Composable get() = if (isAr) "سجل وزنك" else "Weigh In"
    val weightWeighInSub @Composable get() = if (isAr) "تحديث سجل اليوم" else "Update today's record"
    val weightSetGoal @Composable get() = if (isAr) "حدد الهدف" else "Set Goal"
    val weightSetGoalSub @Composable get() = if (isAr) "تعديل وزنك المستهدف" else "Adjust your target"
    val weightYourStats @Composable get() = if (isAr) "إحصاءاتك" else "Your Stats"
    val weightInBody @Composable get() = if (isAr) "ورقة InBody" else "InBody Paper"
    val weightInBodySub @Composable get() = if (isAr) "تتبع تقدم InBody الخاص بك" else "Track your InBody progress"
    val weightDayManagement @Composable get() = if (isAr) "إدارة اليوم" else "Day Management"
    val weightCurrentWeightDialog @Composable get() = if (isAr) "الوزن الحالي" else "Current Weight"
    val weightSetTargetDialog @Composable get() = if (isAr) "تحديد الهدف" else "Set Target"
    val weightEndDayTitle @Composable get() = if (isAr) "إنهاء اليوم؟" else "End Day?"
    val weightEndDayMsg @Composable get() = if (isAr) "سيؤدي هذا إلى حفظ سعراتك الحرارية الحالية في السجل وإعادة تعيين جميع العدادات إلى 0 للغد" else "This will save your current calories to history and reset all counters to 0 for tomorrow"
    val weightYesEndDay @Composable get() = if (isAr) "نعم، أنهِ اليوم" else "Yes, End Day"
    val weightEndDayReset @Composable get() = if (isAr) "إنهاء اليوم وإعادة التعيين" else "End Day & Reset"
    val weightGoalReachedTitle @Composable get() = if (isAr) "تم الوصول للهدف!" else "Goal Reached!"
    val weightGoalReachedMsg @Composable get() = if (isAr) "لقد وصلت إلى وزنك المستهدف. حدد هدفًا جديدًا!" else "You hit your target weight. Set a new Target!"
    val weightAwesomeBtn @Composable get() = if (isAr) "رائع!" else "Awesome!"
    fun getWeightGoalSetMsg(isAr: Boolean) = if (isAr) "تم تحديد الوزن المستهدف" else "Weight Goal set"

    /** Navigation Activity & Navigation Top Bar **/
    val navNearbyLocations @Composable get() = if (isAr) "الأماكن القريبة" else "Nearby Locations"
    val navInfoTitle @Composable get() = if (isAr) "معلومة" else "Info"
    val navInfoMsg @Composable get() = if (isAr) "تعمل خاصية الملاحة حاليًا في طرابلس فقط" else "Navigation is currently only available in Tripoli"
    val navLocationDisabled @Composable get() = if (isAr) "الموقع مغلق" else "Location is Disabled"
    val navLocationDisabledDesc @Composable get() = if (isAr) "نحتاج إلى موقعك لنعثر على أفضل الأماكن القريبة منك. يرجى تشغيل نظام تحديد المواقع (GPS) للمتابعة" else "We need your location to find the best places near you. Please turn on your GPS to continue"
    val navEnableLocation @Composable get() = if (isAr) "تفعيل الموقع" else "Enable Location"
    val navExploreArea @Composable get() = if (isAr) "استكشف منطقتك" else "Explore Your Area"
    val navGymsTitle @Composable get() = if (isAr) "صالات القوة البدنية" else "Gyms & Fitness"
    val navGymsSubtitle @Composable get() = if (isAr) "الصالات الرياضية والكروسفت" else "Gyms & CrossFit"
    val navFoodTitle @Composable get() = if (isAr) "مطاعم صحية" else "Healthy Food"
    val navFoodSubtitle @Composable get() = if (isAr) "مطاعم الأغذية الصحية" else "Healthy food restaurants"
    val navSuppsTitle @Composable get() = if (isAr) "المكملات الغذائية" else "Supplements"
    val navSuppsSubtitle @Composable get() = if (isAr) "محلات البروتين والتغذية" else "Protein & nutrition shops"
    val navDietitiansTitle @Composable get() = if (isAr) "أخصائيو التغذية" else "Dietitians"
    val navDietitiansSubtitle @Composable get() = if (isAr) "أطباء وعيادات التغذية" else "Nutritionists & clinics"
    val navProgress @Composable get() = if (isAr) "جاري تحديد موقعك..." else "Finding your location…"
    val navNoPlaces @Composable get() = if (isAr) "لم يتم العثور على أي أماكن في نطاق 15 كيلومترًا" else "No places found within 15 km"
    val navRetry @Composable get() = if (isAr) "إعادة المحاولة" else "Retry"

    /** Gallery Activity & Gallery Functions **/
    val galleryTitle @Composable get() = if (isAr) "صور التقدم" else "Progress Photos"
    val galleryNoPhotos @Composable get() = if (isAr) "لا توجد صور بعد" else "No photos yet"
    val galleryHistory @Composable get() = if (isAr) "السجل" else "History"
    val galleryCompareInstruction @Composable get() = if (isAr) "اختر صورتين للمقارنة" else "Select 2 to compare"
    val galleryBefore @Composable get() = if (isAr) "قبل" else "BEFORE"
    val galleryAfter @Composable get() = if (isAr) "بعد" else "AFTER"
    val galleryAddPhoto @Composable get() = if (isAr) "إضافة صورة" else "Add Photo"
    val galleryTakePic @Composable get() = if (isAr) "التقاط صورة" else "Take a picture"
    val galleryFromGallery @Composable get() = if (isAr) "المعرض" else "Gallery"
    val galleryLabelBefore @Composable get() = if (isAr) "قبل" else "Before"
    val galleryLabelAfter @Composable get() = if (isAr) "بعد" else "After"
    val gallerySelect @Composable get() = if (isAr) "اختر..." else "Select..."
    val galleryDeleteTitle @Composable get() = if (isAr) "حذف الصورة" else "Delete Photo"
    val galleryDeleteMsg @Composable get() = if (isAr) "هل أنت متأكد أنك تريد حذف هذه الصورة؟ لا يمكن التراجع عن هذا الإجراء" else "Are you sure you want to delete this photo? This action cannot be undone"
    @Composable fun gallerySelectedCount(count: Int) = if (isAr) "تم اختيار $count" else "$count selected"
    val galleryMaxLimitReached @Composable get() = if (isAr) "لقد وصلت إلى الحد الأقصى (4 صور) يرجى حذف صورة لإضافة صورة جديدة" else "Maximum limit of 4 photos reached. Please delete a photo to add a new one."

    /** About Activity & About Functions **/
    val aboutDevelopedBy @Composable get() = if (isAr) "تم التطوير والتصميم بواسطة" else "Developed & Designed by"
    val aboutFollowDev @Composable get() = if (isAr) "تابع المطور" else "Follow The Developer"
    val aboutText @Composable get() = if (isAr) "يستخدم تطبيق Coach 360 تقنية الذكاء الاصطناعي المتطورة لتتبع السعرات الحرارية التي تتناولها والتعرف على طعامك من خلال الصور، كما يقدم لك تقارير ذكية حول قياساتك الجسدية ويوفر لك تمارين شاملة لجميع أجزاء الجسم." else "Coach 360 uses advanced AI to track your calories and to recognize your food from photos and it will provide you intelligent reports about your inbody papers and it will give you full body workouts."

    /** FoodReminderWorker & WeightReminderWorker (Non-Composable Contexts) **/
    fun getFoodReminderChannelName(isAr: Boolean) = if (isAr) "تذكيرات الطعام" else "Food Reminders"
    fun getFoodReminderTitle(isAr: Boolean) = if (isAr) "تتبع الطعام 🍎" else "Food Tracker 🍎"
    fun getFoodReminderTemplates(isAr: Boolean): List<String> = if (isAr) listOf(
        "عندك %d سعرة حرارية مسجلة اليوم. تعال سجل كان كليت!",
        "فحص الطاقة! أنت عندك %d سعرة حرارية. ما تنساش تسجيل وجبتك الأخيرة.",
        "خليك في المسار الصحيح! المجموع اليوم: %d سعرة حرارية. أقرب جاي و حدث ماكلتك!",
        "أهلا! انت مسجل %d سعرة حرارية لعند توا. حافظ على دقة إحصاءاتك!",
        "فحص الهدف: تم تسجيل %d سعرة حرارية. فاتاتك وجبة خفيفة؟ سجلها توا!"
    ) else listOf(
        "You have %d calories logged today. Come log some food!",
        "Fuel check! You're at %d kcal. Don't forget to track your latest meal.",
        "Stay on track! Total today: %d calories. Time to update your log!",
        "Hey! You've logged %d kcal so far. Keep your stats accurate!",
        "Goal Check: %d calories recorded. Did you miss a snack? Log it now!"
    )
    fun getWeightReminderChannelName(isAr: Boolean) = if (isAr) "تذكيرات الوزن" else "Weight Reminders"
    fun getWeightReminderTitle(isAr: Boolean) = if (isAr) "فحص الوزن ⚖️💪" else "Weight Check ⚖️💪"
    fun getWeightReminderMessage(isAr: Boolean) = if (isAr) "اليوم يوم الميزان!! تعال قيس وزنك." else "The Weighing day has arrived! Come weigh yourself."

    /** 3D Body Activity & Related Components **/
    val bodyTitle @Composable get() = if (isAr) "المجسم البشري" else "3D Body"
    val bodyResetModel @Composable get() = if (isAr) "إعادة ضبط المجسم" else "Reset Model"
    val bodyShowExercise @Composable get() = if (isAr) "عرض التمارين" else "Show Exercise"
    val bodyPrev @Composable get() = if (isAr) "السابق" else "Prev"
    val bodyNext @Composable get() = if (isAr) "التالي" else "Next"
    val bodyTableExercises @Composable get() = if (isAr) "التمارين" else "Exercises"
    val bodyTableDays @Composable get() = if (isAr) "الأيام" else "Days"
    val bodyTableTarget @Composable get() = if (isAr) "العضلة" else "Target"
    val bodyTableSets @Composable get() = if (isAr) "المجموعات" else "Sets"
    val bodyFavoriteWorkoutsTitle @Composable get() = if (isAr) "التمارين المفضلة" else "Favorite Workouts"
    val bodyNoFavorites @Composable get() = if (isAr) "لا توجد تمارين مفضلة بعد" else "No favorite workouts yet!"
    val bodyUnknownMuscle @Composable get() = if (isAr) "عضلة غير معروفة" else "Unknown Muscle"
    val bodyNoPreview @Composable get() = if (isAr) "لا يوجد عرض" else "No Preview"

    @Composable
    fun getMuscleDisplayName(id: String) = when(id) {
        "chest" -> if (isAr) "الصدر" else "Chest"
        "bie_tri", "bie_tri_l", "bie_tri_r" -> if (isAr) "الباي والتراي" else "Biceps & Triceps"
        "forearm", "forearm_l", "forearm_r" -> if (isAr) "الساعد" else "Forearms"
        "shoulder", "shoulder_l", "shoulder_r" -> if (isAr) "الكتف" else "Shoulders"
        "traps" -> if (isAr) "الترابيس والرقبة" else "Traps & Neck"
        "core" -> if (isAr) "البطن والخواصر" else "Core"
        "frontlegs" -> if (isAr) "الفخذ الأمامي" else "Front Legs"
        "upperback" -> if (isAr) "الظهر العلوي" else "Upper Back"
        "lowerback" -> if (isAr) "الظهر السفلي" else "Lower Back"
        "glutes" -> if (isAr) "الجلوتس" else "Glutes"
        "hamstrings" -> if (isAr) "الفخذ الخلفي" else "Hamstrings"
        "calves" -> if (isAr) "عضلة السمانة" else "Calves"
        else -> id
    }

    /** Edit Profile **/
    val editProfileTapToChangePhoto @Composable get() = if (isAr) "اضغط لتغيير الصورة" else "Tap to change photo"
    val editProfilePersonalDetails @Composable get() = if (isAr) "البيانات الشخصية" else "PERSONAL DETAILS"
    val editProfileUsername @Composable get() = if (isAr) "اسم المستخدم" else "Username"
    val editProfileGoalsLifestyle @Composable get() = if (isAr) "الأهداف وأسلوب الحياة" else "GOALS & LIFESTYLE"
    val editProfileCurrentGoal @Composable get() = if (isAr) "الهدف الحالي" else "Current Goal"
    val editProfileActivityLevel @Composable get() = if (isAr) "مستوى النشاط" else "Activity Level"
    val editProfileSaveChanges @Composable get() = if (isAr) "حفظ التغييرات" else "Save Changes"
    val editProfileSelectGender @Composable get() = if (isAr) "اختر الجنس" else "Select Gender"
    val editProfileSelectGoal @Composable get() = if (isAr) "اختر الهدف" else "Select Goal"
    val editProfileUpdated @Composable get() = if (isAr) "تم تحديث الملف الشخصي!" else "Profile Updated!"

    // Mappers for storing English keys in Database but displaying Arabic to User
    @Composable
    fun getGenderDisplayName(gender: String) = when (gender) {
        "Male" -> if (isAr) "ذكر" else "Male"
        "Female" -> if (isAr) "أنثى" else "Female"
        else -> gender
    }

    @Composable
    fun getGoalDisplayName(goal: String) = when (goal) {
        "Lose Weight" -> if (isAr) "خسارة الوزن" else "Lose Weight"
        "Bulk Up" -> if (isAr) "زيادة الوزن" else "Bulk Up"
        "Maintain Weight" -> if (isAr) "الحفاظ على الوزن" else "Maintain Weight"
        else -> goal
    }

    @Composable
    fun getActivityLevelDisplayName(level: String) = when (level) {
        "Sedentary" -> if (isAr) "خامل" else "Sedentary"
        "Light" -> if (isAr) "خفيف النشاط" else "Light"
        "Moderate" -> if (isAr) "متوسط النشاط" else "Moderate"
        "Very Active" -> if (isAr) "نشط جدًا" else "Very Active"
        "Extra Active" -> if (isAr) "نشط للغاية" else "Extra Active"
        else -> level
    }

    /** Notifications **/
    val notifGeneral @Composable get() = if (isAr) "عام" else "General"
    val notifActive @Composable get() = if (isAr) "نشط" else "Active"
    val notifDisabled @Composable get() = if (isAr) "معطل" else "Disabled"
    val notifTracking @Composable get() = if (isAr) "التتبع" else "Tracking"
    val notifWeightCheckIn @Composable get() = if (isAr) "تسجيل الوزن" else "Weight Check-in"
    @Composable fun notifWeightActiveSub(days: Int) = if (isAr) "نشط (كل $days يوم)" else "Active (Every $days day)"
    val notifTestingZone @Composable get() = if (isAr) "منطقة الاختبار" else "Testing Zone"
    val notifTestFoodMsg @Composable get() = if (isAr) "رسالة فحص الطعام" else "Test Food Msg"
    val notifTestWeightMsg @Composable get() = if (isAr) "رسالة فحص الوزن" else "Test Weight Msg"
    val notifAppNotifications @Composable get() = if (isAr) "إشعارات التطبيق" else "App Notifications"
    val notifFoodReminderDesc @Composable get() = if (isAr) "جعل التطبيق يذكرك بوجباتك" else "Making the app remind you to resume your food intake."
    val notifEnable @Composable get() = if (isAr) "تفعيل" else "Enable"
    val notifClose @Composable get() = if (isAr) "إغلاق" else "Close"
    val notifWeightRemindersDesc @Composable get() = if (isAr) "تذكيرك بوزن نفسك، اختر بعد كم يوم تريد أن يتم تذكيرك" else "Remind you to weight yourself, Choose after how many days you want to be reminded"
    val notifDaysLabel @Composable get() = if (isAr) "الأيام" else "Days"
    val notifSaveAndUpdate @Composable get() = if (isAr) "حفظ وتحديث" else "Save & Update"
    @Composable fun notifUpdatedToDays(days: Int) = if (isAr) "تم التحديث إلى $days أيام" else "Updated to $days days"

    /** InBody Screen **/
    val inbodyTitle @Composable get() = if (isAr) "أوراق InBody" else "InBody Papers"
    val inbodyPutPaper @Composable get() = if (isAr) "ضع الورقة هنا" else "Put the paper here"
    val inbodyDescription @Composable get() = if (isAr) "قم بتحميل أو مسح أوراق InBody لتتبع جسمك" else "Upload or scan your InBody papers to track your body"
    val inbodyUploadPhoto @Composable get() = if (isAr) "تحميل صورة" else "Upload Photo"
    val inbodyScanPaper @Composable get() = if (isAr) "مسح الورقة" else "Scan Paper"
    val inbodyAiReportTitle @Composable get() = if (isAr) "تقرير InBody الذكي" else "InBody AI Report"
    val inbodySaveReport @Composable get() = if (isAr) "حفظ التقرير" else "Save Report"
    val inbodyReportSaved @Composable get() = if (isAr) "تم حفظ التقرير" else "Report Saved"
    val inbodyChoosePaper @Composable get() = if (isAr) "اختر الورقة" else "Choose The Paper"
    val inbodySelectImageDesc @Composable get() = if (isAr) "اختر صورة لتحليلها بالذكاء الاصطناعي، أو قم بتحميل صورة جديدة" else "Select an image to analyze with AI, or upload a new one"
    val inbodyUploadNewImage @Composable get() = if (isAr) "تحميل صورة جديدة" else "Upload New Image"
    val inbodyOrSelectImage @Composable get() = if (isAr) " أو اختر صورة " else " OR SELECT IMAGE "
    val inbodyNotValidPaper @Composable get() = if (isAr) "لا يبدو أن هذه ورقة InBody" else "This does not appear to be an InBody Paper"
    val inbodyAnalysisFailed @Composable get() = if (isAr) "فشل التحليل. يرجى المحاولة مرة أخرى" else "Analysis failed. Please try again"

    /** AI Workout Planner **/
    val plannerTitle @Composable get() = if (isAr) "مخطط التمارين" else "AI Workout Planner"
    val plannerTrainingDays @Composable get() = if (isAr) "أيام التدريب في الأسبوع" else "Training Days per Week"
    val plannerDaysSuffix @Composable get() = if (isAr) "أيام" else "days"
    val plannerExercisesPerDay @Composable get() = if (isAr) "التمارين في اليوم" else "Exercises per Day"
    val plannerExercisesSuffix @Composable get() = if (isAr) "تمارين" else "exercises"
    val plannerRoutineSplit @Composable get() = if (isAr) "تقسيم الجدول" else "Routine Split"
    val plannerGenerateWorkout @Composable get() = if (isAr) "توليد التمارين" else "Generate Workout"
    val plannerResetPlan @Composable get() = if (isAr) "إعادة تعيين" else "Reset Plan"
    val plannerSaveTable @Composable get() = if (isAr) "حفظ الجدول" else "Save Table"
    val plannerImageSaved @Composable get() = if (isAr) "تم حفظ الصورة" else "Image Saved"
    val plannerGeneratePlanFailed @Composable get() = if (isAr) "فشل توليد الخطة. يرجى المحاولة مرة أخرى." else "Failed to generate plan. Please try again."

    // Workout Routine Splits display name mapping
    @Composable
    fun getSplitName(split: String) = when (split) {
        "Arnold Split" -> if (isAr) "أرنولد سبليت" else "Arnold Split"
        "Push-Pull-Legs (PPL)" -> if (isAr) "دفع-سحب-أرجل (PPL)" else "Push-Pull-Legs (PPL)"
        "Upper-Lower Split" -> if (isAr) "علوي-سفلي" else "Upper-Lower Split"
        "Full Body Split" -> if (isAr) "جسم كامل" else "Full Body Split"
        else -> split
    }
    @Composable
    fun getSplitDescription(split: String) = when (split) {
        "Arnold Split" -> if (isAr) "صدر وظهر، أكتاف وذراعين، الأرجل" else "Chest & Back, Shoulders & Arms, Legs"
        "Push-Pull-Legs (PPL)" -> if (isAr) "عضلات الدفع، عضلات السحب، الأرجل" else "Push muscles, Pull muscles, Legs"
        "Upper-Lower Split" -> if (isAr) "الجزء العلوي والسفلي بالتناوب" else "Upper body, Lower body alternating"
        "Full Body Split" -> if (isAr) "تمارين للجسم كامل في كل حصة" else "Complete body each session"
        else -> ""
    }

    /** Gyms Screen **/
    val gymsExpired @Composable get() = if (isAr) "منتهي الصلاحية" else "Expired"
    val gymsCancelSub @Composable get() = if (isAr) "إلغاء الاشتراك" else "Cancel Subscription"
    val gymsChoosePlan @Composable get() = if (isAr) "اختر خطتك" else "Choose Your Plan"
    val gymsSelectSubDesc @Composable get() = if (isAr) "اختر اشتراكًا لتفعيل دخول الصالة الرياضية عبر NFC." else "Select a membership to activate NFC gym access."
    val gymsAccess24h @Composable get() = if (isAr) "دخول لمدة 24 ساعة" else "Access for 24 Hours"
    val gymsSelectPaymentMethod @Composable get() = if (isAr) "اختر طريقة الدفع" else "Select Payment Method"
    val gymsStatusLabel @Composable get() = if (isAr) "الحالة" else "Status"
    val gymsDaysLeft @Composable get() = if (isAr) "يوم متبقي" else "days left"
    val gymsPlanLabel @Composable get() = if (isAr) "الاشتراك" else "Plan"
    val gymsMemberLabel @Composable get() = if (isAr) "العضو" else "Member"
    val gymsCancelModalTitle @Composable get() = if (isAr) "إلغاء الاشتراك الخاص بك؟" else "Cancel your subscription?"
    val gymsCancelModalBody @Composable get() = if (isAr) "ستفقد صلاحية الدخول إلى النادي الرياضي عند انتهاء اشتراكك. لا يمكن التراجع عن هذا الإجراء" else "You'll lose gym access when your subscription expires. This action can't be undone"
    val gymsKeepPlan @Composable get() = if (isAr) "رجوع" else "Go Back"
    val gymsYesCancel @Composable get() = if (isAr) "نعم" else "Yes"
    val gymsCancelSuccess @Composable get() = if (isAr) "تم إلغاء الاشتراك" else "Subscription cancelled"

    @Composable
    fun gymsAccessDays(days: Int) = if (isAr) "دخول لمدة $days يوم" else "Access for $days Days"
    @Composable
    fun getSubTypeName(name: String) = when (name) {
        "1 Day Pass" -> if (isAr) "اشتراك يوم واحد" else "1 Day Pass"
        "1 Month Pass" -> if (isAr) "اشتراك شهر واحد" else "1 Month Pass"
        "3 Months Pass" -> if (isAr) "اشتراك 3 أشهر" else "3 Months Pass"
        "10 Seconds Test" -> if (isAr) "اختبار 10 ثوانٍ" else "10 Seconds Test"
        else -> name
    }

    @Composable
    fun getSubPrice(price: String) = when (price) {
        "10 LYD" -> if (isAr) "10 د.ل" else "10 LYD"
        "120 LYD" -> if (isAr) "120 د.ل" else "120 LYD"
        "320 LYD" -> if (isAr) "320 د.ل" else "320 LYD"
        "1 LYD" -> if (isAr) "1 د.ل" else "1 LYD"
        else -> price
    }

    @Composable
    fun getPaymentMethodName(name: String) = when (name) {
        "Pay with Libyan" -> if (isAr) "رصيد ليبيانا" else "Pay with Libyan"
        "Pay with Almadar" -> if (isAr) "رصيد المدار" else "Pay with Almadar"
        "Pay with Card" -> if (isAr) "البطاقة المصرفية" else "Pay with Card"
        "Pay with Cash" -> if (isAr) "الدفع نقداً" else "Pay with Cash"
        else -> name
    }

    fun getGymsPurchaseSuccess(isAr: Boolean) = if (isAr) "تمت عملية الشراء بنجاح!" else "Purchase Successful!"
    fun getGymsServerError(code: Int, isAr: Boolean) = if (isAr) "خطأ في الخادم: $code" else "Server Error: $code"
    fun getGymsNetworkError(isAr: Boolean) = if (isAr) "خطأ في الشبكة. تحقق من الاتصال بالإنترنت." else "Network Error. Check Internet."
}
