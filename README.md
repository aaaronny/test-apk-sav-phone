# Vivavoce diagnostica

Prima app di prova per il TIM Box UZW4010TIM.

L'app non risponde automaticamente alle chiamate e non installa servizi persistenti: verifica soltanto Bluetooth, dispositivi associati, presenza del servizio Android per le chiamate e richiesta di apertura dell'audio Bluetooth.

## Build

Aprire la directory in Android Studio oppure eseguire, su una macchina con Android SDK e Gradle:

```sh
./gradlew assembleDebug
```

L'APK risultante sarà in `app/build/outputs/apk/debug/`.

## Test

1. Installare l'APK sul TIM Box.
2. Associare il telefonino dalle impostazioni Bluetooth Android.
3. Aprire l'app e premere `Verifica Bluetooth`.
4. Premere `Prova audio chiamata` durante una chiamata di test.

Il risultato serve a stabilire se il firmware espone davvero il collegamento telefonico e l'audio bidirezionale a un'app non privilegiata.
