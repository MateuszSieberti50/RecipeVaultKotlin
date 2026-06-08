# Raport sprawdzenia

Sprawdzone rzeczy w projekcie:

- brak Room, Compose, KAPT i Kotlin, czyli usunięte źródło wcześniejszych błędów,
- prosta konfiguracja Gradle,
- jedna aktywność `MainActivity`,
- zapis danych przez `SharedPreferences` w formacie JSON,
- wybieranie zdjęć przez systemowy picker `ACTION_OPEN_DOCUMENT`,
- obsługa pustych pól formularza,
- obsługa powrotu z formularza i szczegółów do listy,
- brak wymaganych uprawnień do galerii, bo używany jest picker dokumentów.

Nie wykonano realnego testu na emulatorze w tym środowisku, bo tutaj nie ma Android Studio/emulatora. Projekt został przygotowany tak, żeby ominąć wcześniejsze problemy z KAPT/Room/SQLite.
