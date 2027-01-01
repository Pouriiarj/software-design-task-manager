# اسنپ‌شات رفتار پایه پیش از بازطراحی (Baseline Behavior Snapshot)

این مستند وضعیت دقیق رفتار سامانهٔ مدیریت کارهای شخصی را در پایان **مرحلهٔ ۲ (پیاده‌سازی اولیه روی شاخهٔ `phase-2-initial-implementation` و تگ `v0.1.0-initial`)** پیش از بازطراحی لایه‌ای و اعمال اصول SOLID (مرحلهٔ ۳) ثبت می‌کند.

---

## ۱. جدول تطبیق ۱۲ داستان کاربری پیش از بازطراحی

| کد | داستان کاربری | کلاس تست متناظر | تعداد تست | وضعیت | خلاصهٔ رفتار تاییدشده |
|---|---|---|---|---|---|
| **US-01** | ثبت‌نام کاربر | `UserRegistrationTest` | 6 | PASS | حذف فاصله‌های نام کاربری (`trim`)، یکتایی نام کاربری، حداقل ۸ نویسه برای رمز عبور، ذخیرهٔ هش SHA-256 (نه رمز خام)، منوی مهمان CLI، حفظ داده‌ها در خطا |
| **US-02** | ورود به حساب | `UserLoginTest` | 5 | PASS | ورود با نام کاربری `trim` شده و رمز درست، حفظ حالت مهمان در خطای ورود، انتقال به منوی کاربر در ورود موفق |
| **US-03** | خروج و کنترل دسترسی | `SessionAndLogoutTest` | 4 | PASS | پاک شدن نشست با `logout`، الزام ورود مجدد با `UnauthorizedException`، پیام دقیق `«مورد یافت نشد»` در `NotFoundException`، چرخهٔ ورود/خروج CLI |
| **US-04** | ایجاد فهرست | `CreateTaskListTest` | 6 | PASS | طول ۱ تا ۴۰ نویسه پس از `trim`، یکتایی نام در سطح کاربر، مجاز بودن نام تکراری بین کاربران متفاوت، حفظ داده‌ها در خطا |
| **US-05** | مشاهدهٔ فهرست‌ها | `ViewTaskListsTest` | 4 | PASS | نمایش شناسه، نام و تعداد کارهای انجام‌نشده (مقدار `0` برای فهرست خالی)، جداسازی کامل بین کاربران، پیام نبود فهرست در CLI |
| **US-06** | حذف فهرست | `DeleteTaskListTest` | 6 | PASS | حذف فقط برای فهرست کاملاً خالی، رد حذف فهرست دارای حتی یک کار انجام‌شده با دلیل، پیام `«مورد یافت نشد»` برای ناموجود/غیرمالک |
| **US-07** | افزودن کار | `AddTaskTest` | 5 | PASS | عنوان ۱ تا ۸۰ نویسه (تکراری مجاز)، اولویت `کم`/`متوسط`/`زیاد`، مهلت اختیاری `YYYY-MM-DD` از امروز به بعد، وضعیت اولیه `UNDONE`، به‌روزرسانی شمارندهٔ US-05 |
| **US-08** | مشاهدهٔ کارهای یک فهرست | `ViewListTasksTest` | 5 | PASS | نمایش شناسه، عنوان، اولویت، مهلت (یا دقیقاً `«بدون مهلت»`) و وضعیت؛ پیام فهرست خالی؛ پیام `«مورد یافت نشد»` برای غیرمالک/ناموجود |
| **US-09** | ویرایش کار | `EditTaskTest` | 6 | PASS | منع ویرایش کار `DONE`، اعتبارسنجی اتمیک (All-or-Nothing)، مجاز بودن حذف مهلت با `-` یا خالی، پیام `«مورد یافت نشد»` |
| **US-10** | تغییر وضعیت کار | `ChangeTaskStatusTest` | 5 | PASS | تغییر `UNDONE ↔ DONE`، رد درخواست ثبت وضعیت فعلی، به‌روزرسانی فوری شمارندهٔ US-05، مسدود ماندن حذف فهرست دارای کار `DONE` |
| **US-11** | حذف کار | `DeleteTaskTest` | 5 | PASS | مجاز در هر دو وضعیت، بررسی مالکیت پیش از پرسش تأیید، حفظ کار در صورت انصراف، حذف پس از تأیید و به‌روزرسانی US-05 و US-06 |
| **US-12** | مشاهدهٔ کارهای عقب‌افتاده | `OverdueTasksTest` | 3 | PASS | فیلتر کارهای `UNDONE` با مهلت اکیداً قبل از امروز از همهٔ فهرست‌های کاربر همراه با نام فهرست، مرتب‌سازی `dueDate ASC` سپس `taskId ASC` |

*(به علاوهٔ ۱ تست پایهٔ `SmokeTest` برای بررسی UTF-8؛ جمع کل: **۶۱ تست**)*

---

## ۲. خروجی واقعی اجرای `mvn -o test` پیش از بازطراحی

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running ir.ac.ptm.AddTaskTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.129 s -- in ir.ac.ptm.AddTaskTest
[INFO] Running ir.ac.ptm.ChangeTaskStatusTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in ir.ac.ptm.ChangeTaskStatusTest
[INFO] Running ir.ac.ptm.CreateTaskListTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.021 s -- in ir.ac.ptm.CreateTaskListTest
[INFO] Running ir.ac.ptm.DeleteTaskListTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.018 s -- in ir.ac.ptm.DeleteTaskListTest
[INFO] Running ir.ac.ptm.DeleteTaskTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in ir.ac.ptm.DeleteTaskTest
[INFO] Running ir.ac.ptm.EditTaskTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in ir.ac.ptm.EditTaskTest
[INFO] Running ir.ac.ptm.OverdueTasksTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0 s -- in ir.ac.ptm.OverdueTasksTest
[INFO] Running ir.ac.ptm.SessionAndLogoutTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in ir.ac.ptm.SessionAndLogoutTest
[INFO] Running ir.ac.ptm.SmokeTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0 s -- in ir.ac.ptm.SmokeTest
[INFO] Running ir.ac.ptm.UserLoginTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in ir.ac.ptm.UserLoginTest
[INFO] Running ir.ac.ptm.UserRegistrationTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in ir.ac.ptm.UserRegistrationTest
[INFO] Running ir.ac.ptm.ViewListTasksTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in ir.ac.ptm.ViewListTasksTest
[INFO] Running ir.ac.ptm.ViewTaskListsTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in ir.ac.ptm.ViewTaskListsTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 61, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```
