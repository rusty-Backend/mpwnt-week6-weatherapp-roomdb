## Viikko 6 - Sääsovellus Room-tietokannalla

Edellisen viikon sääsovelluksen kylkeen leivottu paikallinen Room-tietokanta välimuistina API-kutsuille.

### Ominaisuudet

- **Kaupungin säähaku**: Hae minkä tahansa kaupungin sää WeatherAPI:sta
- **Room-välimuisti**: 30 minuutin automaattinen välimuisti
- **Välimuisti-indikaattori**: Näyttää mistä data tuli (Room /API)
- **Historia-paneeli**: Listaa kaikki tallennetut kaupungit
- **Aikaleima**: Näyttää milloin data tallennettiin ("5 min sitten")
- **Yksittäinen poisto**: Poista kaupunki kerrallaan
- **Tyhjennä kaikki**: Tyhjennä koko välimuisti yhdellä klikkauksella
- **Flow-reaktiivisuus**: UI päivittyy automaattisesti Room-muutosten mukana
- **Error handling**: Näyttää käyttäjäystävälliset virheilmoitukset

---

## Mitä Room tekee (Entity–DAO–Database–Repository–ViewModel–UI)

Room on Android Jetpack -kirjaston tietokantakirjasto, joka tarjoaa abstraktiokerroksen SQLite:n päälle.

### Arkkitehtuuri

1. **Entity** (`WeatherEntity.kt`) - Määrittelee tietokantataulun rakenteen
   - `@Entity` annotaatio merkitsee luokan taulukkona
   - `@PrimaryKey` määrittää pääavaimen (kaupungin nimi)
   - Sisältää säätiedot: lämpötila, kosteus, tuuli, timestamp

2. **DAO** (`WeatherDao.kt`) - Data Access Object, tietokantaoperaatiot
   - `@Insert` - Tallenna/päivitä säätiedot
   - `@Query` - Hae kaupungin sää, listaa kaikki säät
   - `@Delete` - Poista kaupunki
   - Tukee `suspend` funktioita ja `Flow`-tyyppejä

3. **Database** (`AppDatabase.kt`) - Tietokanta-instanssi
   - `@Database` annotaatio määrittelee tietokannan
   - Singleton-pattern (yksi instanssi koko sovellukselle)
   - Tarjoaa DAO-instanssit

4. **Repository** (`WeatherRepository.kt`) - Datalähteen abstraktio
   - Päättää: haetaanko Room:sta vai API:sta
   - Hallinnoi välimuistilogiikkaa (30 min timeout)
   - Yhdistää API:n ja Room:n yhteen rajapintaan

5. **ViewModel** (`WeatherViewModel.kt`) - UI-tilan hallinta
   - Kommunikoi Repositoryn kanssa
   - Tarjoaa `StateFlow`-virtoja UI:lle
   - Säilyttää datan konfiguraatiomuutosten yli

6. **UI** (`WeatherScreen.kt`) - Jetpack Compose käyttöliittymä
   - Kuuntelee ViewModelin `StateFlow`-virtoja
   - Näyttää välimuisti-indikaattorin
   - Tarjoaa CRUD-toiminnot käyttäjälle

---

## Projektin rakenne
```
app/src/main/java/com/example/week6/
├── data/
│   ├── local/                      # Room Database Layer
│   │   ├── WeatherEntity.kt        # Tietokantataulun määritys
│   │   ├── WeatherDao.kt           # Tietokantaoperaatiot
│   │   └── AppDatabase.kt          # Tietokantainstanssi
│   │
│   ├── model/                      # API Data Models
│   │   └── WeatherResponse.kt      # Retrofit/Gson data classes
│   │
│   ├── remote/                     # Network Layer
│   │   ├── WeatherApi.kt           # Retrofit API interface
│   │   └── RetrofitInstance.kt     # Retrofit singleton
│   │
│   └── repository/                 # Data Layer
│       └── WeatherRepository.kt    # Välimuistilogiikka
│
├── viewmodel/                      # Presentation Layer
│   └── WeatherViewModel.kt         # UI state management
│
├── ui/                             # UI Layer
│   └── WeatherScreen.kt            # Compose UI
│
└── MainActivity.kt                 # Entry point
```

---

## (Sää) miten välimuistilogiikka toimii

### 30 minuutin välimuisti

1. **Ensimmäinen haku**: 
   - Käyttäjä hakee "Helsinki"
   - Repository tarkistaa Room:sta → ei löydy
   - Haetaan WeatherAPI:sta
   - Tallennetaan Room:iin timestamp:lla
   - Näytetään UI:ssa "API:sta"

2. **Toinen haku (< 30 min)**:
   - Käyttäjä hakee uudelleen "Helsinki"
   - Repository tarkistaa Room:sta → löytyy!
   - Tarkistetaan: `(nykyaika - timestamp) < 30 min`
   - Palautetaan Room:sta
   - Näytetään UI:ssa "Room-tietokannasta"

3. **Haku (> 30 min)**:
   - Käyttäjä hakee "Helsinki" 31 min jälkeen
   - Repository tarkistaa Room:sta → löytyy, mutta vanhentunut
   - Tarkistetaan: `(nykyaika - timestamp) < 30 min`
   - Haetaan uusi data API:sta
   - Päivitetään Room:iin uudella timestamp:lla
   - Näytetään UI:ssa "API:sta"

## Video

https://youtube.com/shorts/W3J6J5oIJIQ?si=yBS37PX6L__dyhx-
