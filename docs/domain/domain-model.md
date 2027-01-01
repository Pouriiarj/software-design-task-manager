# مدل دامنه (Domain Model)

این مستند مدل دامنهٔ سامانهٔ مدیریت کارهای شخصی را مستقیماً از داستان‌های دامنه ([domain-stories.md](domain-stories.md)) استخراج کرده و بر اساس مفاهیم کتاب‌های **Domain Storytelling**، **Object-Oriented Software Engineering (OOSE)** و استاندارد **Learning UML 2.0** تعریف می‌کند.

- **نمودار UML مدل دامنه:** [domain-model.puml](domain-model.puml) | [تصویر PNG](domain-model.png) | [تصویر SVG](domain-model.svg)

---

## ۱. تفکیک موجودیت‌ها (Entities) و اشیای مقداری (Value Objects)

### الف) موجودیت‌ها (Entities)
موجودیت‌ها دارای **هویت یکتا (Identity)** و **چرخهٔ عمر** هستند:
1. **`User` (کاربر):** نمایندهٔ یک حساب کاربری در سامانه.
2. **`TaskList` (فهرست کار):** متعلق به دقیقاً یک کاربر (`ownerId`) و دربرگیرندهٔ کارها.
3. **`Task` (کار):** متعلق به دقیقاً یک فهرست (`listId`) با وضعیت و چرخهٔ عمر مشخص.

### ب) اشیای مقداری (Value Objects) و شمارشی‌ها (Enumerations)
اشیای مقداری **تغییرناپذیر (Immutable)** هستند، هویت مستقل ندارند، با مقدارشان مقایسه می‌شوند و قوانین اعتبارسنجی دامنه را در خود کپسوله می‌کنند:
1. **`UserId` / `TaskListId` / `TaskId`:** شناسه‌های نوع‌امن (`long > 0`).
2. **`Username`:** نام کاربری `trim` شده و غیرخالی.
3. **`PasswordHash`:** مقدار هش‌شدهٔ رمز عبور (رمز خام هرگز ذخیره نمی‌شود).
4. **`ListName`:** نام فهرست `trim` شده با طول معتبر **۱ تا ۴۰ نویسه**.
5. **`TaskTitle`:** عنوان کار `trim` شده با طول معتبر **۱ تا ۸۰ نویسه**.
6. **`DueDate`:** تاریخ میلادی معتبر (`YYYY-MM-DD`) که هنگام ثبت/ویرایش از **امروز به بعد** است (در صورت نبود مهلت، مقدار در `Task` تهی/اختیاری `0..1` است).
7. **`Priority` (شمارشی):** یکی از مقادیر `LOW` (`کم`)، `MEDIUM` (`متوسط`)، `HIGH` (`زیاد`).
8. **`TaskStatus` (شمارشی):** یکی از مقادیر `UNDONE` (`انجام‌نشده`) یا `DONE` (`انجام‌شده`).

---

## ۲. روابط و تعددها (Relationships & Multiplicities)

| مبدأ | نوع رابطه | تعدد | مقصد | توضیح |
|---|---|---|---|---|
| `User` | Composition (`*--`) | `1` به `0..*` | `TaskList` | هر کاربر مالک صفر یا چند فهرست است و هر فهرست متعلق به یک کاربر است. |
| `TaskList` | Composition (`*--`) | `1` به `0..*` | `Task` | هر فهرست شامل صفر یا چند کار است و هر کار به یک فهرست تعلق دارد. |
| `Task` | Association (`-->`) | `1` به `0..1` | `DueDate` | مهلت برای هر کار اختیاری است (`0..1`). |
| `Task` | Association (`-->`) | `1` به `1` | `Priority` | هر کار دقیقاً یک اولویت دارد. |
| `Task` | Association (`-->`) | `1` به `1` | `TaskStatus` | هر کار دقیقاً یک وضعیت دارد (مقدار اولیه: `UNDONE`). |

---

## ۳. فیلدها و امضای متدهای موجودیت‌ها

### `User`
- **فیلدها:**
  - `- id : UserId`
  - `- username : Username`
  - `- passwordHash : PasswordHash`
- **متدها:**
  - `+ User(id : UserId, username : Username, passwordHash : PasswordHash)`
  - `+ getId() : UserId`
  - `+ getUsername() : Username`
  - `+ getPasswordHash() : PasswordHash`
  - `+ matchesPasswordHash(candidateHash : PasswordHash) : boolean`

### `TaskList`
- **فیلدها:**
  - `- id : TaskListId`
  - `- ownerId : UserId`
  - `- name : ListName`
- **متدها:**
  - `+ TaskList(id : TaskListId, ownerId : UserId, name : ListName)`
  - `+ getId() : TaskListId`
  - `+ getOwnerId() : UserId`
  - `+ getName() : ListName`
  - `+ isOwnedBy(userId : UserId) : boolean`

### `Task`
- **فیلدها:**
  - `- id : TaskId`
  - `- listId : TaskListId`
  - `- title : TaskTitle`
  - `- priority : Priority`
  - `- dueDate : DueDate` (nullable / optional)
  - `- status : TaskStatus`
- **متدها:**
  - `+ Task(id : TaskId, listId : TaskListId, title : TaskTitle, priority : Priority, dueDate : DueDate)` *(وضعیت اولیه همیشه `UNDONE`)*
  - `+ getId() : TaskId`
  - `+ getListId() : TaskListId`
  - `+ getTitle() : TaskTitle`
  - `+ getPriority() : Priority`
  - `+ getDueDate() : DueDate`
  - `+ getStatus() : TaskStatus`
  - `+ editDetails(newTitle : TaskTitle, newPriority : Priority, newDueDate : DueDate) : void` *(پیش‌شرط: وضعیت `UNDONE` باشد؛ اعمال اتمیک هر سه فیلد)*
  - `+ changeStatus(targetStatus : TaskStatus) : void` *(پیش‌شرط: `targetStatus != status`)*
  - `+ isUndone() : boolean` *(بررسی انجام‌نشده بودن کار، پیش‌شرط ویرایش)*
  - `+ isOverdue(today : LocalDate) : boolean` *(`status == UNDONE && dueDate != null && dueDate.isBefore(today)`)*
