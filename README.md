# سامانهٔ خط فرمان مدیریت کارهای شخصی (Personal Task Manager CLI)

پروژهٔ میان‌ترم عملی فردی درس **اصول طراحی نرم‌افزار**

- **دانشجو:** پوریا ارجمندی نژاد
- **شماره دانشجویی:** 40213404
- **استاد درس:** دکتر فلاح
- **زبان و ابزارها:** Java 21 (استاندارد، بدون فریم‌ورک)، Maven، JUnit 5، PlantUML، XeLaTeX
- **مخزن GitHub:** [Pouriiarj/software-design-task-manager](https://github.com/Pouriiarj/software-design-task-manager)

---

## معرفی پروژه

این سامانه یک برنامهٔ خط فرمان (CLI) با پشتیبانی کامل از UTF-8 و پیام‌های دقیق فارسی است که ۱۲ داستان کاربری مدیریت حساب کاربری، فهرست‌ها و کارها را با ذخیره‌سازی درون‌حافظه‌ای (In-Memory) پیاده‌سازی می‌کند. طراحی و پیاده‌سازی پروژه بر پایهٔ سه منبع مرجع انجام شده است:
1. *Domain Storytelling* — Stefan Hofer & Henning Schwentner
2. *Object-Oriented Software Engineering (OOSE)* — Bernd Bruegge & Allen H. Dutoit
3. *Learning UML 2.0* — Russ Miles & Kim Hamilton

---

## پیش‌نیازها

- **Java Development Kit (JDK):** نسخهٔ 17 یا بالاتر (آزموده‌شده با Eclipse Temurin JDK 21)
- **Apache Maven:** نسخهٔ 3.9+

---

## راهنمای بیلد، اجرا و تست

### ۱. اجرای تست‌های واحد و رفتاری (JUnit 5)
```bash
mvn test
```
تمام **۶۴ تست** در ۱۴ کلاس تست برای پوشش کامل ۱۲ داستان کاربری، قوانین مرزی، اتمیک بودن ویرایش، کنترل دسترسی و قراردادهای مخزن اجرا می‌شوند.

### ۲. کامپایل و اجرای برنامه در خط فرمان
```bash
mvn compile
java -Dfile.encoding=UTF-8 -cp target/classes ir.ac.ptm.Main
```

---

## ساختار پوشه‌های پروژه

```text
.
├── pom.xml
├── README.md
├── docs/
│   ├── domain/
│   │   ├── domain-stories.md          # داستان‌های دامنه (۱۲ داستان با مسیرهای جایگزین جداگانه)
│   │   ├── domain-model.md            # مستند مدل دامنه (Entities و Value Objects)
│   │   ├── domain-model.puml          # نمودار مدل دامنه (+ .png و .svg)
│   │   └── stories/                   # نمودارهای ۱۲ داستان دامنه (.puml, .png, .svg)
│   ├── architecture/
│   │   └── design-decisions.md        # معماری لایه‌ای، ۵ اصل SOLID، جدول مسئولیت‌ها و قرارداد مخزن‌ها
│   ├── diagrams/
│   │   ├── class-diagram.puml         # نمودار کلاس (+ .png, .svg)
│   │   ├── object-diagram.puml        # نمودار شیء (+ .png, .svg)
│   │   ├── activity-diagram.puml      # نمودار فعالیت (+ .png, .svg)
│   │   ├── component-diagram.puml     # نمودار کامپوننت (+ .png, .svg)
│   │   ├── deployment-diagram.puml    # نمودار استقرار (+ .png, .svg)
│   │   └── sequence-diagram.puml      # نمودار توالی امتیازی (+ .png, .svg)
│   ├── verification/
│   │   ├── before-refactor.md         # اسنپ‌شات رفتار پایه پیش از بازطراحی (مرحلهٔ ۲)
│   │   └── behavior-comparison.md     # مقایسهٔ رفتار پیش و پس از بازطراحی (مرحلهٔ ۳)
│   └── report/
│       ├── report.tex                 # منبع گزارش دانشگاهی XeLaTeX (بستهٔ xepersian)
│       └── report.pdf                 # نسخهٔ PDF کامپایل‌شدهٔ گزارش نهایی
└── src/
    ├── main/java/ir/ac/ptm/
    │   ├── Main.java
    │   ├── bootstrap/AppBootstrap.java
    │   ├── model/                     # User, TaskList, Task, Priority, TaskStatus, DTOs
    │   ├── repository/                # UserRepository, TaskListRepository, TaskRepository, DataAccessException
    │   ├── repository/memory/         # InMemory*Repository implementations
    │   ├── service/                   # UserService, TaskListService, TaskService, SessionContext, PasswordHasher
    │   └── ui/ConsoleApp.java
    └── test/java/ir/ac/ptm/           # ۶۴ تست JUnit 5 برای تمام داستان‌ها و قراردادها
```

---

## مستندات و گزارش نهایی

- **داستان‌های دامنه و مدل دامنه:** [docs/domain/domain-stories.md](docs/domain/domain-stories.md) و [docs/domain/domain-model.md](docs/domain/domain-model.md)
- **تصمیم‌های طراحی و اصول SOLID:** [docs/architecture/design-decisions.md](docs/architecture/design-decisions.md)
- **مقایسهٔ رفتار پیش و پس از بازطراحی:** [docs/verification/behavior-comparison.md](docs/verification/behavior-comparison.md)
- **گزارش نهایی PDF:** [docs/report/report.pdf](docs/report/report.pdf)
