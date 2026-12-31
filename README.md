# اسم المشروع
**Mini-SIEM & Streaming Correlation Engine** (محرك كشف التسلل والارتباط الزمني الموزّع)

## وصف المشروع
محرك أمن سيبراني مصغّر يستقبل سيل الأحداث الأمنية من مصادر متعددة (SSH، Firewall، DNS، DB) لربطها واكتشاف الهجمات المنسّقة والحركة الجانبية داخل الشبكة.
يدعم البرنامج واجهة رسومية تفاعلية (SOC Dashboard) ويوظّف 8 هياكل بيانات مبنية من الصفر مع تطبيق كامل لعمليات الإضافة، العرض، البحث والتعديل، والحذف.

## هياكل البيانات المستخدمة ومساراتها
جميع هياكل البيانات مبنية يدوياً داخل مجلد `src/structures/`:

* **Array:** `src/structures/RuleArray.java`
* **Queue:** `src/structures/EventQueue.java`
* **Singly Linked List:** `src/structures/AlertSinglyList.java`
* **Doubly Linked List:** `src/structures/SessionDoublyList.java`
* **Circular Linked List:** `src/structures/WindowCircularList.java`
* **Stack:** `src/structures/ActionStack.java`
* **Binary Search Tree (BST):** `src/structures/ThreatBST.java`
* **Directed Graph:** `src/structures/AttackGraph.java`

## طريقة تشغيل واستخدام البرنامج
1. لتشغيل الواجهة الرسومية، افتح الملف **`src/SiemGui.java`** واضغط **Run** (أو **`src/Main.java`** للنسخة النصية).
2. عند فتح البرنامج، اضغط على زر **`Run Full Attack Simulation`** من القائمة اليسرى لضخ أحداث أمنية تجريبية وتعبئة الجدول وخريطة الهجوم والرسم البياني تلقائياً.
3. يمكنك استخدام بقية الأزرار في القائمة اليسرى لتجربة جميع العمليات مباشرةً:
    * **`Add New Security Event`:** إضافة حدث أمني جديد.
    * **`Display All 8 Structures`:** عرض محتوى جميع الهياكل الثمانية في شاشة المخرجات.
    * **`Trace Lateral Movement (BFS)`:** البحث عن مسار هجوم داخل الـ Graph.
    * **`Update Alert Status` / `Delete Alert`:** تعديل حالة تنبيه أو حذفه من الـ Singly Linked List.
    * **`Undo Last Action`:** التراجع عن آخر إجراء أمني باستخدام الـ Stack.
    * **`Run 20,000-IP Benchmark`:** اختبار مقارنة سرعة البحث بين Array و BST.
4. تنقّل بين التبويبات الثلاثة بالأعلى لمشاهدة **جدول الأحداث الحي**، و**خريطة الهجوم (Attack Graph)**، و**الرسم البياني لاختبار الأداء**.

## أعضاء الفريق (Cyber Security - G2)
* **رزان عبدالكريم الوجيه**
* **فجر نور الدين الشاوش**
* **فاطمة علي علوان**
*