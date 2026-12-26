# Framework Conventions — Selenium Java Hybrid Automation Framework

Dokumen ini adalah **sumber kebenaran tunggal** untuk pengembangan framework ini: bagaimana menulis Page Object, test, locator, data uji, dan cara menjalankannya.

Dokumen ini **tidak** mendeskripsikan aplikasi apa yang harus diuji. Skenario, data, dan expected result berasal dari file prompt skenario terpisah (lihat §3).

---

## 1. Tujuan & Prinsip

1. **Project-agnostic, tapi tetap akurat.** Aturan ditulis mengikuti kode yang benar-benar ada di repo ini. Jika aturan generic bertentangan dengan implementasi, **implementasi yang menang**.
2. **Jangan mengarang.** File, class, method, locator, endpoint, tabel DB, dan nilai data yang tidak ada di repo atau belum diverifikasi terhadap aplikasi **tidak boleh dibuat**.
3. **Reuse, jangan duplikasi.** Sebelum membuat class/method baru, cari dulu di `src/main` dan `src/test`. Perbarui yang ada daripada membuat kembar.
4. **Perubahan sekecil mungkin.** Jangan melakukan refactor yang tidak diminta, jangan mengubah signature method yang sudah dipakai.
5. **Bukti eksekusi.** Jangan mengklaim "pass" tanpa hasil `mvn test` yang nyata.

---

## 2. Kondisi Framework Saat Ini (fakta, bukan rencana)

### 2.1 Stack teknologi (dari `pom.xml`)

| Komponen | Library | Versi |
|---|---|---|
| Bahasa | Java | 25 |
| Build | Maven | — |
| Web automation | Selenium Java | 4.52.0 |
| Test runner | TestNG | 7.12.0 |
| WebDriver management | WebDriverManager | 6.4.0 |
| Assertion | TestNG `Assert` + `SoftAssert` (di dalam `WebUI`) | — |
| Assertion tambahan | AssertJ | 3.27.7 |
| Object repository | Properties + `PropertiesHelpers` | — |
| Konfigurasi | Owner (`org.aeonbits:owner`) + Properties | 1.0.12 |
| Data dinamis | DataFaker | 2.7.0 |
| Data statis | Apache POI (xls/xlsx) | 6.0.0 |
| DB | mysql-connector-j (JDBC) | 26.7.0 |
| Test API | REST Assured (`rest-assured`, `json-path`, `json-schema-validator`) | 7.0.1 |
| Reporting | Allure Reports | 3.1.1 |
| Logging | Log4j2 API + Core, SLF4J | 2.26.1 |
| Video capture | Monte Screen Recorder | 0.7.7.0 |
| Util | commons-lang3, commons-io, json-path, jackson, aspectjweaver | — |

**Yang TIDAK ada (jadi jangan diasumsikan):** WireMock/MockServer, GitHub/CI pipeline, `testng.xml` suite file, framework mocking.

### 2.2 Peta package aktual

```text
src/main/java/com/mahendra/
├── annotations/   FrameworkAnnotation           (@author[], @category[])
├── config/        Configuration, ConfigFactory    (Owner)
├── constants/     FrameworkConstants              (semua konstanta runtime)
├── driver/        BrowserFactory, DriverManager, TargetFactory
├── enums/         AuthorType, Browser, CategoryType, FailureHandling, Platform, Project, Target
├── exceptions/    FrameworkException + exception spesifik
├── helpers/       CaptureHelpers, DatabaseHelpers, ExcelHelpers, FileHelpers,
│                  PropertiesHelpers, ScreenRecorderHelpers, SystemHelpers
├── keywords/      WebUI                           (seluruh keyword Selenium)
├── reports/       AllureManager
└── utils/         BrowserInfoUtils, DataFakerUtils, DataGenerateUtils, DateUtils,
                   DecodeUtils, LanguageUtils, LocalStorageUtils, LogUtils,
                   ObjectUtils, ReportUtils

src/test/java/com/
├── listeners/     AllureTestListener, AnnotationTransformer, Retry, TestListener
└── mahendra/
    ├── common/    BaseTest (UI), BaseApiTest (API)
    └── projects/<APP>/
        ├── <App>CommonPage / CommonPage<App>   (elemen bersama seluruh halaman)
        ├── pages/<area>/<Xxx>Page.java
        ├── testcases/<Xxx>Test.java
        └── clients/, models/           (khusus project API, contoh: projects/fakestore)
```

> Konvensi nama sudah berubah dari draft awal: enum berada di `com.mahendra.enums`, bukan `com.mahendra.annotations`. Gunakan `com.mahendra.enums.AuthorType` dan `com.mahendra.enums.CategoryType`.

### 2.3 Isi direktori penting

| Path | Isi |
|---|---|
| `src/test/resources/config/config.properties` | Konfigurasi framework/runtime (browser, wait, report, target) |
| `src/test/resources/config/data.properties` | Data uji & koneksi environment (DB, akun uji), tanpa password |
| `src/test/resources/config/secrets.properties` | Semua password. Tidak di-commit; salin dari `secrets.properties.example` |
| `src/test/resources/objects/*.properties` | Object repository (locator) — auto-load semua file `.properties` di folder ini |
| `src/test/resources/schemas/<app>/` | JSON schema untuk test API |
| `src/test/resources/allure/` | `categories.json`, `environment.xml`, `executor.json` |
| `src/main/resources/log4j2.properties` | Konfigurasi logging |
| `exports/ExportData/` | Screenshot & video |
| `docs/scenarios/` | Sumber skenario (contoh: `opencart_testcases.xlsx`) |
| `docs/howto/` | Panduan setup environment (contoh: `opencart_setup.pdf`) |
| `tools/` | Skrip bantu agent (`agentcheck.sh`, `agentrun.sh`, `dump_sheet.py`, `probe.py`) |

---

## 3. Sumber Skenario

- Skenario **tidak boleh dicipta oleh agent**. Sumbernya: file prompt skenario yang diberikan user (contoh `docs/scenarios/opencart_testcases.xlsx`).
- Ambil baris skenario dengan `ExcelHelpers` (lihat §10.2) atau `tools/dump_sheet.py`.
- **ID test case dari prompt = ID final di kode.** Contoh dari `opencart_testcases.xlsx`: `TC_RF_001` … `TC_RF_024` (RF = Register Functionality) dan `TC_LF_001` … `TC_LF_023` (LF = Login Functionality). Never invent new IDs.
- Jika sebuah skenario tidak bisa diimplementasikan di build aplikasi yang terpasang, gunakan `SkipException` **dengan penjelasan deviasi yang eksplisit** (lihat §13). Jika yang tidak bisa diimplementasikan hanya **sebagian** dari skenario (misalnya isi email yang tidak bisa diterima), lebih baik **persempit validasinya** dan catat deviasinya di kolom `Comments` pada `opencart_testcases.xlsx` — jangan skip.

---

## 4. Konfigurasi Environment

### 4.1 Tiga file properties

| File | Scope | Contoh key |
|---|---|---|
| `config/config.properties` | Perilaku framework saat runtime **dan URL aplikasi** | `BROWSER`, `HEADLESS`, `TARGET`, `WAIT_*`, `SCREENSHOT_*`, `RETRY_TEST_FAIL`, `LOCATE`, `URL_OPENCART`, `URL_OPENCART_ADMIN`, `URL_FAKESTORE_API` |
| `config/data.properties` | Data uji & koneksi environment | `DB_HOST`, `DB_NAME`, `DB_USER`, `DB_TABLE_PREFIX`, `OPENCART_TEST_EMAIL`, `OPENCART_INVALID_EMAIL`, `FAKESTORE_USERNAME` |
| `config/secrets.properties` | Password, hanya ada di komputer lokal | `DB_PASSWORD`, `OPENCART_TEST_PASSWORD`, `OPENCART_INVALID_PASSWORD`, `OPENCART_TEMP_PASSWORD`, `NEW_ACCOUNT_PASSWORD`, `FAKESTORE_PASSWORD` |

**Satu key satu sumber.** URL aplikasi hanya di `config.properties` (`URL_OPENCART`, `URL_OPENCART_ADMIN`, dibaca lewat `FrameworkConstants`); `data.properties` tidak boleh menduplikasi URL tersebut. Hal yang sama berlaku untuk semua key lain: nilai yang sama tidak boleh ada di dua file sekaligus, karena `PropertiesHelpers` hanya memberi warning (bukan error) sehingga duplikasi akan lolos diam-diam.

Ketiganya di-load otomatis oleh `PropertiesHelpers.loadAllFiles()`, yang juga me-load **semua** file `.properties` di `src/test/resources/objects/` (urutan alfabetis). Konflik key antar file akan dicatat sebagai warning (`last loaded wins`) — hindari key duplikat.

`FrameworkConstants` membaca seluruh nilai di atas lewat static block → **nilai konstanta dibaca sekali saat class pertama kali dipakai**. Untuk memuat ulang konfigurasi saat runtime gunakan `PropertiesHelpers.loadAllFiles()` atau `CommonPageOpenCart.reloadAllProperties()`.

### 4.2 Owner (opsional)

`com.mahendra.config.ConfigFactory.getConfigs().TARGET()` menyediakan akses konfigurasi bertipe (Owner, `MERGE` policy: `system:properties` > `system:env` > file). **Prioritaskan `PropertiesHelpers`/`FrameworkConstants`** karena itulah yang dipakai seluruh framework saat ini. Jangan membuat mekanisme konfigurasi keempat.

### 4.3 Jangan commit secret

Semua password ada di `secrets.properties`, yang diabaikan git. Setelah clone, salin `secrets.properties.example` menjadi `secrets.properties` lalu isi nilainya. `data.properties` di-commit, jadi jangan menulis password di sana. Aturan:

- Nilai sensitif (password DB, password akun uji, token) **tidak boleh** ditulis di source code test.
- Untuk CI, buat `secrets.properties` dari secret CI sebelum test dijalankan. `-DDB_PASSWORD=...` tidak berpengaruh, karena `PropertiesHelpers` hanya membaca file.
- Password baru: tambahkan key-nya juga di `secrets.properties.example`, dengan nilai `change-me`. Semua key harus terisi kecuali `DB_PASSWORD`: test UI gagal dimuat kalau kosong, dan itu juga menghentikan run khusus API.
- Jangan mencetak kredensial ke log, screenshot, atau report.

### 4.4 Override saat eksekusi

```bash
mvn test -DBROWSER=edge -DHEADLESS=false
```

`BROWSER` juga bisa datang dari `@Parameters("BROWSER")` milik TestNG (lihat §7.3).

---

## 5. Object Repository (Locator)

### 5.1 Format

```properties
<pageArea>.<element> = <locatorType>&&<locatorValue>
```

Contoh nyata dari `opencart_locators.properties`:

```properties
register.firstName = id&&input-firstname
register.continueButton = css&&form#form-register button[type='submit']
register.errorEmail = css&&#error-email
login.loginButton = css&&form#form-login button[type='submit']
common.myAccountDropdown = xpath&&//nav[@id='top']//span[@role='button' and contains(@class,'dropdown-toggle')][not(ancestor::form[@id='form-currency'])]
```

Aturan:

- Pemecah locator adalah `&&` (dua karakter). Nilai locator boleh mengandung `&&`? Tidak — Hindari.
- **Jenis locator yang didukung** (`ObjectUtils.LOCATOR_TYPES`): `id`, `name`, `xpath`, `cssselector`/`css selector`/`css`, `classname`/`class name`/`class`, `tagname`/`tag name`/`tag`, `linktext`/`link text`/`link`, `partiallinktext`/`partial link text`/`partial`.
- Resolusi: `ObjectUtils.getByLocatorFromConfig("register.email")` → `By`.
- Key yang tidak ada / format salah → `FrameworkException` dengan pesan jelas. Ini memaksa locator benar-benar ada di repository.
- Key harus unik lintas file di folder `objects/`. Nama file per area/scenario: `opencart_locators.properties`, `opencart_checkout_locators.properties`, dst.
- **Format ini bukan "id&&" style generik** — gunakan persis format di atas.

### 5.2 Prioritas pemilihan locator

Urutan preferensi (mengikuti implementasi yang ada):

1. `id`
2. `name`
3. `css` (CSS selector ringkas, mis. `css&&form#form-login button[type='submit']`)
4. `xpath` (hanya bila CSS tidak cukup)
5. `linktext` / `partiallinktext`
6. `classname` / `tagname`

Hindari: absolute XPath, XPath posisional rapuh, rantai CSS panjang, class generat, selector yang belum diverifikasi terhadap DOM.

### 5.3 Locator dinamis

```java
// Opsi 1 - placeholder %s, dipindai satu kali
String xpath = ObjectUtils.getXpathDynamic("//a[text()='%s']", productName);

// Opsi 2 - placeholder berindeks {{0}}, {{1}}, dipindai satu kali
String xpath2 = ObjectUtils.getXpathDynamicSafe("//a[@id='{{0}}']", id);
```

Keduanya **tidak** memakai `String.format`, sehingga:

- `%` literal pada template (mis. `//a[contains(text(),'50%')]`) tetap utuh, tidak memicu `UnknownFormatConversionException`.
- Nilai yang mengandung `%` disisipkan apa adanya.
- Nilai yang mengandung token `{{0}}` tidak diproses ulang.
- Jumlah placeholder dan jumlah argumen harus cocok; selisihnya melempar `FrameworkException` dengan pesan jelas.

Untuk dropdown/daftar dinamis di `CommonPageOpenCart` saat ini dipakai XPath yang dirakit manual — **verifikasi ulang terhadap DOM** sebelum memakai pola serupa.

### 5.4 Aturan kepemilikan file

- Satu file locator = satu area/scenario. Jangan mengedit file milik area lain kecuali diminta.
- Jangan mendefinisikan ulang key yang sudah ada.
- Locator statis → repository. Locator dinamis → di dalam Page Object.

---

## 6. WebUI Keywords (`com.mahendra.keywords.WebUI`)

`WebUI` adalah **satu-satunya** tempat interaksi Selenium. Semua Page Object dan test **wajib** memakainya. Jangan menulis `driver.findElement(...)`, `new Actions(driver)`, atau `Thread.sleep()` langsung di test/Page Object.

### 6.1 Kelompok fungsi yang tersedia

| Kelompok | Contoh method |
|---|---|
| Navigasi | `openWebsite`, `navigateToUrl`, `reloadPage`, `getCurrentUrl`, `getPageTitle`, `VerifyPageTitle`, `verifyPageContainsText` |
| Interaksi | `setText`, `setText(by,value,Keys)`, `clearText`, `clearTextCtrlA`, `clearAndFillText`, `sendKeys`, `clickElement`, `clickElement(by,timeout)`, `clickElementWithJs`, `clickLinkText`, `rightClickElement` |
| Membaca | `getTextElement`, `getAttributeElement`, `getCssValueElement`, `getSizeElement`, `getLocationElement`, `getTagNameElement`, `getWebElement`, `getWebElements`, `getListElementsText` |
| Keberadaan & state | `verifyElementVisible`, `verifyElementPresent`, `verifyElementNotVisible`, `verifyElementNotPresent`, `verifyElementClickable`, `isElementVisible`, `isElementDisplayed`, `isElementPresent`, `checkElementExist`, `verifyElementChecked`, `verifyElementTextEquals`, `verifyElementTextContains`, `verifyElementText`, `verifyElementAttributeValue`, `verifyElementHasAttribute` |
| Assertion (mengembalikan boolean) | `verifyTrue`, `verifyEquals`, `verifyContains` — ketiganya punya overload dengan pesan |
| Wait | `waitForElementVisible`, `waitForElementClickable`, `waitForElementPresent`, `waitForPageLoaded`, `waitForAlertPresent`, `waitForJQueryLoad`, `waitForAngularLoad`, `waitForElementHasAttribute` |
| Alert | `acceptAlert`, `dismissAlert`, `getTextAlert`, `setTextAlert`, `verifyAlertPresent` |
| Cookie | `getCookie`, `deleteAllCookies` |
| Select/dropdown | `selectOptionByText`, `selectOptionByValue`, `selectOptionByIndex`, `selectOptionDynamic`, `verifyOptionDynamicExist`, `getOptionDynamicTotal`, `verifyOptionTotal`, `verifySelectedByText/Value/Index` |
| Window/tab/frame | `switchToWindowOrTabByPosition/Title/Url`, `openAndSwitchNewTab/Window`, `closeCurrentWindow`, `switchToMainWindow`, `switchToLastWindow`, `verifyTotalOfWindowsOrTab`, `switchToFrameByIndex/IdOrName/Element`, `switchToDefaultContent` |
| Tabel | `getValueTableByColumn`, `checkEqualsValueOnTableByColumn`, `checkContainsValueOnTableByColumn` |
| Action/hover/scroll | `mouseHover`, `hoverOnElement`, `moveToElement`, `moveToOffset`, `dragAndDrop`, `dragAndDropHTML5`, `dragAndDropToOffset`, `scrollToElementAtTop/Center/Bottom`, `scrollToPosition` |
| Upload file | `uploadFileWithLocalForm`, `uploadFileWithSendKeys` |
| Download | `getPathDownloadDirectory`, `countFilesInDownloadDirectory`, `verifyFileContainsInDownloadDirectory`, `verifyFileEqualsInDownloadDirectory`, `verifyDownloadFileContainsName`, `verifyDownloadFileEqualsName`, `verifyFileDownloadedWithJS_Equals/Contains`, `deleteAllFileInDownloadDirectory` |
| Screenshot | `addScreenshotToReport`, `takeElementScreenshot`, `takeFullPageScreenshot`, `screenshotElement` |
| HTML5 validation | `verifyHTML5RequiredField`, `verifyHTML5ValidValueField`, `getHTML5MessageField` |
| lain-lain | `smartWait`, `stopSoftAssertAll`, `getJsExecutor`, `logConsole`, `sleep`, `setWindowSize`, `maximizeWindow`, `minimizeWindow` |

> Jangan gunakan `WebUI.sleep(...)` sebagai pola tetap. `sleep` hanya untuk jeda yang benar-benar tidak bisa diwait (mis. animasi). Gunakan explicit wait.

### 6.2 Pola assertion yang dipakai di repo ini

`WebUI.verifyEquals` / `verifyContains` / `verifyTrue` **mengembalikan boolean** dan sudah mencatat hasil ke report. Pola yang dipakai di `RegisterTest`:

```java
WebUI.verifyTrue(WebUI.verifyEquals(actual, expected), "Unexpected My Account heading");
```

- `verifyTrue`, `verifyEquals` dan `verifyContains` → hard assert (`Assert` TestNG): test berhenti di kegagalan pertama, langkah sesudahnya tidak dijalankan. Karena `verifyEquals` di dalam `verifyTrue` gagal lebih dulu, pesan milik `verifyTrue` tidak muncul; beri pesan langsung lewat `verifyEquals(actual, expected, message)`.
- Soft assert hanya ada di `verifyElementTextEquals` / `verifyElementTextContains` dengan parameter `FailureHandling.CONTINUE_ON_FAILURE`: error dikumpulkan dan dilempar saat `stopSoftAssertAll()` (dipanggil di `@AfterMethod` `BaseTest`).

### 6.3 Wait strategy

- Konfigurasi: `WAIT_DEFAULT=5`, `WAIT_IMPLICIT=10`, `WAIT_EXPLICIT=10`, `WAIT_PAGE_LOADED=40`, `WAIT_SLEEP_STEP=0`, `ACTIVE_PAGE_LOADED=true`.
- `ACTIVE_PAGE_LOADED=true` → `WebUI.smartWait()` menunggu page load pada setiap step.
- Gunakan `verifyElementVisible(by, timeout)` / `waitForElementVisible(by, timeout)` alih-alih `Thread.sleep`.
- Hindari menggabungkan implicit wait besar dengan explicit wait (im Flaky).

---

## 7. Driver Lifecycle

### 7.1 Rantai

```text
BaseTest (@BeforeMethod)
   → TargetFactory.createInstance(browser)
       → BrowserFactory (enum) .createDriver()   // Chrome / Edge / Firefox / Safari
       → atau RemoteWebDriver (TARGET=remote, Selenium Grid di REMOTE_URL:REMOTE_PORT)
   → ThreadGuard.protect(driver)
   → DriverManager.setDriver(driver)             // ThreadLocal<WebDriver>
   → test berjalan
   → BaseTest (@AfterMethod) → WebUI.stopSoftAssertAll() → DriverManager.quit()
```

### 7.2 Aturan

- **Jangan buat `WebDriver` baru di Page Object atau test.** Selalu `DriverManager.getDriver()` (dipakai otomatis oleh `WebUI`).
- **Jangan init browser di dalam test method.** `BaseTest` sudah menangani lifecycle per `@BeforeMethod`.
- `DriverManager` memakai `ThreadLocal` → aman untuk eksekusi paralel, **tetapi** surefire saat ini belum dikonfigurasi paralel. Jika ingin paralel, tambahkan konfigurasi surefire `<parallel>` + `<threadCount>` secara eksplisit (dokumentasikan di PR), dan pastikan setiap test memakai data unik.
- `ThreadGuard.protect` sudah membungkus driver — tidak perlu dibungkus lagi.
- Headless hanya didukung Chrome/Edge/Firefox (Safari melempar `HeadlessNotSupportedException`).
- `TARGET=remote` memerlukan `REMOTE_URL` + `REMOTE_PORT` yang benar; grid url invalid menghasilkan `RemoteWebDriver` null → error odd. Verifikasi grid sebelum run.

### 7.3 `BaseTest` (`com.mahendra.common.BaseTest`)

Isinya saat ini:

- `@BeforeMethod(alwaysRun = true) createDriver(@Optional("chrome") String browser)` dengan `@Parameters("BROWSER")`.
- `@AfterMethod(alwaysRun = true) closeDriver()` → `WebUI.stopSoftAssertAll()` + `DriverManager.quit()`.
- `createBrowser(String browser)` — helper untuk driver manual (dipakai bila test butuh driver di luar lifecycle TestNG).

Test **wajib** `extends BaseTest`. Jangan tulis ulang `@BeforeMethod`/`@AfterMethod` di test kecuali benar-benar butuh tambahan, dan jika butuh, panggil `super.createDriver(browser)`.

---

## 8. Page Object Conventions

### 8.1 Lokasi

```text
src/test/java/com/mahendra/projects/<APP>/pages/<area>/<Xxx>Page.java
```

Contoh aktual:

```text
projects/opencart/pages/login/LoginPage.java
projects/opencart/pages/login/RegisterPage.java
projects/opencart/pages/account/AccountPage.java
projects/opencart/pages/account/AccountSuccessPage.java
projects/opencart/pages/account/LogoutPage.java
```

Area = segment halaman (`login`, `account`, `checkout`, `cart`, ...). Tambahkan area baru hanya bila ≥2 halaman masuk ke dalamnya.

### 8.2 Isi class

```java
public class RegisterPage {

    private final By firstName = ObjectUtils.getByLocatorFromConfig("register.firstName");

    public void setFirstName(String value) {
        WebUI.setText(firstName, value);
    }

    public boolean isFormDisplayed() {
        return WebUI.verifyElementVisible(form);
    }
}
```

Aturan:

- Satu class per halaman; nama class = nama file, suffiks `Page`.
- Locator = `private final By`, di-resolve via `ObjectUtils.getByLocatorFromConfig("<key>")`.
- Satu aksi utama per method. Method komposit (mis. `fillWithKeyboard`) boleh bila alurnya tetap satu concern.
- **Tidak ada assertion di Page Object.** Method `isXxxDisplayed()` mengembalikan boolean; assertion dilakukan di test.
- Tidak ada logika spesifik test case di Page Object.
- Return type mengikuti tabel:

| Operasi | Return |
|---|---|
| Click | `void` |
| Isi input | `void` |
| Bersihkan input | `void` |
| Baca text | `String` |
| Baca atribut | `String` |
| Hitung elemen | `int` |
| Cek visibilitas | `boolean` |
| Ambil list teks | `List<String>` |

### 8.3 Shared page (elemen bersama)

`projects/opencart/CommonPageOpenCart.java` holding header, top nav, currency switcher, search, cart/wishlist, footer, plus helper `openApplication()`, `navigateTo(route)`, `login(...)`, `logout()`.

- **Semua** Page Object dan test yang butuh navigasi memakai `CommonPageOpenCart` / `openApplication()`.
- URL pattern: `BASE_URL + "index.php?route=" + route` (contoh route: `account/login`, `account/register`, `account/account`, `account/newsletter`).
- Jangan duplikasi method navigasi di Page Object lain.
- Kredensial akun uji **tidak** boleh ditulis hard-coded di source code. Ambil email dari `data.properties` dan password dari `secrets.properties` via accessor `CommonPageOpenCart.getTestAccountEmail()` / `getTestAccountPassword()` / `getNewAccountPassword()`.

---

## 9. Test Class Conventions

### 9.1 Lokasi & nama

```text
src/test/java/com/mahendra/projects/<APP>/testcases/<Xxx>Test.java
```

Suffix `Test` **wajib** — Surefire menemukan test berdasarkan naming convention (`*Test`, `Test*`, `*Tests`, `*TestCase`). Tidak ada `testng.xml` suite di repo ini.

### 9.2 ID & nama method

```text
Class:     RegisterTest.java
Method:    TC_RF_001_registerWithMandatoryFieldsOnly()
@Test description: "TC_RF_001 - Validate Registering an Account by providing only the Mandatory fields"
```

- Prefix ID = area skenario (RF = Register Functionality, LG = Login, …). Ambil dari prompt skenario.
- Method: `TC_<AREA>_<NNN>_<camelCaseDeskripsi>`.

### 9.3 Anotasi

```java
@Test(description = "TC_RF_001 - ...")
@FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.SMOKE,
        scenarioType = {ScenarioType.POSITIVE})
public void TC_RF_001_registerWithMandatoryFieldsOnly() { ... }
```

- `FrameworkAnnotation` (package `com.mahendra.annotations`) menerima `author[]`, `category[]` dan `scenarioType[]` (array; boleh satu elemen).
- Enum: `com.mahendra.enums.AuthorType` (nilai: `Mahendra`), `com.mahendra.enums.CategoryType` (`SMOKE`, `SANITY`, `FUNCTIONALITY`, `API`), `com.mahendra.enums.ScenarioType` (`POSITIVE`, `NEGATIVE`, `REGRESSION`). Tambahkan nilai baru hanya bila memang dipakai.
- `scenarioType` wajib diisi setiap test: `POSITIVE` = alur valid yang harus berhasil, `NEGATIVE` = aplikasi harus menolak data yang salah, `REGRESSION` = verifikasi ulang perilaku yang sudah ada (UI, metadata halaman, link, environment).
- Retry otomatis dipasang oleh `com.listeners.AnnotationTransformer` → `com.listeners.Retry`, dengan batas `RETRY_TEST_FAIL` (config, default 1). Setiap retry memulai browser baru.
- `AnnotationTransformer` didaftarkan ke TestNG lewat `src/test/resources/META-INF/services/org.testng.ITestNGListener`. Tanpa file itu TestNG tidak pernah memuat transformer sehingga retry tidak pernah aktif. Transformer ini juga mempertahankan semantics `@Ignore` milik TestNG (method/class/package).
- `category` juga menjadi grup TestNG lewat `AnnotationTransformer`, jadi test bisa difilter dengan `-Dgroups=SMOKE` tanpa menulis `@Test(groups = ...)`. Method setup baru (`@BeforeMethod`/`@BeforeClass`) wajib `alwaysRun = true`, karena TestNG melewatinya saat memfilter grup lewat `testng.xml`.
- Semua test UI `extends BaseTest`; test API `extends BaseApiTest` (lihat §9.7).

### 9.4 Struktur isi test

```java
public class RegisterTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final RegisterPage registerPage = new RegisterPage();
    private final AccountSuccessPage accountSuccessPage = new AccountSuccessPage();

    private void openRegisterPage() {
        commonPage.openApplication();
        commonPage.navigateTo("account/register");
    }

    @Test(description = "TC_RF_001 - ...")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.SMOKE)
    public void TC_RF_001_registerWithMandatoryFieldsOnly() {
        openRegisterPage();
        // Arrange → Act → Assert
    }
}
```

- Helper privat boleh di dalam test class (setup per scenario), tapi **bukan** logika reusable lintas test → taruh di Page Object.
- Data unik per test: `"auto" + System.currentTimeMillis() + "@gmail.com"` atau `DataFakerUtils.getFaker().internet().emailAddress()`.
- Assertion di test, tidak di Page Object.
- Jangan `Thread.sleep`, jangan `driver.` langsung.

### 9.5 TestNG lifecycle & DataProvider

- Gunakan `@BeforeMethod`/`@AfterMethod` milik `BaseTest`; jangan duplikasi.
- DataProvider bila skenario data-driven (contoh: daftar email invalid).

```java
@DataProvider(name = "invalidEmails")
public Object[][] invalidEmails() {
    return new Object[][]{{"pavanol"}, {"pavanol@"}, {"pavanol@gmail"}, {"pavanol@@gmail.com"}};
}
```

### 9.6 Test independen

Setiap test harus bisa dijalankan sendiri (`mvn test -Dtest=RegisterTest#TC_RF_001_registerWithMandatoryFieldsOnly`). Jangan bergantung pada test lain, dan jangan bergantung pada urutan.

### 9.7 Test API

Contoh: `projects/fakestore`, dengan skenario di `docs/scenarios/fakestore_api_testcases.xlsx`.

- Test `extends BaseApiTest` (base URL dan timeout, tanpa browser), nama class berakhiran `ApiTest`, dan kategorinya selalu memuat `CategoryType.API`.
- Class di `clients/` berisi satu method per endpoint dan mengembalikan `Response`, tanpa assertion. Assertion tetap di test.
- `ApiRequests.request()` memakai `ApiReport.filter()`: setiap request, `statusCode(...)`, dan `body(...)` otomatis menjadi step di Allure dengan nilai expected dan actual, serta lampiran JSON request dan response. Untuk perbandingan lain pakai `assertEquals(actual, expected, "nama step")` dari `BaseApiTest`, bukan dari TestNG.
- Nilai field `password` dan `token` disembunyikan oleh `ApiReport.mask()`. Kalau API punya field rahasia lain, tambahkan namanya di sana.
- Judul dan deskripsi di report diambil dari `docs/scenarios/<project>_api_testcases.xlsx` berdasarkan ID di awal nama method (`TC_PD_001_...`).
- Assertion mengikuti perilaku API yang sebenarnya. Penyimpangan dari praktik REST ditulis sebagai komentar `// Deviation: ...` di test dan di kolom `Comments` sheet.
- Fake Store tidak menyimpan hasil POST/PUT/PATCH/DELETE, jadi test tidak perlu membersihkan data. `TC_PD_012` gagal bila perilaku ini berubah.
- `POST /users` menjawab id 1 atau 11 secara acak: jangan memeriksa nilai id-nya.

---

## 10. Test Data & Fixture

| Sumber | Mekanisme | Contoh |
|---|---|---|
| Data statis di config | `PropertiesHelpers.getValue("OPENCART_TEST_EMAIL")` | akun uji |
| Excel | `ExcelHelpers` (POI) | `docs/scenarios/opencart_testcases.xlsx` |
| Random | `DataFakerUtils.getFaker()` | email, nama, alamat |
| Generator | `DataGenerateUtils` | helper generate data |
| DB | `DatabaseHelpers` | validasi data tersimpan |
| Database | `DatabaseHelpers` | lihat §11 |

### 10.1 Aturan

- **Jangan hard-code nilai dinamis di dalam test method.** Ambil dari Faker / properties / Excel.
- Jangan letakkan kredensial di source code test. Password akun uji → `secrets.properties` (`OPENCART_TEST_PASSWORD`); password untuk akun yang dibuat test → `secrets.properties` (`NEW_ACCOUNT_PASSWORD`), diakses via `CommonPageOpenCart.getNewAccountPassword()`. Jangan menulis literal password di test.
- Email unik per run: `"auto" + System.currentTimeMillis() + "@gmail.com"` (pola yang sudah dipakai di `RegisterTest`) atau `DataFakerUtils.getFaker().internet().emailAddress()`.
- `ExcelHelpers` bersifat **instance-based** (`new ExcelHelpers().setExcelFile(path, sheet)`), bukan static.

### 10.2 ExcelHelpers — API yang tersedia

```java
ExcelHelpers excel = new ExcelHelpers();
excel.setExcelFile(path, sheetName);              // set file + sheet, header jadi nama kolom
Object[][] data = excel.getExcelData(path, sheetName);
Object[][] rows = excel.getDataFromSpecificRows(path, sheetName, new int[]{1, 3, 5});
Object[][] hash  = excel.getDataHashTableFromSpecificRows(path, sheetName, new int[]{1, 2});
String cell     = excel.getCellData(rowNum, "ColumnName");
```

Pola: baris pertama file Excel dianggap header.

---

## 11. Database Testing

Helper yang tersedia (`com.mahendra.helpers.DatabaseHelpers`):

```java
// Nama tabel disusun dari DB_TABLE_PREFIX (jangan tulis prefix-nya manual)
String table = DatabaseHelpers.getTableName("customer");     // -> oc_customer

// Tanpa parameter
String value = DatabaseHelpers.getSingleValue("SELECT firstname FROM " + table + " WHERE email = '...'");
int count    = DatabaseHelpers.getRowCount("SELECT COUNT(*) FROM " + table);

// Dengan parameter (PreparedStatement - WAJIB untuk nilai dari data uji)
String value = DatabaseHelpers.getSingleValue(
        "SELECT firstname FROM " + table + " WHERE email = ?", email);
int count    = DatabaseHelpers.getRowCount(
        "SELECT COUNT(*) FROM " + table + " WHERE email = ?", email);

// Mengubah data (INSERT / UPDATE / DELETE) - untuk setting store on/off saat test
int affected = DatabaseHelpers.executeUpdate(
        "UPDATE " + table + " SET `value` = ? WHERE `key` = ?", value, key);
```

Konfigurasi (di `data.properties`): `DB_HOST`, `DB_NAME`, `DB_USER`, `DB_TABLE_PREFIX` (OpenCart: `oc_`). `DB_PASSWORD` ada di `secrets.properties`.

Aturan:

- **Selalu pakai placeholder `?` + parameter** untuk nilai yang berasal dari data uji. Helper sudah memakai `PreparedStatement`, jadi tidak perlu menyambung string ke SQL.
- **Prefix tabel selalu dari `DatabaseHelpers.getTableName(...)`** (berasal dari `DB_TABLE_PREFIX`). Jangan menulis `oc_` atau prefix lain langsung di query.
- Tutup `Connection`/`Statement`/`ResultSet` (helper sudah memakai try-with-resources).
- **Jangan menaruh SQL di Page Object** atau di dalam `WebUI`.
- Membersihkan data uji yang dibuat (hapus customer uji) bila skenario mengharuskannya.
- `getRowCount()` mengharapkan query yang mengembalikan satu nilai numerik (mis. `SELECT COUNT(*) ...`).
- Jangan mengasumsikan semua project memakai MySQL — helper ini MySQL-specific.

---

## 12. Reporting, Screenshot, Logging

| Sistem | Lokasi output | Pemicu |
|---|---|---|
| Allure | `target/allure-results` | `AllureManager`, listener `com.listeners.AllureTestListener` |
| Screenshot | `exports/ExportData/Images` | `CaptureHelpers`, `WebUI.takeFullPageScreenshot` |
| Video | `exports/ExportData/Videos` | `ScreenRecorderHelpers` (jika `VIDEO_RECORD=yes`) |
| Log | Log4j2 (`log4j2.properties`) | `LogUtils.info/warn/error` |

Aturan:

- Konfigurasi screenshot per status: `SCREENSHOT_PASSED_TCS`, `SCREENSHOT_FAILED_TCS`, `SCREENSHOT_SKIPPED_TCS`, `SCREENSHOT_ALL_STEPS` (`yes`/`no`).
- `AllureTestListener` menempelkan screenshot + browser info + video otomatis, kecuali bila tidak ada driver (test API).
- `AllureTestListener` juga mengelompokkan report otomatis dari nama class: Suites = `UI` atau `API` → modul, Behaviors = epic `UI` atau `API` → feature per modul (`AddToCartTest` → "Add To Cart"; akhiran `ApiTest` → `API`). Jangan menulis `@Epic`/`@Feature`/`@Suite` di test, karena akan ditimpa.
- Info environment di report ditulis `AllureManager.setAllureEnvironmentInformation(...)` saat run dimulai. Judul report diatur di `pom.xml` (`allure-maven` → `executorInfo` → `reportName`).
- Hasil lama di `target/allure-results` ikut masuk report berikutnya. Jalankan `mvn clean test` untuk report yang bersih.
- Metadata dari `@FrameworkAnnotation` (author / category / scenarioType) dipetakan ke label Allure (`owner`, `tag`, `tag`; Allure hanya menampilkan nama label bawaan) oleh `AllureTestListener`. Extent Report sudah dihapus — log langkah di `WebUI` memakai `AllureManager.pass/fail/warning/info` (step Allure).
- `com.listeners.TestListener` saat ini **kosong** — jangan andalkan padanya.
- Laporkan status test yang gagal apa adanya. Jangan meredam laporan dengan log tambahan yang berlebihan.
- Jangan pernah menampilkan kredensial di log/screenshot/report.
- Deskripsi `@Test` harus informatif (memuat ID skenario).

---

## 13. Exception Handling & Skip Policy

Exception tersedia di `com.mahendra.exceptions`: `FrameworkException`, `HeadlessNotSupportedException`, `InvalidPathForExcelException`, `InvalidPathForFilesException`, `InvalidRemoteWebDriverURLException`, `TargetNotValidException`.

Aturan:

- Exception framework dilempar dengan pesan yang menjelaskan **akar masalah + konteks**, bukan "error occurred".
- **Dilarang** menyembunyikan kegagalan dengan `SkipException`, `@Test(enabled=false)`, melempar exception generik, atau melemahkan assertion.
- `SkipException` **hanya** boleh untuk keterbatasan aplikasi/dokumentasi yang benar-benar terverifikasi, dan pesannya harus menyebut deviasi secara spesifik. Saat ini **tidak ada** `SkipException` di repo: skenario yang tidak bisa dijalankan di build yang terpasang dihapus dari `opencart_testcases.xlsx` (dan diurutkan ulang), sedangkan skenario yang hanya bisa divalidasi sebagian dipersempit validasinya dan dicatat di kolom `Comments` pada `opencart_testcases.xlsx`.
- Deviasi harus tercatat di dokumen skenario (kolom catatan pada `opencart_testcases.xlsx`) atau di Javadoc class Page Object.

---

## 14. Maven & Eksekusi

### 14.1 Perintah

```bash
# Kompilasi saja (verifikasi cepat)
mvn -o -DskipTests compile

# Satu test class
mvn -o test -Dtest=RegisterTest

# Satu method
mvn -o test -Dtest=RegisterTest#TC_RF_001_registerWithMandatoryFieldsOnly

# Satu kategori dari @FrameworkAnnotation (SMOKE / SANITY / FUNCTIONALITY / API)
mvn -o test -Dgroups=SMOKE

# Hanya test API / hanya test UI / smoke API
mvn -o test -Dgroups=API
mvn -o test -DexcludedGroups=API
mvn -o test "-Dtest=*ApiTest" -Dgroups=SMOKE

# Seluruh suite (UI dan API)
mvn -o test

# Generate + open report Allure
mvn -o allure:report
mvn -o allure:serve
```

- Surefire sudah dikonfigurasi dengan `allure.results.directory=target/allure-results` dan javaagent aspectjweaver.
- Tambahkan `-o` (offline) bila repo lokal sudah terisi; tanpa `-o` Maven mengunduh dependency.
- **Jalankan test terkecil dulu**, baru suite penuh.
- Tidak ada `testng.xml` di repo. Jika suite file dibutuhkan, buat di root (`testng.xml`) dan rujuk lewat `-DsuiteXmlFile=testng.xml` — konfirmasikan dulu ke user.

### 14.2 Environment yang dibutuhkan

Web test memerlukan:

1. OpenCart terinstall & aktif di `http://localhost/opencart/upload/` (panduan: `docs/howto/opencart_setup.pdf`).
2. MySQL aktif dengan database `openshop` (user `root`), tabel berawalan `oc_`.
3. Chrome/Edge/Firefox terinstall + WebDriverManager (unrestricted download).

Test API hanya memerlukan koneksi internet ke `https://fakestoreapi.com`.

Bila environment tidak tersedia, laporkan sebagai **blocker eksternal** secara eksplisit — jangan menandai test "pass".

---

## 15. Workflow Wajib untuk AI Agent

### 15.0 Pipeline Pembuatan Test

Pilih pipeline sesuai lapisan yang diminta skenario.

**Web Testing**

```text
Web Test Prompt
↓
Application Analysis
↓
Page / DOM Analysis
↓
Page Object Creation / Update
↓
Locator Repository
↓
Test Data / Utilities
↓
TestNG Test
↓
Execution and Validation
```

**DB Testing**

```text
DB Test Prompt
↓
Database Analysis
↓
Configuration
↓
DB Utilities
↓
Queries
↓
DB Test
```

> **Prioritas saat ini: Web Testing lebih dulu.** Pipeline DB hanya dijalankan bila skenario yang diberikan benar-benar memintanya. Jangan membuat class/query DB "siap pakai" tanpa kebutuhan eksplisit — lihat §11.

Mapping pipeline → bagian dokumen:

| Tahap | Web | DB |
|---|---|---|
| Analisis | §5 (locator), §7 (driver) | §11 |
| Komponen inti | §8 (Page Object) | §11 (helper) |
| Data | §10 | §10 |
| Test | §9 | §9 (pola test yang sama) |
| Validasi | §14 | §14 |

### 15.1 Urutan kerja umum

Untuk setiap permintaan:

```text
1. Baca prompt skenario → identifikasi ID, area, expected result
2. Inspect repo (src/main, src/test, resources, pom) → temukan komponen yang bisa dipakai ulang
3. Verifikasi aplikasi (browser/MCP) → DOM asli, locator, perilaku
4. Update/buat locator di src/test/resources/objects/*.properties  (format type&&value)
5. Update/buat Page Object di projects/<APP>/pages/<area>/
6. Siapkan data uji (Faker / properties / Excel / DB)
7. Tulis/ubah Test di projects/<APP>/testcases/ (extends BaseTest)
8. mvn -o -DskipTests compile  → perbaiki error compile
9. mvn -o test -Dtest=<Xxx>Test → analyze failure nyata
10. Perbaiki akar masalah (bukan assertion) → ulangi
11. Jalankan suite relevan
12. Laporkan hasil eksekusi apa adanya
```

Aturan tambahan:

- Jangan lompat dari scenario langsung menulis test method bila Page Object/locator belum ada.
- Jangan membuat file duplikat; perbarui yang ada.
- Jangan menyentuh file milik area lain kecuali diminta.
- Jangan menambahkan dependency baru kecuali diminta.
- Selesaikan dengan checklist §17.

---

## 16. Larangan (Hard Rules)

1. Jangan membuat locator, endpoint, tabel/kolom DB, atau data yang tidak terverifikasi.
2. Jangan menulis interaksi Selenium di luar `WebUI`.
3. Jangan membuat `WebDriver` di luar `BaseTest`/`TargetFactory`.
4. Jangan membuat `WebDriver` kedua di Page Object/test.
5. Jangan meletakkan assertion di Page Object.
6. Jangan memakai `Thread.sleep()` sebagai pola.
7. Jangan menduplikasi utility yang sudah ada (`WebUI`, `ExcelHelpers`, `PropertiesHelpers`, `DatabaseHelpers`, `DataFakerUtils`, `ObjectUtils`).
8. Jangan membuat package/class kedua untuk layer yang sama (mis. `pages/` generik di samping `projects/<APP>/pages/`).
9. Jangan mengubah dependency versi tanpa alasan valid.
10. Jangan commit secret, kredensial, atau token.
11. Jangan men-disable test atau melemahkan assertion untuk "hijau".
12. Jangan meninggalkan kode debug (`System.out.println` permanen, `Thread.sleep`, `.only`), file temporary, atau skip yang tidak terdokumentasi.
13. Jangan mengklaim hasil eksekusi tanpa bukti.
14. Jangan menyambung nilai data uji ke dalam string SQL — gunakan placeholder `?` + parameter pada `DatabaseHelpers`.
15. Jangan menulis kredensial (email/password akun uji, password DB, token) langsung di source code test.

---

## 17. Checklist Definition of Done

**Struktur**
- [ ] File baru benar-benar dibutuhkan; tidak ada duplikat.
- [ ] Package & nama class sesuai konvensi repo.
- [ ] Halaman yang diuji benar-benar diinspeksi di browser.

**Locator**
- [ ] Semua locator terverifikasi terhadap DOM nyata.
- [ ] Format `type&&value` benar; key ada di `objects/*.properties`.
- [ ] Tidak ada XPath absolut/posisional rapuh.

**Arsitektur**
- [ ] Page Object: locator privat, tanpa assertion, satu Concern per method.
- [ ] Test: `extends BaseTest`, navigasi via Common Page, assertion di test.
- [ ] WebDriver lifecycle tetap di `BaseTest`.
- [ ] Data dinamis dari Faker/properties/Excel — tidak hard-coded.

**Eksekusi**
- [ ] `mvn -o -DskipTests compile` sukses.
- [ ] Test target dijalankan dan hasilnya dicatat.
- [ ] Kegagalan dianalisis dari output nyata, lalu diperbaiki di akarnya.
- [ ] Blocker environment didokumentasikan eksplisit.

**Kebersihan**
- [ ] Tidak ada file debug, skip tanpa penjelasan, atau perubahan tak terkait.
- [ ] Tidak ada secret baru di source.

---

## 18. Deviasi & Kekurangan (status saat ini)

### 18.1 Yang masih terbuka

| Item | Status | Dampak / Rekomendasi |
|---|---|---|
| `testng.xml` | Tidak ada | Test ditemukan Surefire lewat suffix `*Test`. Tidak blocking, tetapi grouping suite (per area/per kategori) tidak bisa didefinisikan. Buat hanya bila diminta. |
| Parallel execution | Nonaktif | `DriverManager` sudah `ThreadLocal`, Surefire belum `parallel`. Menyalakannya butuh konfigurasi `<parallel>`/`<threadCount>` + data uji unik per test. |
| `com.listeners.TestListener` | Kosong | Jangan andalkan pada class ini untuk logging/report; yang bekerja adalah `AllureTestListener`. |
| Owner (`Configuration`/`ConfigFactory`) | Tidak terpakai | Dead code saat ini — seluruh framework memakai `PropertiesHelpers`/`FrameworkConstants`. Hapus atau mulai dipakai, jangan biarkan jadi mekanisme konfigurasi paralel. |
| Extent Report dihapus | Selesai | Framework memakai Allure Report saja. Jangan menambah sistem reporting kedua. |
| Fitur gift certificate tidak ada di build yang terpasang | Build OpenCart lokal tidak punya tabel voucher, setting `total_voucher_status`, maupun section 'Use Gift Certificate' di halaman cart | Skenario gift certificate tidak bisa dijalankan apa adanya. Kalau build-nya diganti, restore skenario dari riwayat git `docs/scenarios/opencart_testcases.xlsx`. |

### 18.2 Yang sudah diperbaiki

| Item | Perubahan | Verifikasi |
|---|---|---|
| Kredensial hard-coded di `CommonPageOpenCart` | `TEST_EMAIL` / `TEST_PASSWORD` kini dibaca dari `data.properties` (`OPENCART_TEST_EMAIL` / `OPENCART_TEST_PASSWORD`), diakses via `getTestAccountEmail()` / `getTestAccountPassword()`; `requiredValue()` melempar `FrameworkException` bila key kosong. | Smoke check: kredensial terbaca dari properties, `BASE_URL` benar. |
| `DatabaseHelpers` memakai `Statement` | `getSingleValue` / `getRowCount` kini memakai `PreparedStatement` + placeholder `?` (`bindParameters`), try-with-resources. Signature lama tetap kompatibel. | `mvn -o -DskipTests test-compile` sukses; call site `RegisterTest` diubah ke `?` + parameter. |
| `ObjectUtils.getXpathDynamic` | Tidak lagi `String.format`. Template dipindai sekali: `%s` berurutan, `%%` → `%`, `%` literal tetap utuh, nilai berisi `%` disisipkan verbatim. `getXpathDynamicSafe` (`{{n}}`) dipindai sekali juga, nilai berisi token tidak diproses ulang. Selisih placeholder/argumen → `FrameworkException`. | 9 kasus (termasuk `%` literal, nilai berisi `%`, `{{0}}` di nilai, argumen berlebih/kurang, index invalid) diuji dan menghasilkan output yang benar. |
| Prefix tabel `oc_` hard-coded di SQL test | Helper baru `DatabaseHelpers.getTableName("customer")` menyusun nama tabel dari `DB_TABLE_PREFIX`. `RegisterTest` kini memakai konstanta `CUSTOMER_TABLE` (hasil `oc_customer`), tidak ada lagi literal `oc_` di query. | Smoke check: `getTableName("customer")` → `oc_customer`; `mvn -o -DskipTests test-compile` sukses. |
| Password akun baru hard-coded di `RegisterTest` | 7 literal password diganti konstanta `NEW_ACCOUNT_PASSWORD`, dibaca dari `secrets.properties` (`NEW_ACCOUNT_PASSWORD`) via `CommonPageOpenCart.getNewAccountPassword()`. | Smoke check: password terbaca dari properties; `mvn -o -DskipTests test-compile` sukses. |
| Duplikasi URL OpenCart | `data.properties` tidak lagi menyimpan `OPENCART_URL` / `OPENCART_ADMIN_URL`. Satu sumber URL: `config.properties` (`URL_OPENCART`, `URL_OPENCART_ADMIN`) yang dibaca `FrameworkConstants`. | Smoke check: `BASE_URL` = `http://localhost/opencart/upload/`, `URL_CMS_USER` = `.../upload/admin/`; grep `OPENCART_URL` → tidak ada sisa di `src/`. |
| Skenario yang tidak bisa dijalankan di build terpasang | `TC_RF_008` (Password ≠ Password Confirm), `TC_RF_011` (nomor telepon invalid), `TC_RF_024` (Password Confirm tidak diisi) dihapus dari sheet `Register` pada `opencart_testcases.xlsx` dan dari `RegisterTest`. Sisa ID diurutkan ulang menjadi `TC_RF_001` … `TC_RF_024`; jumlah test case TS_001 pada sheet `Test Scenarios` → 24. | `mvn -o test -Dtest=RegisterTest` → 24 test, 0 skipped, 0 failure. |
| Validasi email pada `TC_RF_002` dipersempit (tidak di-skip) | Env lokal tidak punya mail server (SMTP `localhost:25` tidak hidup), jadi email konfirmasi tidak bisa diterima. Validasi berhenti di konfirmasi `'Thank you for registering'` yang tampil di halaman `account/success` untuk akun yang menunggu approval (customer group `Wholesale`): test sempat mengubah setting store `config_customer_group_display` menjadi `["1","3"]` dan mengembalikannya di blok `finally`. Deviasi dicatat di kolom `Comments` sheet `Register`. | `mvn -o test -Dtest=RegisterTest#TC_RF_002_registrationConfirmationIsDisplayed` → pass, tanpa skip; setting store kembali ke `["1"]`. |
| Locator & helper baru untuk skenario di atas | Locator `register.customerGroup` (`id&&input-customer-group`) dan `accountSuccess.registrationConfirmation` (paragraf konfirmasi) ditambahkan di `opencart_locators.properties`; `RegisterPage.selectCustomerGroup(...)` dan `AccountSuccessPage.getRegistrationConfirmation()/isRegistrationConfirmationDisplayed()` ditambahkan di Page Object; `DatabaseHelpers.executeUpdate(query, params)` ditambahkan untuk mengubah setting store. | `mvn -o -DskipTests test-compile` sukses; `mvn -o test -Dtest=RegisterTest` → 24 test, 0 skipped, 0 failure. |
| Skenario TS_002 - Login Functionality diimplementasikan | `LoginTest` (TC_LF_001 … TC_LF_023) memakai Page Object yang sudah ada (`LoginPage`, `ForgotPasswordPage`, `AccountPage`, `RegisterPage`, `ChangePasswordPage`) dan `CommonPageOpenCart`. Locator baru `login.pageWarning` (`css&&#account-login .alert-danger`); method baru di `LoginPage`: `fillEmail`, `fillPassword`, `getWarningText`, `getPageWarningText`, `isPageWarningDisplayed`, `isLoginButtonDisplayed`, `isEmailFieldDisplayed`, `isPasswordFieldDisplayed`, `isReturningCustomerHeadingDisplayed`, `isNewCustomerHeadingDisplayed`; method baru di `CommonPageOpenCart`: `getInvalidAccountEmail`, `getInvalidAccountPassword`, `getTempPassword`, `isLoggedIn`, `isLoginOptionPresent`, `isLogoutOptionPresent`; keyword baru `WebUI.deleteAllCookies()`; key baru di `data.properties`: `OPENCART_INVALID_EMAIL`, `OPENCART_INVALID_PASSWORD`, `OPENCART_TEMP_PASSWORD`. | `mvn -o test -Dtest=LoginTest` → 23 test, 0 skipped, 0 failure; `mvn -o test` (suite penuh) → 47 test, 0 failure. |
| Skenario login negatif saling memengaruhi | Aplikasi menyimpan attempt login per e-mail di tabel `customer_login` (prefix dari `DB_TABLE_PREFIX`) dan mengunci e-mail setelah 5 attempt. `LoginTest` menghapus attempt sebelum dan sesudah skenario negatif (`clearLoginAttempts`), sehingga urutan skenario tidak memengaruhi hasil. | `mvn -o test -Dtest=LoginTest` → 23 test pass; `select * from oc_customer_login` → tidak ada sisa attempt untuk e-mail uji. |
| Deviasi TS_002 | Alur aplikasi berbeda dari Expectation Result sheet: (1) `TC_LF_009` — membuka Login page dengan token aktif membatalkan sesi (`Warning: Invalid token session. Please login again!`), jadi tombol back logout; (2) `TC_LF_012` — warning lockout tampil pada submission ke-6 (bukan ke-5); (3) `TC_LF_014` — context menu browser native tidak bisa dibuka WebDriver, validasi dipersempit ke field password yang ter-mask; (4) `TC_LF_016` — password akun uji diubah sementara lalu hash asli dipulihkan dari database; (5) `TC_LF_017` — WebDriver selalu memakai profil baru, jadi validasi dilakukan dengan membuka ulang aplikasi di browser yang sama; (6) `TC_LF_018` — timeout sesi tidak bisa ditunggu dan aplikasi tidak menampilkan pesan expiry, expiry disimulasikan dengan menghapus cookie sesi; (7) `TC_LF_021` — Login page tidak punya H1, heading divalidasi lewat heading section; (8) `TC_LF_022`/`TC_LF_023` — UI checklist & matriks multi browser tidak tersedia. Semua deviasi tercatat di kolom `Comments` sheet `Login` pada `opencart_testcases.xlsx`. | `python tools/update_login_comments.py` → 12 baris ter-update; `mvn -o test -Dtest=LoginTest` → 23 test, 0 failure. |
| Password akun uji pada sheet scenario tidak sama dengan data uji | `Test Data` sheet `Login` menulis password yang berbeda huruf besar/kecilnya dari password yang tersimpan pada record customer (`OPENCART_TEST_PASSWORD` di `secrets.properties`). Test memakai nilai dari `secrets.properties`; selisih ini dicatat di kolom `Comments` sheet `Login`. | `password_verify` cocok untuk nilai di `secrets.properties` dan gagal untuk nilai di sheet. |
| Skenario TS_003 - Logout Functionality diimplementasikan | `LogoutTest` (TC_LG_001 … TC_LG_011) memakai Page Object baru `LogoutPage` (route=account/logout) serta `CommonPageOpenCart` (drop menu 'My Account', Right Column). Locator baru: `logout.heading`, `logout.message`, `logout.continueButton`, `logout.breadcrumb`, `logout.breadcrumbItem`, `common.rightColumnLogoutLink`. `CommonPageOpenCart.clickMyAccountDropdownItem(...)` tidak lagi menutup drop menu yang sudah terbuka (klik pada toggle menutup menu), dan `myAccountDropdownItems()` menjadi publik sebagai `getMyAccountDropdownItems()`. | `mvn -o test -Dtest=LogoutTest` → 11 test, 0 skipped, 0 failure; `mvn -o test` (suite penuh) → 58 test, 0 failure. |
| Deviasi TS_003 | (1) `TC_LG_003` — WebDriver selalu memakai profil baru, jadi restart proses browser akan menghapus cookie sesi; validasi dipersempit ke pembukaan ulang aplikasi di sesi browser yang sama; (2) `TC_LG_007` — perangkat kedua tidak tersedia, dipakai sesi browser kedua; customer session terikat pada cookie browser, sehingga logout di browser pertama **tidak** mengakhiri sesi browser kedua (deviasi dari ER-1, skenario memvalidasi perilaku aplikasi); (3) `TC_LG_010` — UI checklist reference document tidak tersedia, validasi ke elemen struktural; (4) `TC_LG_011` — multi environment tidak dapat dijalankan dalam satu test run. Semua deviasi tercatat di kolom `Comments` sheet `Logout`. | `python tools/update_logout_comments.py` → 5 baris ter-update; `mvn -o test` → 58 test, 0 failure. |
| Skenario TS_011 - Home Page diimplementasikan | `HomePageTest` (TC_HP_001 … TC_HP_010) memakai Page Object baru `HomePage` (hero carousel, section `Featured`, partner carousel) plus `CommonPageOpenCart`, `SearchResultPage`, `ProductPage`, `CartPage`, `CategoryPage`, `CheckoutPage`, `OrderSuccessPage`. Locator baru di `opencart_locators.properties`: `home.*` (container, carousel, slide, indicator, prev/next, featured, partner) dan `orderSuccess.container` (`#common-success`). | `mvn -o test -Dtest=HomePageTest` → 10 test, 0 skipped, 0 failure. |
| Bug `WebUI.getOptionDynamicTotal` pada dropdown `<select>` | Helper itu menghitung jumlah **elemen yang cocok dengan locator**, bukan jumlah `<option>`, jadi untuk `select` selalu bernilai 1. Dua helper baru ditambahkan di `WebUI`: `getOptionTotal(By)` (jumlah `<option>` dari sebuah `Select`) dan `getSelectedOptionIndex(By)` (posisi opsi terpilih). `CheckoutPage.selectFirstZone()` kini memakainya. | `mvn -o test -Dtest=HomePageTest` → TC_HP_002 (checkout guest) pass; zona shipping UK terisi 107 opsi. |
| Halaman order success tidak terdeteksi | `orderSuccess.heading` (`#content h1`) juga ada di halaman checkout, jadi tunggu halaman sukses selalu "pass" although URL masih `checkout/checkout`. Menunggu `#common-success` (container unik halaman sukses) via `OrderSuccessPage.waitUntilDisplayed(int)`. | `mvn -o test -Dtest=HomePageTest` → 10 test, 0 failure. |
| Deviasi TS_011 | (1) `TC_HP_002` — order dibuat sebagai guest order; (2) `TC_HP_005`/`TC_HP_007` — slider build ini carousel Bootstrap, bukan Swiper; pagination bullet = tombol `carousel-indicators`; ER-5 (drag mouse) tidak didukung carousel Bootstrap (hanya touch), validasi dipersempit ke drag + carousel tetap dapat dipakai; (3) `TC_HP_009` — UI checklist reference document tidak tersedia, validasi ke elemen struktural; (4) `TC_HP_010` — multi environment tidak dapat dijalankan dalam satu test run. Semua deviasi tercatat di kolom `Comments` sheet `Home Page`. | `python tools/update_home_comments.py` → 10 baris ter-update; `mvn -o test -Dtest=HomePageTest` → 10 test, 0 failure. |
| Skenario TS_005 - Search Functionality diimplementasikan | `SearchTest` (TC_SF_001 … TC_SF_020) memakai Page Object baru `SearchPage` (route=product/search: field 'Search Criteria', drop down 'Category', opsi 'Search in product descriptions' dan 'Search in subcategories', tombol 'Search') dan `SearchResultPage` yang diperluas (display control: 'Product Compare', 'List'/'Grid', 'Sort By', 'Show', daftar produk, pesan 'no product'). Locator baru di `opencart_locators.properties`: `search.heading`, `search.criteriaInput`, `search.criteriaLabel`, `search.descriptionCheckbox`, `search.categorySelect`, `search.categoryOption`, `search.subCategoryCheckbox`, `search.searchButton`, `search.resultsHeading`, `search.displayControl`, `search.compareLink`, `search.listButton`, `search.gridButton`, `search.sortDropdown`, `search.sortOption`, `search.limitDropdown`, `search.limitOption`, `search.resultProductImage`, `search.resultProductDescription`, `search.wishListButton`, `search.compareProductButton`, `search.productList` dan `common.siteMapSearchLink`; `search.noResultMessage` dipersempit ke `#content > p` agar tidak ikut cocok dengan deskripsi produk. | `mvn -o test -Dtest=SearchTest` → 20 test, 0 skipped, 0 failure. |
| Klasifikasi otomatisasi TS_005 | Kolom `Test Type` pada sheet `Search` diisi untuk seluruh skenario: 20 skenario `Automation` dan 2 skenario `Manual` (`TC_SF_021` — UI checklist reference document tidak tersedia; `TC_SF_022` — multi environment tidak dapat dijalankan dalam satu test run). Dua skenario `Manual` tidak diimplementasikan sebagai test. | `python tools/update_search_comments.py` → 22 baris ter-update (kolom `Test Type` dan `Comments`). |
| Tombol search icon tertutup drop menu 'My Account' | Setelah customer login, drop menu 'My Account' menutupi tombol search icon di header sehingga klik biasa gagal dengan `ElementClickIntercepted`. `CommonPageOpenCart.clickSearchButton()` kini memakai klik JavaScript. | `mvn -o test -Dtest=SearchTest#TC_SF_004_searchAfterLogin` → pass. |
| Keyboard tidak memindahkan fokus dengan `Actions.sendKeys` | `WebUI.sendKeys(Keys.TAB)` (Actions tanpa target) tidak memindahkan fokus di Chrome 157. Helper `SearchPage.focusElementWithKeyboard(...)` mengirim TAB ke field 'Search Criteria' (`WebUI.sendKeys(criteriaInput, Keys.TAB)`), dan checkbox dicentang dengan `WebUI.sendKeys(descriptionCheckbox, Keys.SPACE)`. | `mvn -o test -Dtest=SearchTest#TC_SF_019_searchWithKeyboardKeys` → pass. |
| Keyword baru `WebUI.waitForUrlContains` | Drop down 'Sort By' dan 'Show' me-reload halaman dengan JavaScript, dibutuhkan penantian URL (`sort=`, `limit=`) supaya tidak membaca elemen halaman lama. Keyword `WebUI.waitForUrlContains(String text, int timeoutSeconds)` ditambahkan. | `mvn -o test -Dtest=SearchTest` → 20 test, 0 failure. |
| Deviasi TS_005 | (1) `TC_SF_011`/`TC_SF_012` — opsi 'List'/'Grid' pada build ini bukan link melainkan toggle JavaScript (kelas `product-list` / `row-cols-lg-3` dan kelas `active` pada opsi aktif), validasi memakai kelas tersebut; (2) `TC_SF_015` — store hanya memiliki 4 produk untuk kriteria 'Mac', semua produk ditampilkan untuk jumlah yang dipilih (25); (3) `TC_SF_016` — skenario memakai daftar halaman representatif, bukan seluruh halaman aplikasi. Semua deviasi tercatat di kolom `Comments` sheet `Search`. | `python tools/update_search_comments.py` → 22 baris ter-update; `mvn -o test -Dtest=SearchTest` → 20 test, 0 failure. |
| Skenario TS_013 - My Account diimplementasikan | `MyAccountTest` (TC_MA_001 … TC_MA_009) memakai Page Object yang sudah ada (`AccountPage`, `OrderSuccessPage`, `CheckoutPage`, `CartPage`, `ProductPage`, `LoginPage`) plus `CommonPageOpenCart`. Locator baru di `opencart_locators.properties`: `account.breadcrumb`, `account.breadcrumbItem`, `account.dashboardLink`, `account.sectionHeading`, `common.rightColumnMyAccountLink`, `common.siteMapMyAccountLink`, `orderSuccess.myAccountLink`, `checkout.shippingFirstName`, `checkout.shippingLastName`, `checkout.shippingAddressContinueButton`. Method baru: `AccountPage.getBreadcrumbItems()/getDashboardLinkTexts()/isDashboardLinkPresent()/getRightColumnLinkTexts()/isRightColumnLinkPresent()`, `OrderSuccessPage.isMyAccountLinkDisplayed()/clickMyAccountLink()`, `CheckoutPage.isShippingAddressDisplayed()/setShippingFirstName()/setShippingLastName()/continueShippingAddress()`, `CommonPageOpenCart.isRightColumnMyAccountLinkPresent()/clickRightColumnMyAccountLink()/clickSiteMapMyAccountLink()`. | `mvn -o test -Dtest=MyAccountTest` → 9 test, 0 skipped, 0 failure. |
| Halaman customer butuh token pada URL | Route customer (`account/...`) tanpa `customer_token` pada URL dialihkan ke Login page, juga untuk customer yang sudah login. Test membuka halaman customer lewat drop menu / link aplikasi (link memuat token), bukan lewat URL tanpa token. Setelah login, test menunggu halaman My Account tampil sebelum melanjutkan. | `mvn -o test -Dtest=MyAccountTest` → 9 test, 0 failure. |
| Checkout customer yang belum punya alamat | Checkout customer yang login memakai form alamat pengiriman baru (`#input-shipping-firstname`), bukan option 'Guest Checkout'. Alamat yang dibuat skenario dihapus dari address book (`oc_address`) setelah skenario. | `mvn -o test -Dtest=MyAccountTest#TC_MA_001_myAccountPageFromTheOrderSuccessPage` → pass; `select * from oc_address` → kosong. |
| Deviasi TS_013 | (1) `TC_MA_001` — order dibuat dengan akun uji yang login (link 'my account' di Order Success page hanya muncul untuk customer yang login), akun uji tidak punya address di address book sehingga checkout memakai form alamat baru dan alamat itu dihapus setelah skenario; (2) `TC_MA_004` — halaman Order History dibuka lewat drop menu header (URL customer tanpa token dialihkan ke Login page); (3) `TC_MA_008` — UI checklist reference document tidak tersedia, validasi ke elemen struktural; (4) `TC_MA_009` — multi environment tidak dapat dijalankan dalam satu test run. Semua deviasi tercatat di kolom `Comments` sheet `My Account`. | `python tools/update_myaccount_comments.py` → 9 baris ter-update; `mvn -o test -Dtest=MyAccountTest` → 9 test, 0 failure. |
| Skenario TS_009 - Wish List diimplementasikan | `WishListTest` (TC_WL_002 … TC_WL_018) memakai Page Object baru `WishListPage` (route=account/wishlist: tabel wish list, pesan wish list kosong, tombol 'Continue', breadcrumb) plus `CommonPageOpenCart`, `ProductPage`, `SearchResultPage`, `HomePage`, `CategoryPage`, `AccountPage`. Locator baru di `opencart_locators.properties`: `wishlist.*` (container `account-wishlist`, heading, tabel, header kolom, baris produk, link image/nama, model, stock, harga, tombol 'Add to Cart', link 'Remove', pesan kosong, tombol 'Continue', breadcrumb), `common.rightColumnWishListLink`, `common.footerWishListLink`, `common.successAlertWishListLink`, `product.wishListButton`, `product.relatedProductsHeading`, `product.relatedProductName`, `product.relatedWishListButton`, `home.featuredWishListButton`, `category.wishListButton`, `category.leftColumnLink`, `nav.showAllDesktopsLink`. Method baru: `WishListPage.*`, `ProductPage.isWishListButtonDisplayed()/clickWishListButton()/isRelatedProductsDisplayed()/getRelatedProductNames()/getRelatedProductName()/clickRelatedWishListButton()`, `SearchResultPage.clickWishListButton()`, `HomePage.isFeaturedWishListButtonDisplayed()/getFeaturedProductName()/clickFeaturedWishListButton()`, `CategoryPage.clickShowAllDesktops()/clickLeftColumnCategory()/isWishListButtonDisplayed()/clickWishListButton()/getProductName()`, `CommonPageOpenCart.getSuccessAlertText()/isSuccessAlertDisplayed()/isSuccessAlertWishListLinkPresent()/clickSuccessAlertWishListLink()/isRightColumnWishListLinkPresent()/clickRightColumnWishListLink()/clickFooterWishListLink()/isFooterWishListLinkPresent()`. | `mvn -o test -Dtest=WishListTest` → 17 test, 0 skipped, 0 failure. |
| Tombol 'Add to Wish List' kehilangan atribut `title` setelah hover | Tooltip Bootstrap memindahkan `title` ke `aria-label` + `data-bs-original-title` saat tooltip di-show (hover pertama). Locator berbasis `title` therefore hanya cocok sekali. Semua locator wish list memakai atribut `formaction` (`button[formaction*='account/wishlist.add']`) yang tidak berubah. | `mvn -o test -Dtest=WishListTest#TC_WL_018_addDuplicateProductsToWishList` → pass (tombol diklik tiga kali). |
| Login asynchronous belum ditunggu | Login page memakai Ajax, `CommonPageOpenCart.login()` hanya menunggu klik tombol sehingga test bisa mengklik link header/footer/Kolom Kanan pada halaman Login (link itu tanpa `customer_token`) dan berakhir di Login page. `login()` kini menunggu URL memuat `customer_token=` (redirect selesai) dan test menunggu halaman 'My Account' tampil. | `mvn -o test` → 114 test, 0 failure. |
| Deviasi TS_009 | (1) Halaman build ini bernama 'My Wishlist' (page title dan heading), skenario memakai 'My Wish List' (TC_WL_006 … TC_WL_012); (2) `TC_WL_015` — pesan setelah 'Remove' adalah 'Success: You have removed an item from your wishlist', bukan 'Success: You have modified your wish list!'; (3) `TC_WL_019` — UI checklist reference document tidak tersedia, validasi ke elemen struktural; (4) `TC_WL_020` — multi environment tidak dapat dijalankan dalam satu test run. Skenario `TC_WL_019` dan `TC_WL_020` ditandai 'Manual' pada kolom `Test Type`, dua skenario lain diimplementasikan sebagai test. | `python tools/update_wishlist_comments.py` → 19 baris ter-update; `mvn -o test -Dtest=WishListTest` → 17 test, 0 failure. |
| Skenario TS_008 - Add to Cart diimplementasikan | `AddToCartTest` (TC_ATC_001 … TC_ATC_008) memakai Page Object `ProductPage`, `SearchResultPage`, `CategoryPage`, `HomePage`, `WishListPage`, `ComparePage` (baru) dan `CartPage` (diperluas) plus `CommonPageOpenCart` (drop down 'Cart' header). Locator baru di `opencart_locators.properties`: `listing.addToCartButton`, `listing.compareButton`, `listing.wishListButton` (opsi product thumb, dilokalkan lewat `formaction`), `common.cartDropdown`, `common.cartViewCartLink`, `common.cartDropdownProductRow`, `common.cartDropdownProductName`, `cart.productNameLink`, `cart.productImageLink`, `cart.quantityInput`, `product.compareButton`, `product.relatedAddToCartButton`, `product.quantityInput`, `product.addToCartForm`, `compare.*`. Method baru: `CartPage.getProductNames()/getQuantity()`, `ComparePage.*`, `ProductPage.getAddToCartButtonText()/isAddToCartButtonEnabled()/isQuantityInputDisplayed()/getQuantity()/isAddToCartFormDisplayed()/clickRelatedAddToCartButton()/clickCompareButton()`, `SearchResultPage.clickAddToCartButton(int)/clickCompareButton(int)`, `CategoryPage.clickAddToCartButton(int)`, `HomePage.clickFeaturedAddToCartButton(int)`, `CommonPageOpenCart.isCartDropdownDisplayed()/isViewCartLinkDisplayed()/clickViewCartLink()/getCartDropdownProductNames()/getSuccessAlertTextWhenStable(int)`. | `mvn -o test -Dtest=AddToCartTest` → 8 test, 0 skipped, 0 failure. |
| Deviasi TS_008 | (1) Opsi 'Add to Cart' / 'Compare this Product' di listing (search results, halaman kategori, section 'Featured', section 'Related Products') dilokalkan lewat atribut `formaction` (`checkout/cart.add`, `product/compare.add`) karena atribut `title`-nya dipindah ke `aria-label` oleh tooltip Bootstrap saat option di-hover; (2) `TC_ATC_003` — opsi 'View Cart' pada drop down tombol hitam 'Cart' adalah link ke halaman 'Shopping Cart' (drop down diisi lewat Ajax `common/cart.info` setelah setiap perubahan cart); (3) `TC_ATC_004` — produk yang dicari adalah 'Apple Cinema 30' (tanpa tanda kutip ganda di akhir nama), produk 'iMac' adalah produk terkait yang ditambahkan ke cart; (4) `TC_ATC_007` — comparison list diisi lewat Ajax, success message menunggu Ajax call selesai sebelum link 'Product Compare' diklik, dan setiap produk pada comparison page memakai id yang sama untuk opsi 'Add to Cart'-nya (`button-confirm`) sehingga opsi produk pertama yang dipakai; (5) `TC_ATC_008` — UI checklist reference document tidak tersedia, validasi ke elemen struktural (form produk, opsi 'Add to Cart' beserta teks dan state-nya, field quantity beserta default value); (6) `TC_ATC_009` — multi environment tidak dapat dijalankan dalam satu test run, ditandai 'Manual' pada kolom `Test Type`. | `python tools/update_addtocart_comments.py` → 9 baris ter-update; `mvn -o test -Dtest=AddToCartTest` → 8 test, 0 skipped, 0 failure. |
| Pesan sukses hilang saat Ajax call berikutnya tiba (race condition) | Aplikasi menghapus pesan sukses (`#alert .alert-success`) di awal setiap response Ajax (`$('.alert-dismissible').remove()` di `common.js`). Pada skenario dengan beberapa klik cepat (mis. `TC_WL_018` yang klik thrice 'Add to Wish List'), pesan bisa hilang di antara pengecekan "alert terlihat" dan pembacaan teksnya → `Timeout waiting for the element Visible: #alert .alert-success`. Metode baru `CommonPageOpenCart.getSuccessAlertTextWhenStable(int)` membaca ulang pesan sampai teksnya terbaca (maks 15 detik) dan dipakai di `WishListTest.getSuccessMessage()` dan `AddToCartTest.verifyAddToCartSuccessMessage()`. | `mvn -o test -Dtest=WishListTest` → 17 test, 0 failure (sebelumnya `TC_WL_018` gagal flaky). |
| Skenario TS_010 - Shopping Cart diimplementasikan | `ShoppingCartTest` (TC_SC_001 … TC_SC_026) memakai `CartPage` (diperluas: detail produk, update/remove, section coupon, form estimasi shipping, modal metode shipping), `ProductPage` (diperluas: `getProductCode()`, `getMainImageSource()`), `SearchResultPage`, `HomePage` dan `CommonPageOpenCart` (diperluas: pesan cart kosong di drop down header, pesan alert, tombol tutup alert, link 'Shopping Cart' di Site Map). Locator baru di `opencart_locators.properties`: `cart.*` (image/model/unit price/total produk, tombol update & remove, pesan cart kosong, tombol continue cart kosong, baris total, tombol checkout, section coupon, section estimasi shipping, select country/zone, input post code, error field, modal shipping) dan `common.*` (pesan cart kosong di drop down, tombol tutup alert, link cart di Site Map). Keyword baru `WebUI.isElementSelected(By, int)` untuk state radio button di modal shipping. | `mvn -o test -Dtest=ShoppingCartTest` → 28 test (26 skenario, `TC_SC_009` data-driven 3 nilai), 0 skipped, 0 failure. |
| Klasifikasi otomatisasi TS_010 | Kolom `Test Type` pada sheet `Shopping Cart` diisi untuk seluruh skenario: 26 skenario `Automation` dan 2 skenario `Manual` (`TC_SC_027` — UI checklist reference document tidak tersedia; `TC_SC_028` — multi environment tidak dapat dijalankan dalam satu test run). Dua skenario `Manual` tidak diimplementasikan sebagai test. | `python tools/update_shoppingcart_comments.py` → 28 baris ter-update (kolom `Test Type` dan `Comments`). |
| Skenario gift certificate dihapus dari sheet `Shopping Cart` | Build OpenCart yang terpasang tidak punya fitur gift certificate sama sekali (tidak ada tabel `oc_voucher`, tidak ada setting `total_voucher_status`, tidak ada section 'Use Gift Certificate' di halaman cart). Lima skenario gift certificate (`TC_SC_025` … `TC_SC_029` versi lama) dihapus dari sheet `Shopping Cart` dan ID sisanya diurutkan ulang menjadi `TC_SC_001` … `TC_SC_028`; jumlah test case TS_010 pada sheet `Test Scenarios` → 28. | `python tools/update_shoppingcart_comments.py` → 28 baris; `mvn -o test -Dtest=ShoppingCartTest` → 28 test, 0 failure. |
| Deviasi TS_010 | (1) `TC_SC_006` — berat cart tampil di heading halaman ('Shopping Cart (5.00kg)'), berat produk dibaca dari database (`oc_product.weight`) dan dibandingkan; (2) `TC_SC_007` — cart memakai thumbnail cache (47x47) dan model tampil sebagai 'Model: Product 14' (product code di halaman produk), yang dibandingkan per nama file gambar dan per kode; (3) `TC_SC_009` — aplikasi tidak memvalidasi quantity (tanpa warning, produk hilang dari cart), validasi dipersempit ke 'nilai invalid tidak diterapkan'; (4) `TC_SC_012` — halaman cart tidak punya breadcrumb, jalur kembali ke Home divalidasi lewat 'Continue Shopping'; (5) `TC_SC_013`/`TC_SC_015`/`TC_SC_016` — build tidak punya coupon code valid/expired/usage limit, coupon code dibuat di database sebelum skenario dan dihapus setelahnya; (6) `TC_SC_017` — aplikasi menampilkan warning 'Coupon is either invalid, expired or reached its usage limit!' untuk coupon code kosong, tidak ada message 'Please enter a coupon code!'; (7) `TC_SC_020`/`TC_SC_021` — teks metode shipping memuat harga dengan tax class flat rate ('Flat Shipping Rate - $8.00'), yang divalidasi adalah nama metodenya; (8) `TC_SC_022` — country default sesi selalu terpilih, opsi kosong dipilih untuk memicu message field; message region ditulis ke field 'address-zone' yang tidak ada di halaman; (9) `TC_SC_023` — modal shipping tidak punya tombol 'Cancel', modal ditutup lewat tombol close dan shipping tidak ter-applied. Semua deviasi tercatat di kolom `Comments` sheet `Shopping Cart`. | `python tools/update_shoppingcart_comments.py` → 28 baris ter-update; `mvn -o test -Dtest=ShoppingCartTest` → 28 test, 0 failure. |
| Skenario TS_017 - Order History diimplementasikan | `OrderHistoryTest` (TC_OH_001 … TC_OH_010) memakai Page Object baru `OrderHistoryPage` (route=account/order: tabel order, judul kolom, kolom order id/jumlah produk/status/total/tanggal, tombol 'View', tombol 'Continue', pagination, breadcrumb) plus `CommonPageOpenCart`, `AccountPage`, `RegisterPage` dan `LoginPage`. Locator baru di `opencart_order_locators.properties`: `orderHistory.*`; di `opencart_locators.properties`: `common.rightColumnOrderHistoryLink`, `common.siteMapOrderHistoryLink`. Method baru di `CommonPageOpenCart`: `isRightColumnOrderHistoryLinkPresent()`, `clickRightColumnOrderHistoryLink()`, `isSiteMapOrderHistoryLinkPresent()`, `clickSiteMapOrderHistoryLink()`. Helper baru `DatabaseHelpers.getRows(query, params)` untuk membaca banyak baris (dipakai `TC_OH_006` untuk membandingkan isi tabel dengan database). | `mvn -o test -Dtest=OrderHistoryTest` → 10 test, 0 skipped, 0 failure. |
| Klasifikasi otomatisasi TS_017 | Kolom `Test Type` pada sheet `Order History` diisi untuk seluruh skenario: 10 skenario `Automation` dan 2 skenario `Manual` (`TC_OH_011` — UI checklist reference document tidak tersedia; `TC_OH_012` — multi environment tidak dapat dijalankan dalam satu test run). Dua skenario `Manual` tidak diimplementasikan sebagai test. | `python tools/update_orderhistory_comments.py` → 12 baris ter-update (kolom `Test Type` dan `Comments`). |
| Deviasi TS_017 | (1) `TC_OH_006` — tabel order pada build ini tidak punya kolom 'Customer' (kolomnya 'Order ID', 'No. of Products', 'Status', 'Total', 'Date Added') dan tabelnya dipaginasi (10 order per halaman), jumlah order dan detail tiap order yang ditampilkan divalidasi terhadap `oc_order`, `oc_order_product` dan `oc_order_status`; (2) `TC_OH_008` — halaman Order Information build ini punya title 'Order #<id>' dan heading 'Order History'; (3) `TC_OH_009` — entri breadcrumb build ini adalah home icon, 'Account' dan 'Orders' (bukan 'Order History'), yang diuji lewat entri 'Account'; (4) `TC_OH_010` — halaman build ini bernama 'Orders' (title dan heading), bukan 'Order History'. Semua deviasi tercatat di kolom `Comments` sheet `Order History`. | `python tools/update_orderhistory_comments.py` → 12 baris ter-update; `mvn -o test -Dtest=OrderHistoryTest` → 10 test, 0 failure. |
| Skenario TS_031 - Currencies diimplementasikan | `CurrenciesTest` (TC_CR_001 … TC_CR_003) memakai `CommonPageOpenCart` (drop down currency switcher: `openCurrencyDropdown()`, `getCurrencyOptions()`, `isCurrencyOptionPresent()`, `selectCurrencyByName()`, `waitForCurrencySymbol()`), `HomePage`, `ProductPage` dan `CartPage`. Locator baru di `opencart_locators.properties`: `common.currencyOption`. Harga produk compared dengan rate mata uang dari tabel `oc_currency` (`symbol_left`, `symbol_right`, `value`, `decimal_place`). | `mvn -o test -Dtest=CurrenciesTest` → 3 test, 0 skipped, 0 failure. |
| `ends-with()` tidak didukung XPath Chrome | Fungsi XPath `ends-with()` tidak bisa dipakai di browser Chrome (evaluator XPath-nya menolak ekspresi itu: `InvalidSelectorException`), sehingga option currency switcher dilokalkan dengan `contains(normalize-space(text()),'<nama>')`. | `mvn -o test -Dtest=CurrenciesTest` → 3 test, 0 failure. |
| Deviasi TS_031 | (1) Expected result 'complete functionality of the application works with the selected currency' divalidasi pada bagian storefront yang menampilkan harga (section 'Featured' Home page, halaman produk, dan Shopping Cart: unit price & total), bukan seluruh aplikasi pada tiap skenario; (2) harga dalam mata uang terpilih dibandingkan dengan harga store pada mata uang default-nya (US Dollar) dan dengan rate mata uang dari tabel `oc_currency` (symbol, rate, dan jumlah decimal place dibaca dari tabel tersebut); (3) `TC_CR_003` — US Dollar adalah mata uang default store, skenario memilih Euro dulu lalu US Dollar berikutnya supaya perubahan mata uang terlihat pada header dan pada harga-harga aplikasi. Semua deviasi tercatat di kolom `Comments` sheet `Currencies`. | `python tools/update_currencies_comments.py` → 3 baris ter-update; `mvn -o test -Dtest=CurrenciesTest` → 3 test, 0 failure. |

---

## 19. Referensi Cepat

| Kebutuhan | Lihat |
|---|---|
| Pipeline pembuatan test (Web/DB) | §15.0 |
| Menambah locator | §5 |
| Menulis Page Object | §8 |
| Menulis Test | §9 |
| Menulis test API | §9.7 |
| Assertion | §6.2 |
| Wait | §6.3 |
| Data uji | §10 |
| Database | §11 |
| Report / screenshot | §12 |
| Skip & deviasi | §13 |
| Menjalankan test | §14 |
| Larangan | §16 |
| Checklist selesai | §17 |
| Deviasi & kekurangan | §18 |

---

**Dokumen ini adalah manual praktis untuk AI coding agent dan developer alike.** Perubahan pada framework harus disertai perubahan pada dokumen ini di commit yang sama.
