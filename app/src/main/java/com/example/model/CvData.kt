package com.example.model

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class CvEducation(
    val degree: String = "",
    val school: String = "",
    val gradYear: String = ""
)

data class CvExperience(
    val title: String = "",
    val company: String = "",
    val duration: String = "",
    val responsibilities: String = ""
)

data class CvSkill(
    val name: String = "",
    val level: Float = 0.8f // 0.0 to 1.0 (for progress indicator)
)

data class CvLanguage(
    val name: String = "",
    val proficiency: String = "", // e.g. "اللغة الأم", "ممتاز"
    val level: Int = 5 // 1 to 5 dots
)

data class CvData(
    val id: Long = 0,
    val title: String = "سيرتي الذاتية الجديدة",
    val name: String = "",
    val jobTitle: String = "",
    val summary: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val website: String = "",
    val imageUri: String? = null,
    val templateId: String = "template_blue", // template_blue, template_minimal, template_modern
    
    val education: List<CvEducation> = emptyList(),
    val experience: List<CvExperience> = emptyList(),
    val skills: List<CvSkill> = emptyList(),
    val languages: List<CvLanguage> = emptyList(),
    val additionalInfo: List<String> = emptyList(),
    val lastModified: Long = System.currentTimeMillis()
) {
    companion object {
        private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        
        private val educationListType = Types.newParameterizedType(List::class.java, CvEducation::class.java)
        private val experienceListType = Types.newParameterizedType(List::class.java, CvExperience::class.java)
        private val skillListType = Types.newParameterizedType(List::class.java, CvSkill::class.java)
        private val languageListType = Types.newParameterizedType(List::class.java, CvLanguage::class.java)
        private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)

        private val eduAdapter = moshi.adapter<List<CvEducation>>(educationListType)
        private val expAdapter = moshi.adapter<List<CvExperience>>(experienceListType)
        private val skillAdapter = moshi.adapter<List<CvSkill>>(skillListType)
        private val langAdapter = moshi.adapter<List<CvLanguage>>(languageListType)
        private val strAdapter = moshi.adapter<List<String>>(stringListType)

        fun createSampleCv(): CvData {
            return CvData(
                title = "السيرة الذاتية التجريبية (عمر ظافر)",
                name = "عمر ظافر يوسف",
                jobTitle = "كاسب / موظف مبيعات",
                summary = "أسعى للحصول على فرصة عمل مناسبة أطور من خلالها مهاراتي العملية، وأكتسب خبرة جديدة، وأكون عنصراً فعالاً في بيئة عمل احترافية تساهم في تحقيق النجاح.",
                phone = "07821049988",
                email = "ma8700809@gmail.com",
                address = "مجمع الفارس العربي",
                website = "github.com/omar-zafer",
                templateId = "template_blue",
                education = listOf(
                    CvEducation("الدراسة المتوسطة", "متوسطة المجمع المسائية", "2020")
                ),
                experience = listOf(
                    CvExperience(
                        title = "المسمى الوظيفي: كاسب",
                        company = "مجمع الفارس العربي",
                        duration = "حتى الآن",
                        responsibilities = "التعامل المباشر مع الزبائن وتقديم الخدمة.\nتنفيذ عمليات البيع واستلام النقود بدقة.\nتنظيم وترتيب البضائع داخل المحل.\nالحفاظ على نظافة وترتيب مكان العمل.\nمتابعة المخزون والتأكد من توفر المنتجات."
                    )
                ),
                skills = listOf(
                    CvSkill("مهارات تواصل قوية مع الزبائن", 0.9f),
                    CvSkill("العمل ضمن فريق", 0.95f),
                    CvSkill("تحمل ضغط العمل", 0.85f),
                    CvSkill("سرعة التعلم واكتساب المهارات", 0.9f),
                    CvSkill("إدارة الوقت بشكل جيد", 0.8f),
                    CvSkill("الالتزام والانضباط في العمل", 0.95f),
                    CvSkill("التعامل مع النقد والحسابات البسيطة", 0.85f),
                    CvSkill("اللباقة وحسن التعامل", 0.9f),
                    CvSkill("حل المشكلات واتخاذ القرار", 0.8f),
                    CvSkill("تنظيم وترتيب العمل", 0.85f),
                    CvSkill("استخدام الحاسوب (أساسيات)", 0.7f)
                ),
                languages = listOf(
                    CvLanguage("العربية", "اللغة الأم", 5)
                ),
                additionalInfo = listOf(
                    "القدرة على العمل في بيئة ديناميكية.",
                    "الالتزام بالمواعيد والانضباط في العمل.",
                    "الرغبة في تطوير الذات والتعلم المستمر.",
                    "الجاهزية للعمل الفوري."
                )
            )
        }

        // Serialization
        fun serializeEducation(list: List<CvEducation>): String = eduAdapter.toJson(list)
        fun deserializeEducation(json: String): List<CvEducation> = eduAdapter.fromJson(json) ?: emptyList()

        fun serializeExperience(list: List<CvExperience>): String = expAdapter.toJson(list)
        fun deserializeExperience(json: String): List<CvExperience> = expAdapter.fromJson(json) ?: emptyList()

        fun serializeSkills(list: List<CvSkill>): String = skillAdapter.toJson(list)
        fun deserializeSkills(json: String): List<CvSkill> = skillAdapter.fromJson(json) ?: emptyList()

        fun serializeLanguages(list: List<CvLanguage>): String = langAdapter.toJson(list)
        fun deserializeLanguages(json: String): List<CvLanguage> = langAdapter.fromJson(json) ?: emptyList()

        fun serializeAdditional(list: List<String>): String = strAdapter.toJson(list)
        fun deserializeAdditional(json: String): List<String> = strAdapter.fromJson(json) ?: emptyList()
    }
}
