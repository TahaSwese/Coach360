package com.example.coach360.data.body

import com.example.coach360.R


object BodyRepository {
    fun getMuscle(id: String): MuscleGroup? {
        return getAllMuscles().find { it.id == id }
    }

    @Suppress("SpellCheckingInspection")
    fun getAllMuscles(): List<MuscleGroup> {
        return listOf(

            //   FRONT BODY   \\    Exercise("","",R.drawable.)

            MuscleGroup(
                id = "traps",
                name = "Traps & Neck",
                type = BodyViewType.FRONT,
                exercises = listOf(
                    Exercise("Dumbbell Shrugs","قف منتصبًا مع حمل دمبلين، اسحب لوحي كتفيك لأعلى، واضغط لمدة ثانية واحدة في الأعلى", R.drawable.dumbbell_shrugs),
                    Exercise("Barbell Upright Row", "أمسك بالبار بقبضة مزدوجة علوية بعرض الكتفين تقريبًا، وارفع مرفقيك بشكل مستقيم نحو السقف. حاول أن تجعل البار يصل إلى مستوى الذقن أو أعلى قليلاً.",R.drawable.dumbbell_upright_row),
                    Exercise("Smith Machine Standing Shrugs","ضع البار على عارضة سفلية بحيث تكون ذراعيك ممدودتين بالكامل وظهرك مستقيماً عند الإمساك به. امسك البار ببعرض الكتفين، وارفعه بكتفيك، وتوقف للحظة في وضع الانقباض. ثم أنزل البار ببطء إلى وضع البداية.",R.drawable.smith_machine_standing_shrugs),
                    Exercise("Cable Silverback Shrug","استخدم ملحق للبار. يجب ضبط الكابل على أدنى مستوى. قف مع حمل الملحق في يدك، ثم ارجع خطوتين للخلف مع التأكد من وقوفك بشكل مستقيم وعدم ميلك للخلف. اسحب لوحي كتفيك للخلف ثم ادفعهما للأمام للعودة إلى وضع البداية.",R.drawable.cable_silverback_shrugs),
                    Exercise("Cable Upright Row","استخدم مقبضًا مع تثبيت الكابل في أسفل الجهاز. اسحب مرفقيك لأعلى باتجاه السقف حتى يصبح المقبض أسفل ذقنك مباشرةً، ثم مدّهما حتى يصبح مرفقيك ممدودين بالكامل.",R.drawable.cable_upright_row)
                )
            ),
            MuscleGroup(
                id = "chest",
                name = "Chest",
                type = BodyViewType.FRONT,
                exercises = listOf(
                    Exercise("Push Ups", "حافظ على استقامة ظهرك، واخفض صدرك نحو الأرض"),
                    Exercise("Bench Press", "استلقِ على المقعد، وادفع القضيب للأعلى")
                )
            ),
            MuscleGroup(
                id = "shoulders",
                name = "Shoulders",
                type = BodyViewType.FRONT,
                exercises = listOf(
                    Exercise("Push Ups", "حافظ على استقامة ظهرك، واخفض صدرك نحو الأرض"),
                )
            ),
            MuscleGroup(
                id = "biceps",
                name = "Biceps & Triceps",
                type = BodyViewType.FRONT,
                exercises = listOf(
                    Exercise("Dumbbell Curls", "قم بتمرين ثني الذراعين بالوزن مع تثبيت المرفقين")
                )
            ),
            MuscleGroup(
                id = "core",
                name = "Core",
                type = BodyViewType.FRONT,
                exercises = listOf(
                    Exercise("Dumbbell Curls", "قم بتمرين ثني الذراعين بالوزن مع تثبيت المرفقين")
                )
            ),
            MuscleGroup(
                id = "forearms",
                name = "Forearms",
                type = BodyViewType.FRONT,
                exercises = listOf(
                    Exercise("Dumbbell Curls", "قم بتمرين ثني الذراعين بالوزن مع تثبيت المرفقين")
                )
            ),
            MuscleGroup(
                id = "frontlegs",
                name = "Front Legs",
                type = BodyViewType.FRONT,
                exercises = listOf(
                    Exercise("Dumbbell Curls", "قم بتمرين ثني الذراعين بالوزن مع تثبيت المرفقين")
                )
            ),

            //   BACK BODY   \\

            MuscleGroup(
                id = "upperback",
                name = "Upper Back (Lats)",
                type = BodyViewType.BACK,
                exercises = listOf(
                    Exercise("Pull Ups", "تعلق على العارضة، واسحب ذقنك فوقها"),
                    Exercise("Rows", "تمارين التجديف المنحني بالبار")
                )
            ),
            MuscleGroup(
                id = "lowerback",
                name = "Lower Back",
                type = BodyViewType.BACK,
                exercises = listOf(
                    Exercise("Pull Ups", "تعلق على العارضة، واسحب ذقنك فوقها"),
                    Exercise("Rows", "تمارين التجديف المنحني بالبار")
                )
            ),
            MuscleGroup(
                id = "glutes",
                name = "Glutes",
                type = BodyViewType.BACK,
                exercises = listOf(
                    Exercise("Pull Ups", "تعلق على العارضة، واسحب ذقنك فوقها"),
                    Exercise("Rows", "تمارين التجديف المنحني بالبار")
                )
            ),
            MuscleGroup(
                id = "backlegs",
                name = "Back Legs",
                type = BodyViewType.BACK,
                exercises = listOf(
                    Exercise("Pull Ups", "تعلق على العارضة، واسحب ذقنك فوقها"),
                    Exercise("Rows", "تمارين التجديف المنحني بالبار")
                )
            ),
            MuscleGroup(
                id = "calves",
                name = "Calf Muscle",
                type = BodyViewType.BACK,
                exercises = listOf(
                    Exercise("Pull Ups", "تعلق على العارضة، واسحب ذقنك فوقها"),
                    Exercise("Rows", "تمارين التجديف المنحني بالبار")
                )
            ),
        )
    }
}