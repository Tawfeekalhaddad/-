package com.example.data.local

import com.example.data.local.dao.CharityDao
import com.example.data.local.entity.*
import com.example.data.security.SecurityHelper

object DatabaseInitializer {

    suspend fun populateInitialData(dao: CharityDao) {
        if (dao.getUserCount() > 0) return

        // 1. Initial Users
        val adminSalt = SecurityHelper.generateSalt()
        val adminHash = SecurityHelper.hashPassword("admin123", adminSalt)

        val managerSalt = SecurityHelper.generateSalt()
        val managerHash = SecurityHelper.hashPassword("manager123", managerSalt)

        val dataEntrySalt = SecurityHelper.generateSalt()
        val dataEntryHash = SecurityHelper.hashPassword("entry123", dataEntrySalt)

        val viewerSalt = SecurityHelper.generateSalt()
        val viewerHash = SecurityHelper.hashPassword("viewer123", viewerSalt)

        val adminUser = UserEntity(
            id = 1,
            name = "الأستاذ / عبد الرحمن السيد (مدير عام الجمعية)",
            email = "admin@khairbaladna.org",
            phone = "01012345678",
            passwordHash = adminHash,
            salt = adminSalt,
            role = "SUPER_ADMIN",
            status = "ACTIVE",
            mustChangePassword = true,
            createdAt = System.currentTimeMillis() - 86400000L * 30
        )

        val managerUser = UserEntity(
            id = 2,
            name = "د. فاطمة الزهراء محمود (مديرة المساعدات والبحث الاجتماعي)",
            email = "fatima@khairbaladna.org",
            phone = "01198765432",
            passwordHash = managerHash,
            salt = managerSalt,
            role = "MANAGER",
            status = "ACTIVE",
            mustChangePassword = false,
            createdAt = System.currentTimeMillis() - 86400000L * 25
        )

        val dataEntryUser = UserEntity(
            id = 3,
            name = "أ. حسام الدين خالد (مسؤول إدخال البيانات والتوثيق)",
            email = "hossam@khairbaladna.org",
            phone = "01234567890",
            passwordHash = dataEntryHash,
            salt = dataEntrySalt,
            role = "DATA_ENTRY",
            status = "ACTIVE",
            mustChangePassword = false,
            createdAt = System.currentTimeMillis() - 86400000L * 20
        )

        val viewerUser = UserEntity(
            id = 4,
            name = "م. إبراهيم فؤاد (عضو مجلس إدارة - مراقب مالي)",
            email = "ibrahim@khairbaladna.org",
            phone = "01055556666",
            passwordHash = viewerHash,
            salt = viewerSalt,
            role = "VIEWER",
            status = "ACTIVE",
            mustChangePassword = false,
            createdAt = System.currentTimeMillis() - 86400000L * 15
        )

        dao.insertUser(adminUser)
        dao.insertUser(managerUser)
        dao.insertUser(dataEntryUser)
        dao.insertUser(viewerUser)

        // 2. 16 Dynamic Aid Sections
        val sections = listOf(
            AidSectionEntity(1, "SEC-FIN", "المساعدات المالية الشهرية", "رواتب دورية للأسر الأشد احتياجاً والأرامل وكبار السن", "wallet", true, 250000.0, 185000.0, 48),
            AidSectionEntity(2, "SEC-MED", "العلاج والعمليات الجراحية", "توفير الأدوية الشهرية للأمراض المزمنة، وتغطية تكاليف العمليات الجراحية والأشعة", "medical", true, 400000.0, 310000.0, 62),
            AidSectionEntity(3, "SEC-FOOD", "السلال والطرود الغذائية", "توزيع كراتين المواد التموينية واللحوم والدواجن بشكل شهري وموسمي", "food", true, 180000.0, 140000.0, 115),
            AidSectionEntity(4, "SEC-ORPH", "كفالة ورعاية الأيتام", "كفالات شهرية نقدية وتعليمية ونفسية للأطفال الأيتام حتى سن الرشد", "orphan", true, 150000.0, 120000.0, 34),
            AidSectionEntity(5, "SEC-MARR", "تيسير زواج الفتيات اليتيمات", "تجهيز العرائس من الأيتام بالأجهزة الأساسية والمستلزمات المنزلية", "marriage", true, 200000.0, 160000.0, 18),
            AidSectionEntity(6, "SEC-APPL", "الأجهزة الكهربائية والمنزلية", "توفير ثلاجات وغسالات وبوتاجازات للأسر ذات البيوت غير المجهزة", "appliances", true, 120000.0, 85000.0, 22),
            AidSectionEntity(7, "SEC-RENT", "سداد الإيجارات المتأخرة", "حماية الأسر المتعثرة من الطرد وسداد متأخرات الإيجار السكني", "rent", true, 90000.0, 72000.0, 16),
            AidSectionEntity(8, "SEC-CLOTH", "كسوة الشتاء والملابس", "توزيع معاطف وبطاطين الشتاء وكسوة العيدين للأطفال والأسر", "clothing", true, 80000.0, 65000.0, 85),
            AidSectionEntity(9, "SEC-DEBT", "فك كرب الغارمين والغارمات", "سداد ديون الأحكام القضائية البسيطة وإعادة الأمهات والآباء لأبنائهم", "debt", true, 300000.0, 240000.0, 12),
            AidSectionEntity(10, "SEC-EDU", "كفالة طلاب العلم والتعليم", "سداد المصروفات الدراسية والجامعية وتوفير الحقائب والأدوات المدرسية", "school", true, 110000.0, 95000.0, 54),
            AidSectionEntity(11, "SEC-ROOF", "ترميم وتسقيف المنازل", "بناء الأسقف الخشبية وتركيب الأبواب والشبابيك وصب الأرضيات", "home_repair", true, 280000.0, 210000.0, 14),
            AidSectionEntity(12, "SEC-DISAB", "دعم ورعاية ذوي الهمم", "توفير الكراسي المتحركة والأطراف الصناعية وسماعات الأذن وجلسات التخاطب", "accessibility", true, 140000.0, 105000.0, 27),
            AidSectionEntity(13, "SEC-ELD", "رعاية كبار السن والمسنين", "رعاية صحية وتوفير الحفاضات الطبية والأغذية الخاصة بالمسنين", "elderly", true, 70000.0, 52000.0, 20),
            AidSectionEntity(14, "SEC-KITCH", "مطابخ الخير والإطعام الساخن", "تجهيز وجبات طازجة يومية وتوزيعها على العمال والفقراء وعابري السبيل", "soup_kitchen", true, 160000.0, 135000.0, 190),
            AidSectionEntity(15, "SEC-PROJ", "مشروعات التمكين الاقتصادي", "تمويل مشروعات صغيرة كتربية الطيور وماكينات الخياطة وعربات البضائع", "trending_up", true, 220000.0, 175000.0, 25),
            AidSectionEntity(16, "SEC-EMERG", "الإغاثة والطوارئ العاجلة", "تدخل فوري في حالات الحرائق والسيول وحوادث انهيار المباني المفاجئة", "emergency", true, 100000.0, 45000.0, 8)
        )
        dao.insertSections(sections)

        // 3. Sample Beneficiaries
        val ben1 = BeneficiaryEntity(
            id = 1,
            beneficiaryNumber = "BEN-000001",
            fullName = "زينب عبد السلام منصور القاضي",
            nationalId = "28409151203482",
            birthDate = "1984-09-15",
            gender = "FEMALE",
            phone = "01023456789",
            altPhone = "01234567891",
            maritalStatus = "WIDOWED",
            spouseName = "المرحوم أحمد كامل عثمان (توفي 2023)",
            governorate = "الجيزة",
            cityDistrict = "العمرانية الغربية",
            region = "شارع ترعة الزمر",
            detailedAddress = "عمارة 14 الدور الأرضي شقة 1",
            familyCount = 4,
            childrenCount = 3,
            incomeSource = "معاش تكافل وكرامة 800 ج",
            averageIncome = 800.0,
            livingCondition = "شقة إيجار قديم تحتاج سقف",
            needType = "كفالة أيتام ومساعدات غذائية وعلاجية",
            primarySectionId = 4,
            status = "ACTIVE",
            notes = "أم لثلاثة أطفال في مراحل التعليم المختلفة والابن الأوسط يعاني من حساسية صدرية مزمنة",
            registeredBy = "د. فاطمة الزهراء محمود",
            lastModifiedBy = "د. فاطمة الزهراء محمود",
            isArchived = false,
            createdAt = System.currentTimeMillis() - 86400000L * 45,
            updatedAt = System.currentTimeMillis() - 86400000L * 2
        )

        val ben2 = BeneficiaryEntity(
            id = 2,
            beneficiaryNumber = "BEN-000002",
            fullName = "محمود صبحي عبد العظيم حسن",
            nationalId = "27603200104593",
            birthDate = "1976-03-20",
            gender = "MALE",
            phone = "01187654321",
            altPhone = "",
            maritalStatus = "MARRIED",
            spouseName = "سعاد محمد توفيق",
            governorate = "القاهرة",
            cityDistrict = "حي المطرية",
            region = "عزبة النخل",
            detailedAddress = "حارة الفردوس متفرع من شارع التروللي منزل رقم 8",
            familyCount = 6,
            childrenCount = 4,
            incomeSource = "عامل يومية بالمعمار (متوقف بسبب كسر بالحوض)",
            averageIncome = 600.0,
            livingCondition = "إيجار جديد 1200 جنيه متعثر في السداد",
            needType = "عملية جراحية ومساعدات مالية وإيجار",
            primarySectionId = 2,
            status = "APPROVED",
            notes = "يحتاج لإجراء جراحة تثبيت كسر الحوض ومتابعة العلاج الطبيعي مع خطر الطرد من السكن",
            registeredBy = "أ. حسام الدين خالد",
            lastModifiedBy = "الأستاذ / عبد الرحمن السيد",
            isArchived = false,
            createdAt = System.currentTimeMillis() - 86400000L * 28,
            updatedAt = System.currentTimeMillis() - 86400000L * 5
        )

        val ben3 = BeneficiaryEntity(
            id = 3,
            beneficiaryNumber = "BEN-000003",
            fullName = "هدى جلال عبد المجيد الشربيني",
            nationalId = "29511081502468",
            birthDate = "1995-11-08",
            gender = "FEMALE",
            phone = "01278901234",
            altPhone = "01099887766",
            maritalStatus = "SINGLE",
            spouseName = "",
            governorate = "القليوبية",
            cityDistrict = "شبرا الخيمة",
            region = "منطقة بهتيم",
            detailedAddress = "شارع المسجد الكبير بلوك 3",
            familyCount = 2,
            childrenCount = 0,
            incomeSource = "أشغال يدوية خفيفة في المنزل",
            averageIncome = 450.0,
            livingCondition = "غرفة وصالة ملك ورثة",
            needType = "تجهيز زواج عروس يتيمة",
            primarySectionId = 5,
            status = "ACTIVE",
            notes = "عروس يتيمة الأبوين عقد قرانها محدد بعد شهرين وتحتاج ثلاجة وغسالة وبوتاجاز",
            registeredBy = "د. فاطمة الزهراء محمود",
            lastModifiedBy = "د. فاطمة الزهراء محمود",
            isArchived = false,
            createdAt = System.currentTimeMillis() - 86400000L * 15,
            updatedAt = System.currentTimeMillis() - 86400000L * 1
        )

        val ben4 = BeneficiaryEntity(
            id = 4,
            beneficiaryNumber = "BEN-000004",
            fullName = "رمضان فتحي إبراهيم الدسوقي",
            nationalId = "26805121401235",
            birthDate = "1968-05-12",
            gender = "MALE",
            phone = "01044332211",
            altPhone = "",
            maritalStatus = "MARRIED",
            spouseName = "زينب محمد أحمد",
            governorate = "الفيوم",
            cityDistrict = "مركز إطسا",
            region = "قرية دفنو",
            detailedAddress = "بجوار جمعية تنمية المجتمع",
            familyCount = 5,
            childrenCount = 3,
            incomeSource = "كشك بقالة صغير متعثر بالديون",
            averageIncome = 900.0,
            livingCondition = "منزل ريفي من الطوب اللبن بدون سقف",
            needType = "تسقيف منزل وسداد ديون غارمين",
            primarySectionId = 11,
            status = "UNDER_REVIEW",
            notes = "المنزل معرض للأمطار في الشتاء ولديه إيصالات أمانة متأخرة لتجار البضائع",
            registeredBy = "أ. حسام الدين خالد",
            lastModifiedBy = "أ. حسام الدين خالد",
            isArchived = false,
            createdAt = System.currentTimeMillis() - 86400000L * 8,
            updatedAt = System.currentTimeMillis() - 86400000L * 4
        )

        val ben5 = BeneficiaryEntity(
            id = 5,
            beneficiaryNumber = "BEN-000005",
            fullName = "مريم كرم رزق الله صليب",
            nationalId = "29107251803741",
            birthDate = "1991-07-25",
            gender = "FEMALE",
            phone = "01122334455",
            altPhone = "",
            maritalStatus = "DIVORCED",
            spouseName = "",
            governorate = "الإسكندرية",
            cityDistrict = "حي العامرية",
            region = "منطقة عبد القادر",
            detailedAddress = "مساكن مبارك عمارة 9 شقة 12",
            familyCount = 3,
            childrenCount = 2,
            incomeSource = "نفقة غير منتظمة 400 ج",
            averageIncome = 400.0,
            livingCondition = "شقة إيجار",
            needType = "مشروع تمكين اقتصادي (ماكينة خياطة) وكفالة أطفال",
            primarySectionId = 15,
            status = "NEW",
            notes = "تجيد الخياطة والتطريز وترغب في امتلاك ماكينة خياطة للإنفاق على طفليها بكرامة",
            registeredBy = "د. فاطمة الزهراء محمود",
            lastModifiedBy = "د. فاطمة الزهراء محمود",
            isArchived = false,
            createdAt = System.currentTimeMillis() - 86400000L * 2,
            updatedAt = System.currentTimeMillis() - 86400000L * 2
        )

        dao.insertBeneficiary(ben1)
        dao.insertBeneficiary(ben2)
        dao.insertBeneficiary(ben3)
        dao.insertBeneficiary(ben4)
        dao.insertBeneficiary(ben5)

        // 4. Family Members
        val familyMembers = listOf(
            FamilyMemberEntity(1, 1, "يوسف أحمد كامل", "ابن", "MALE", "2010-04-12", "31004121200111", "الصف الثاني الإعدادي", "طالب", "يعاني من حساسية صدرية"),
            FamilyMemberEntity(2, 1, "مريم أحمد كامل", "ابنة", "FEMALE", "2013-09-22", "31309221200222", "الصف الخامس الابتدائي", "طالبة", "حالة جيدة"),
            FamilyMemberEntity(3, 1, "عمر أحمد كامل", "ابن", "MALE", "2017-01-10", "31701101200333", "الصف الأول الابتدائي", "طالب", "حالة جيدة"),

            FamilyMemberEntity(4, 2, "سعاد محمد توفيق", "زوجة", "FEMALE", "1982-11-05", "28211050100444", "دبلوم تجارة", "ربة منزل", "ضغط دم مرتفع"),
            FamilyMemberEntity(5, 2, "كريم محمود صبحي", "ابن", "MALE", "2006-08-14", "30608140100555", "الثانوية العامة", "طالب", "متفوق دراسياً"),
            FamilyMemberEntity(6, 2, "شهد محمود صبحي", "ابنة", "FEMALE", "2009-02-18", "30902180100666", "الصف الثالث الإعدادي", "طالبة", "حالة جيدة"),
            FamilyMemberEntity(7, 2, "حمزة محمود صبحي", "ابن", "MALE", "2015-06-30", "31506300100777", "الصف الثالث الابتدائي", "طالب", "حالة جيدة")
        )
        dao.insertFamilyMembers(familyMembers)

        // 5. Aid Records
        val aids = listOf(
            AidRecordEntity(
                id = 1,
                recordNumber = "AID-000001",
                beneficiaryId = 1,
                beneficiaryName = "زينب عبد السلام منصور القاضي",
                sectionId = 4,
                sectionName = "كفالة ورعاية الأيتام",
                aidType = "كفالة نقدية شهرية",
                description = "صرف كفالة أيتام شهر يوليو لثلاثة أطفال",
                amount = 1500.0,
                aidDate = System.currentTimeMillis() - 86400000L * 25,
                status = "DISBURSED",
                paymentMethod = "CASH",
                responsibleStaff = "د. فاطمة الزهراء محمود",
                notes = "تم الصرف بمقر الجمعية بإيصال رقم 4091"
            ),
            AidRecordEntity(
                id = 2,
                recordNumber = "AID-000002",
                beneficiaryId = 1,
                beneficiaryName = "زينب عبد السلام منصور القاضي",
                sectionId = 3,
                sectionName = "السلال والطرود الغذائية",
                aidType = "مساعدة عينية",
                description = "كرتونة مواد غذائية متكاملة + دجاج ولحوم",
                amount = 850.0,
                aidDate = System.currentTimeMillis() - 86400000L * 18,
                status = "DISBURSED",
                paymentMethod = "IN_KIND",
                responsibleStaff = "أ. حسام الدين خالد",
                notes = "تم التسليم بالمقر"
            ),
            AidRecordEntity(
                id = 3,
                recordNumber = "AID-000003",
                beneficiaryId = 2,
                beneficiaryName = "محمود صبحي عبد العظيم حسن",
                sectionId = 2,
                sectionName = "العلاج والعمليات الجراحية",
                aidType = "تغطية تكلفة عملية جراحية",
                description = "مساهمة في جراحة تثبيت كسر الحوض بمستشفى القصر العيني",
                amount = 8000.0,
                aidDate = System.currentTimeMillis() - 86400000L * 10,
                status = "DISBURSED",
                paymentMethod = "BANK_TRANSFER",
                responsibleStaff = "الأستاذ / عبد الرحمن السيد",
                notes = "تم التحويل لحساب المستشفى مباشرة بموجب التقرير الطبي"
            ),
            AidRecordEntity(
                id = 4,
                recordNumber = "AID-000004",
                beneficiaryId = 2,
                beneficiaryName = "محمود صبحي عبد العظيم حسن",
                sectionId = 7,
                sectionName = "سداد الإيجارات المتأخرة",
                aidType = "سداد متأخرات إيجار",
                description = "سداد شهرين إيجار متأخر لصاحب العقار لمنع الطرد",
                amount = 2400.0,
                aidDate = System.currentTimeMillis() - 86400000L * 3,
                status = "APPROVED",
                paymentMethod = "CASH",
                responsibleStaff = "د. فاطمة الزهراء محمود",
                notes = "معتمد من مجلس الإدارة بانتظار صرف الشيك غداً"
            ),
            AidRecordEntity(
                id = 5,
                recordNumber = "AID-000005",
                beneficiaryId = 3,
                beneficiaryName = "هدى جلال عبد المجيد الشربيني",
                sectionId = 5,
                sectionName = "تيسير زواج الفتيات اليتيمات",
                aidType = "أجهزة كهربائية عينية",
                description = "ثلاجة 14 قدم كريازي + غسالة فول أوتوماتيك",
                amount = 22000.0,
                aidDate = System.currentTimeMillis() - 86400000L * 2,
                status = "APPROVED",
                paymentMethod = "IN_KIND",
                responsibleStaff = "د. فاطمة الزهراء محمود",
                notes = "تم حجز الأجهزة من توكيل العربي وجاري التوصيل"
            )
        )
        for (aid in aids) {
            dao.insertAidRecord(aid)
        }

        // 6. Beneficiary Documents
        val docs = listOf(
            BeneficiaryDocumentEntity(
                id = 1,
                beneficiaryId = 1,
                docType = "ID_FRONT",
                title = "بطاقة الرقم القومي (الوجه الأمامي)",
                fileUriOrPath = "local://docs/ben1_id_front.jpg",
                fileSizeFormatted = "2.4 MB",
                mimeType = "image/jpeg",
                notes = "سارية حتى 2030",
                uploadedBy = "د. فاطمة الزهراء محمود",
                uploadedAt = System.currentTimeMillis() - 86400000L * 45
            ),
            BeneficiaryDocumentEntity(
                id = 2,
                beneficiaryId = 1,
                docType = "ID_BACK",
                title = "بطاقة الرقم القومي (الوجه الخلفي)",
                fileUriOrPath = "local://docs/ben1_id_back.jpg",
                fileSizeFormatted = "2.1 MB",
                mimeType = "image/jpeg",
                notes = "العنوان مطابق",
                uploadedBy = "د. فاطمة الزهراء محمود",
                uploadedAt = System.currentTimeMillis() - 86400000L * 45
            ),
            BeneficiaryDocumentEntity(
                id = 3,
                beneficiaryId = 1,
                docType = "INCOME_PROOF",
                title = "شهادة وفاة الزوج وبيان معاش تكافل وكرامة",
                fileUriOrPath = "local://docs/ben1_death_cert.pdf",
                fileSizeFormatted = "1.8 MB",
                mimeType = "application/pdf",
                notes = "إثبات رسمي لحالة الأيتام",
                uploadedBy = "د. فاطمة الزهراء محمود",
                uploadedAt = System.currentTimeMillis() - 86400000L * 45
            ),
            BeneficiaryDocumentEntity(
                id = 4,
                beneficiaryId = 2,
                docType = "MEDICAL_REPORT",
                title = "تقرير طبي وأشعة مستشفى القصر العيني لجراحة الحوض",
                fileUriOrPath = "local://docs/ben2_medical_report.pdf",
                fileSizeFormatted = "4.2 MB",
                mimeType = "application/pdf",
                notes = "معتمد من استشاري العظام",
                uploadedBy = "أ. حسام الدين خالد",
                uploadedAt = System.currentTimeMillis() - 86400000L * 28
            )
        )
        for (doc in docs) {
            dao.insertDocument(doc)
        }

        // 7. Activity Logs (Audit Trail)
        val logs = listOf(
            ActivityLogEntity(
                id = 1,
                userId = 1,
                userName = "الأستاذ / عبد الرحمن السيد (مدير عام الجمعية)",
                userRole = "SUPER_ADMIN",
                actionType = "LOGIN",
                entityType = "USER",
                entityId = "1",
                description = "تسجيل دخول ناجح للوحة التحكم المركزية",
                oldValue = "",
                newValue = "جلسة نشطة",
                timestamp = System.currentTimeMillis() - 86400000L * 2
            ),
            ActivityLogEntity(
                id = 2,
                userId = 2,
                userName = "د. فاطمة الزهراء محمود",
                userRole = "MANAGER",
                actionType = "CREATE",
                entityType = "BENEFICIARY",
                entityId = "1",
                description = "إضافة ملف مستفيد جديد: زينب عبد السلام منصور القاضي (BEN-000001)",
                oldValue = "",
                newValue = "الرقم القومي: 28409151203482 - كفالة أيتام",
                timestamp = System.currentTimeMillis() - 86400000L * 45
            ),
            ActivityLogEntity(
                id = 3,
                userId = 1,
                userName = "الأستاذ / عبد الرحمن السيد",
                userRole = "SUPER_ADMIN",
                actionType = "DISBURSE",
                entityType = "AID",
                entityId = "3",
                description = "صرف مساعدة جراحية بقيمة 8,000 جنيه للمستفيد محمود صبحي (BEN-000002)",
                oldValue = "قيد المراجعة",
                newValue = "تم الصرف - تحويل بنكي",
                timestamp = System.currentTimeMillis() - 86400000L * 10
            ),
            ActivityLogEntity(
                id = 4,
                userId = 2,
                userName = "د. فاطمة الزهراء محمود",
                userRole = "MANAGER",
                actionType = "UPDATE",
                entityType = "BENEFICIARY",
                entityId = "1",
                description = "تعديل رقم هاتف المستفيد: زينب القاضي",
                oldValue = "01000000000",
                newValue = "01023456789",
                timestamp = System.currentTimeMillis() - 86400000L * 2
            )
        )
        for (log in logs) {
            dao.insertActivityLog(log)
        }

        // 8. Notifications
        val notifs = listOf(
            NotificationEntity(
                id = 1,
                title = "طلب مساعدة عاجلة جديدة",
                message = "تم تسجيل طلب مساعدة علاجية جراحية جديد للمستفيد محمود صبحي (BEN-000002) بانتظار المراجعة.",
                type = "REVIEW_NEEDED",
                isRead = false,
                relatedId = "2",
                createdAt = System.currentTimeMillis() - 3600000L * 4
            ),
            NotificationEntity(
                id = 2,
                title = "طلب انضمام عضوية جديد",
                message = "تقدم أ. محمد عادل بطلب انضمام لفريق البحث الميداني بالجمعية.",
                type = "MEMBERSHIP_REQUEST",
                isRead = false,
                relatedId = "1",
                createdAt = System.currentTimeMillis() - 3600000L * 12
            ),
            NotificationEntity(
                id = 3,
                title = "تنبيه أمني: كلمة المرور الافتراضية",
                message = "حساب المدير العام admin@khairbaladna.org ما زال يستخدم كلمة المرور الافتراضية. يُرجى التغيير فوراً.",
                type = "SECURITY_EVENT",
                isRead = false,
                relatedId = "1",
                createdAt = System.currentTimeMillis() - 3600000L * 24
            )
        )
        for (notif in notifs) {
            dao.insertNotification(notif)
        }

        // 9. Membership Requests
        val req1 = MembershipRequestEntity(
            id = 1,
            name = "أ. محمد عادل الشناوي",
            email = "m.adel@gmail.com",
            phone = "01099881122",
            requestedRole = "DATA_ENTRY",
            reason = "أخصائي اجتماعي متطوع ولديه خبرة 4 سنوات في أبحاث الحالات الميدانية",
            status = "PENDING",
            requestedAt = System.currentTimeMillis() - 3600000L * 12
        )
        dao.insertMembershipRequest(req1)

        // 10. App Settings
        val settings = listOf(
            AppSettingEntity("CHARITY_NAME", "جمعية خيرر بلدنا للتنمية المستدامة", "GENERAL", "الاسم الرسمي للجمعية"),
            AppSettingEntity("CHARITY_LICENSE", "مشهرة برقم 10842 لسنة 2018 وزارة التضامن الاجتماعي", "GENERAL", "رقم إشهار الجمعية"),
            AppSettingEntity("CHARITY_PHONE", "01012345678 - 0233445566", "GENERAL", "أرقام هواتف الجمعية"),
            AppSettingEntity("CHARITY_EMAIL", "info@khairbaladna.org", "GENERAL", "البريد الرسمي للتواصل"),
            AppSettingEntity("CHARITY_ADDRESS", "جمهورية مصر العربية - الجيزة - شارع التحرير الرئيسي", "GENERAL", "المقر الرئيسي للجمعية"),
            AppSettingEntity("AUTO_BACKUP_ENABLED", "true", "BACKUP", "تفعيل النسخ الاحتياطي التلقائي"),
            AppSettingEntity("AUTO_BACKUP_FREQUENCY", "DAILY", "BACKUP", "دورية النسخ الاحتياطي"),
            AppSettingEntity("MASK_NATIONAL_ID", "true", "SECURITY", "حجب الرقم القومي في القوائم العامة لغير المديرين"),
            AppSettingEntity("MAX_FILE_SIZE_MB", "25", "SECURITY", "الحد الأقصى للمرفقات والصور")
        )
        for (setting in settings) {
            dao.insertSetting(setting)
        }
    }
}
