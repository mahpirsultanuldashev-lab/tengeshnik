# Tenge • Зертханалық жұмыс №8

Android / Java. Введите сумму в тенге, выберите USD, EUR или RUB. Стрелки меняют направление, число остаётся тем же. Быстрые суммы заполняют поле. Кнопка «Обновить курсы» загружает три курса по HTTPS. До первого обновления видна надпись «Учебный курс». Приложение не переводит деньги.

![Tenge](store/feature.png)

## Как запустить

Откройте корень проекта в Android Studio, дождитесь Gradle Sync, выберите **app**, устройство с Android API 32 или выше и нажмите ▶. Вариант debug работает без ключей. Для запуска готовой версии скачайте APK из раздела Releases, если релиз опубликован. Проверяйте SHA-256 по файлу SHA256SUMS.txt.

## Как объяснить на защите

1. Разметка в `app/src/main/res/layout/activity_main.xml` задаёт поле и кнопки.
2. В `app/src/main/java/com/example/projjx/MainActivity.java` метод calculate() реагирует на ввод. Переменная selected хранит номер валюты от 0 до 2.
3. В `Converter.java` есть две формулы. Если доллар стоит 500 ₸, то 10 000 / 500 = 20 USD. В обратную сторону 20 × 500 = 10 000 ₸. BigDecimal округляет итог до сотых.
4. В `Rates.java` HTTP-запрос идёт в отдельном потоке. Запрашивается один и тот же общедоступный файл [Currency API](https://github.com/fawazahmed0/exchange-api). Сумма в запрос не попадает. SharedPreferences сохраняет только три курса и дату. Таблицы SQL не требуются.
5. В `app/build.gradle.kts` описаны версия, адреса, подпись, R8. Смотрите [историю изменений](CHANGELOG.md), [выпуск](docs/RELEASE.md), [поддержку](docs/SUPPORT.md) и [политику](PRIVACY.md).

## Проверка в Windows

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleStaging
.\gradlew.bat connectedDebugAndroidTest
.\gradlew.bat assembleRelease bundleRelease
```

Для теста интерфейса нужен чистый debug-профиль с учебными курсами. Подготовка окружения и подписи описана в docs/RELEASE.md. Выпуск 1.2.1 собран без Firebase. Данные ориентировочные, отображаемый курс округлён до сотых, расчёт использует до шести знаков.
