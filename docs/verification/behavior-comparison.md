# گزارش مقایسهٔ رفتار پیش و پس از بازطراحی (مرحلهٔ ۲ در برابر مرحلهٔ ۳)

این گزارش رفتار سامانه را پیش از بازطراحی (اسنپ‌شات پایه در [before-refactor.md](before-refactor.md) روی شاخهٔ `phase-2-initial-implementation` و تگ `v0.1.0-initial`) با رفتار پس از بازطراحی به معماری لایه‌ای و اصول SOLID (شاخهٔ `phase-3-layered-solid-refactor`) مقایسه می‌کند.

---

## ۱. جدول مقایسهٔ ۱۲ داستان کاربری (حفظ ۱۰۰٪ رفتار)

| کد | داستان کاربری | رفتار پیش از بازطراحی (مرحلهٔ ۲) | رفتار پس از بازطراحی (مرحلهٔ ۳) | کلاس تست و تعداد | وضعیت انطباق |
|---|---|---|---|---|---|
| **US-01** | ثبت‌نام | `trim` نام کاربری، یکتایی، رمز $\ge 8$، هش SHA-256 در `UserService` | دقیقاً یکسان از طریق `UserRepository` و `PasswordHasher` تزریق‌شده | `UserRegistrationTest` (6) | ۱۰۰٪ منطبق |
| **US-02** | ورود | احراز هویت با هش SHA-256 و حفظ حالت مهمان در خطا | دقیقاً یکسان با `UserRepository.findByUsername` و `PasswordHasher.matches` | `UserLoginTest` (5) | ۱۰۰٪ منطبق |
| **US-03** | خروج و کنترل دسترسی | پاک شدن نشست و الزام ورود مجدد با `UnauthorizedException` | دقیقاً یکسان با `SessionContext` مشترک تزریق‌شده | `SessionAndLogoutTest` (4) | ۱۰۰٪ منطبق |
| **US-04** | ایجاد فهرست | طول ۱ تا ۴۰ پس از `trim`، یکتایی در سطح کاربر | دقیقاً یکسان از طریق `TaskListRepository` | `CreateTaskListTest` (6) | ۱۰۰٪ منطبق |
| **US-05** | مشاهدهٔ فهرست‌ها | شناسه، نام و تعداد کارهای `UNDONE` (`0` برای خالی) | دقیقاً یکسان با `TaskListRepository` و `TaskRepository.countUndoneByListId` | `ViewTaskListsTest` (4) | ۱۰۰٪ منطبق |
| **US-06** | حذف فهرست | حذف فقط برای فهرست کاملاً خالی؛ منع وجود کار انجام‌شده | دقیقاً یکسان با `TaskRepository.existsByListId` و `TaskListRepository.deleteById` | `DeleteTaskListTest` (6) | ۱۰۰٪ منطبق |
| **US-07** | افزودن کار | عنوان ۱..۸۰، اولویت `کم`/`متوسط`/`زیاد`، مهلت اختیاری $\ge$ امروز، `UNDONE` | دقیقاً یکسان با `TaskRepository.save` و `Clock` تزریق‌شده | `AddTaskTest` (5) | ۱۰۰٪ منطبق |
| **US-08** | مشاهدهٔ کارهای فهرست | شناسه، عنوان، اولویت، مهلت (یا `«بدون مهلت»`) و وضعیت | دقیقاً یکسان با `TaskRepository.findByListId` | `ViewListTasksTest` (5) | ۱۰۰٪ منطبق |
| **US-09** | ویرایش کار | منع ویرایش `DONE`، اعتبارسنجی اتمیک (All-or-Nothing)، حذف مهلت مجاز | دقیقاً یکسان و ذخیرهٔ صریح از طریق `TaskRepository.save` | `EditTaskTest` (6) | ۱۰۰٪ منطبق |
| **US-10** | تغییر وضعیت کار | `UNDONE ↔ DONE`، رد وضعیت فعلی، به‌روزرسانی شمارندهٔ US-05 | دقیقاً یکسان و به‌روزرسانی فوری از طریق `TaskRepository` | `ChangeTaskStatusTest` (5) | ۱۰۰٪ منطبق |
| **US-11** | حذف کار | بررسی مالکیت پیش از تأیید، مجاز در هر دو وضعیت، حفظ کار در انصراف | دقیقاً یکسان از طریق `TaskRepository.deleteById` | `DeleteTaskTest` (5) | ۱۰۰٪ منطبق |
| **US-12** | کارهای عقب‌افتاده | فقط `UNDONE` با `dueDate < today` همراه با `listName`؛ ترتیب `dueDate ASC, taskId ASC` | دقیقاً یکسان با `TaskListRepository.findByOwnerId` و `TaskRepository.findByListIds` | `OverdueTasksTest` (3) | ۱۰۰٪ منطبق |

*(علاوه بر ۶۰ تست داستان‌های کاربری فوق، ۱ تست پایهٔ `SmokeTest` و ۳ تست قرارداد و SOLID در `RepositoryContractAndSolidTest` نیز پاس شده‌اند؛ جمع کل: **۶۴ تست** بدون هیچ خطا یا شکست.)*

---

## ۲. تأیید حفظ رفتار در حالات خطا و قراردادهای مخزن

1. **پیام دقیق «مورد یافت نشد»:** در تمام داستان‌های ۴ تا ۱۲، نبود شناسه یا عدم مالکیت آن همچنان دقیقاً `NotFoundException` با پیام `«مورد یافت نشد»` تولید می‌کند و هیچ تغییری در داده‌ها ایجاد نمی‌شود.
2. **اتمیک بودن ویرایش (US-09):** در صورت نامعتبر بودن حتی یکی از مقادیر جدید، هیچ فیلدی از `Task` تغییر نمی‌کند و `taskRepository.save` فراخوانی نمی‌شود.
3. **منع حذف فهرست غیرخالی (US-06):** وجود حتی یک کار با وضعیت `DONE` از طریق `TaskRepository.existsByListId` شناسایی شده و مانع حذف فهرست می‌شود.
4. **تمایز نتیجهٔ خالی از خطای دسترسی (`DataAccessException`):** نبودن داده در مخزن (`Optional.empty()` یا لیست خالی) به‌صورت شفاف از خطای زیرساختی دسترسی به داده (`DataAccessException`) تفکیک شده و در `RepositoryContractAndSolidTest` آزموده شده است.

---

## ۳. خلاصهٔ خروجی اجرای تست پس از بازطراحی

- **دستور اجرا:** `mvn -o test`
- **نتیجه:** `Tests run: 64, Failures: 0, Errors: 0, Skipped: 0` — `BUILD SUCCESS`
- **جمع‌بندی:** بازطراحی به معماری لایه‌ای و ۵ اصل SOLID بدون هیچ‌گونه تغییر در رفتار بیرونی برنامه (۱۰۰٪ حفظ رفتار پایه) با موفقیت انجام شد.
