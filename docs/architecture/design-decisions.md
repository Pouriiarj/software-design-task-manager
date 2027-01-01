# تصمیم‌های طراحی، معماری لایه‌ای و اصول SOLID

این مستند تصمیم‌های معماری و بازطراحی مرحلهٔ ۳ را بر پایهٔ کتاب **Object-Oriented Software Engineering: Using UML, Patterns, and Java** (نوشتهٔ *Bernd Bruegge* و *Allen H. Dutoit*) تشریح می‌کند.

---

## ۱. معماری لایه‌ای (Layered Architecture)

پس از بازطراحی، وابستگی لایه‌ها کاملاً یک‌طرفه و شفاف است:

1. **لایهٔ رابط کاربری (`ir.ac.ptm.ui` — `ConsoleApp`):**
   - صرفاً مسئول تعامل خط فرمان (UTF-8)، خواندن ورودی، تبدیل اولیهٔ نوع‌های متنی و نمایش پیام‌های خروجی است.
   - **هیچ دسترسی مستقیمی به مخزن‌ها یا ساختار ذخیره‌سازی ندارد** و فقط با سرویس‌ها (`UserService`, `TaskListService`, `TaskService`) ارتباط برقرار می‌کند.
2. **لایهٔ منطق کسب‌وکار (`ir.ac.ptm.service`):**
   - شامل `UserService`، `TaskListService`، `TaskService`، `SessionContext` و استراتژی `PasswordHasher` (`Sha256PasswordHasher`).
   - مسئول اعتبارسنجی قواعد دامنه، کنترل دسترسی و مالکیت، اتمیک بودن ویرایش و هماهنگی عملیات است.
   - تمام وابستگی‌های خود (واسط‌های مخزن، `PasswordHasher`، `SessionContext`، `Clock`) را **از طریق سازنده (Constructor Injection)** دریافت می‌کند.
3. **لایهٔ قرارداد مخزن (`ir.ac.ptm.repository`):**
   - شامل واسط‌های `UserRepository`، `TaskListRepository`، `TaskRepository` و استثنای `DataAccessException`.
   - جداسازی کامل منطق کسب‌وکار از نحوهٔ ذخیره‌سازی داده‌ها.
4. **لایهٔ پیاده‌سازی درون‌حافظه‌ای (`ir.ac.ptm.repository.memory`):**
   - شامل `InMemoryUserRepository`، `InMemoryTaskListRepository` و `InMemoryTaskRepository`.
5. **لایهٔ مدل دامنه (`ir.ac.ptm.model`):**
   - شامل موجودیت‌ها (`User`, `TaskList`, `Task`)، شمارشی‌ها (`Priority`, `TaskStatus`) و مدل‌های خروجی (`TaskListSummary`, `OverdueTaskItem`).
6. **ریشهٔ ترکیب (`ir.ac.ptm.bootstrap` — `AppBootstrap`):**
   - تنها نقطهٔ ساخت پیاده‌سازی‌های عینی (`InMemory*Repository`, `Sha256PasswordHasher`, `Clock`) و تزریق آن‌ها به سرویس‌ها و `ConsoleApp`.

---

## ۲. جدول تفکیک مسئولیت‌ها (`cli` / `service` / `repository`) برای هر ۱۲ داستان کاربری

| داستان | لایهٔ CLI (`ConsoleApp`) | لایهٔ Service (`*Service`) | لایهٔ Repository (`*Repository`) |
|---|---|---|---|
| **US-01 ثبت‌نام** | دریافت `username` و `password`؛ چاپ شناسه/نام یا خطا | `trim` نام کاربری، بررسی طول رمز ($\ge 8$)، بررسی یکتایی، هش رمز با `PasswordHasher` | `existsByUsername`، `nextId`، `save(User)` |
| **US-02 ورود** | دریافت `username` و `password`؛ نمایش پیام ورود یا حفظ منوی مهمان | `trim` نام کاربری، بازیابی کاربر، تطبیق هش با `PasswordHasher.matches`، ثبت در `SessionContext` | `findByUsername(username)` |
| **US-03 خروج** | اجرای گزینهٔ خروج از حساب و بازگشت به منوی مهمان | بررسی نشست فعال (`requireAuthenticatedUser`) و پاک‌سازی `SessionContext` | — (بدون دسترسی به مخزن) |
| **US-04 ایجاد فهرست** | دریافت نام فهرست؛ چاپ شناسه و نام یا خطا | احراز هویت، `trim` و بررسی طول ۱ تا ۴۰، بررسی یکتایی نام در سطح کاربر | `existsByOwnerIdAndName`، `nextId`، `save(TaskList)` |
| **US-05 مشاهدهٔ فهرست‌ها** | چاپ لیست یا پیام «شما هنوز هیچ فهرستی ندارید.» | احراز هویت، تجمیع فهرست‌های کاربر و شمارش کارهای `UNDONE` در `TaskListSummary` | `findByOwnerId` در `TaskListRepository` و `countUndoneByListId` در `TaskRepository` |
| **US-06 حذف فهرست** | دریافت شناسهٔ عددی فهرست؛ چاپ تأیید یا دلیل رد/`مورد یافت نشد` | بررسی مالکیت (`NotFoundException`) و بررسی خالی بودن کامل فهرست | `findById` و `deleteById` در `TaskListRepository`؛ `existsByListId` در `TaskRepository` |
| **US-07 افزودن کار** | دریافت شناسهٔ فهرست، عنوان، اولویت و مهلت اختیاری | بررسی مالکیت فهرست، اعتبارسنجی عنوان (۱..۸۰)، اولویت و مهلت ($\ge$ امروز با `Clock`) | `findById` در `TaskListRepository`؛ `nextId` و `save(Task)` در `TaskRepository` |
| **US-08 مشاهدهٔ کارهای فهرست** | دریافت شناسهٔ فهرست؛ چاپ کارها با عبارت دقیق «بدون مهلت» یا پیام خالی بودن | بررسی مالکیت فهرست و بازیابی کارهای آن | `findById` در `TaskListRepository`؛ `findByListId` در `TaskRepository` |
| **US-09 ویرایش کار** | دریافت شناسه و مقادیر جدید (و `-`/خالی برای حذف مهلت) | بررسی مالکیت، منع ویرایش `DONE`، اعتبارسنجی اتمیک همهٔ فیلدها، اعمال تغییر | `findById` و `save(Task)` در `TaskRepository` |
| **US-10 تغییر وضعیت** | دریافت شناسه و انتخاب وضعیت جدید (`DONE`/`UNDONE`) | بررسی مالکیت، منع ثبت وضعیت فعلی، تغییر وضعیت | `findById` و `save(Task)` در `TaskRepository` |
| **US-11 حذف کار** | دریافت شناسه، دریافت تأیید پس از اطمینان از مالکیت، چاپ نتیجه/لغو | بررسی مالکیت (`requireOwnedTask`)، حذف در صورت `confirmed == true` | `findById` و `deleteById` در `TaskRepository` |
| **US-12 کارهای عقب‌افتاده** | فراخوانی سرویس و چاپ کارهای مرتب‌شده همراه با نام فهرست | فیلتر `UNDONE` با `dueDate < today` از فهرست‌های کاربر و مرتب‌سازی `dueDate ASC, taskId ASC` | `findByOwnerId` در `TaskListRepository`؛ `findByListIds` در `TaskRepository` |

---

## ۳. انطباق با ۵ اصل SOLID

1. **اصل تک‌مسئولیتی (SRP):** هر کلاس یک دلیل برای تغییر دارد؛ `ConsoleApp` فقط مسئول تعامل متنی است، `Sha256PasswordHasher` فقط مسئول هش رمز است، `InMemory*Repository` فقط مسئول نگهداری داده است و هر `*Service` مسئول منطق دامنهٔ حوزهٔ خود است.
2. **اصل باز/بسته (OCP):** با تعریف واسط `PasswordHasher` و واسط‌های `*Repository`، می‌توان الگوریتم هش (مثلاً PBKDF2 یا BCrypt) یا نوع ذخیره‌سازی (مثلاً JDBC/فایل) را بدون تغییر در کد سرویس‌ها جایگزین کرد.
3. **اصل جایگزینی لیسکوف (LSP):** هر پیاده‌سازی معتبر از `UserRepository`، `TaskListRepository`، `TaskRepository` و `PasswordHasher` با رعایت قراردادهای پیش‌شرط و پس‌شرط می‌تواند بدون شکستن رفتار سرویس‌ها جایگزین پیاده‌سازی فعلی شود.
4. **اصل تفکیک واسط (ISP):** به جای یک مخزن یکپارچهٔ بزرگ، سه واسط متمرکز `UserRepository`، `TaskListRepository` و `TaskRepository` تعریف شده‌اند تا هر سرویس فقط به متدهای مورد نیاز خود وابسته باشد.
5. **اصل وارونگی وابستگی (DIP):** سرویس‌های سطح بالا (`UserService`, `TaskListService`, `TaskService`) به انتزاع‌ها (`UserRepository`, `TaskListRepository`, `TaskRepository`, `PasswordHasher`) وابسته‌اند و پیاده‌سازی‌های عینی از بیرون (`AppBootstrap`) از طریق سازنده تزریق می‌شوند.

---

## ۴. طراحی مبتنی بر قرارداد (Design by Contract) و تمایز نتیجهٔ خالی از خطای دسترسی

در تمام متدهای جست‌وجوی مخزن‌ها تمایز شفاف زیر رعایت و در Javadoc مستند شده است:
- **نتیجهٔ خالی (Absence of Data):** زمانی که داده‌ای با شناسه یا شرط مورد نظر وجود ندارد، متدهای تک‌موردی مقدار **`Optional.empty()`** و متدهای مجموعه‌ای **لیست خالی (`List.of()`)** برمی‌گردانند (هرگز `null` یا استثنا برای نبود داده برگردانده نمی‌شود).
- **خطای دسترسی به داده (`DataAccessException`):** زمانی که خود زیرساخت ذخیره‌سازی دچار خطا شود (مانند قطع اتصال یا خطای I/O در پیاده‌سازی‌های واقعی)، استثنای **`DataAccessException`** پرتاب می‌شود تا لایهٔ سرویس و رابط کاربری بتوانند نبود داده را از خرابی زیرساخت تشخیص دهند.

### خلاصهٔ قرارداد واسط‌های مخزن
- **`UserRepository`:**
  - `save(User)`: پیش‌شرط `user != null`؛ پس‌شرط: کاربر ذخیره و قابل بازیابی است؛ خطا: `IllegalArgumentException`، `DataAccessException`.
  - `findByUsername(String)`: پیش‌شرط `username != null`؛ خروجی: `Optional<User>` (یا `Optional.empty()` برای نبودن)؛ خطا: `IllegalArgumentException`، `DataAccessException`.
  - `existsByUsername(String)`: پیش‌شرط `username != null`؛ خروجی: `boolean`؛ خطا: `IllegalArgumentException`، `DataAccessException`.
- **`TaskListRepository`:**
  - `save(TaskList)`: پیش‌شرط `taskList != null`؛ پس‌شرط: فهرست ذخیره و با `findById` قابل بازیابی است؛ خطا: `IllegalArgumentException`، `DataAccessException`.
  - `findById(long)`: خروجی: `Optional<TaskList>` (`Optional.empty()` در نبودن)؛ خطا: `DataAccessException`.
  - `findByOwnerId(long)`: خروجی: `List<TaskList>` (لیست خالی در نبودن)؛ خطا: `DataAccessException`.
  - `existsByOwnerIdAndName(long, String)`: پیش‌شرط `name != null`؛ خطا: `IllegalArgumentException`، `DataAccessException`.
  - `deleteById(long)`: پس‌شرط: حذف فهرست در صورت وجود؛ خطا: `DataAccessException`.
- **`TaskRepository`:**
  - `save(Task)`: پیش‌شرط `task != null`؛ پس‌شرط: کار ذخیره یا به‌روزرسانی می‌شود؛ خطا: `IllegalArgumentException`، `DataAccessException`.
  - `findById(long)`: خروجی: `Optional<Task>` (`Optional.empty()` در نبودن)؛ خطا: `DataAccessException`.
  - `findByListId(long)` و `findByListIds(Collection<Long>)`: خروجی: `List<Task>` (لیست خالی در نبودن)؛ خطا: `DataAccessException`.
  - `countUndoneByListId(long)` و `existsByListId(long)` و `deleteById(long)`: خطا: `DataAccessException`.
