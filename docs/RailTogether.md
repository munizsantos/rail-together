# RailTogether
Die App sucht nach passenden Zugverbindungen für Personen, die von getrennten Standorten aus gemeinsam ankommen möchten.

## Ziel und Umfang
**Ziel**
>Ich suche Zugverbindungen von zwei Startorten (A und B) zu einem gemeinsamen Treffpunkt D und erhalte passende Verbindungen, deren Ankunftszeiten möglichst nah beieinanderliegen und die Wartezeit begrenzt ist.

**Must-have**
* **Eingabe:** Start A, Start B, Treffpunkt D, dazu Datum und späteste Ankunft sowie die maximale Wartezeit.
* **Ergebnis:** eine Liste von bis zu 10 Paaren, jedes Paar besteht aus zwei Verbindungen. Pro Person Abfahrt, Ankunft, Fahrtdauer und Zugnummer und zusätzlich die Wartezeit (Abstand der Ankünfte)
* **Reisedetails:** Zwei Verbindungen mit Umstiegen.
* **Matching:** Aus den Ergebnislisten von A und B werden Paare gebildet, die innerhalb der maximalen Wartezeit liegen. Gibt es kein Paar in der Wartezeit, dann die nächstbesten Paare mit ihrer tatsächlichen Wartezeit. Sortierung nach kleinster Wartezeit und dann kleinste Summe der Fahrtdauern. Reine Funktion mit Tests.
* **Umweg-filter:** Verbindungen, die für eine Person deutlich länger dauern als ihre schnellste gefundene Verbindung, werden vor dem Matching aussortiert (Faktor einstellbar, Standard 1,3)

**Nice-to-have**
* Zugverbindungen speichern
* Reiseliste anzeigen
* Suchergebnis filtern
* Zugpreis anzeigen
* Buchungslink: Zwei Links, einer pro Person. EVA-Nummer wird gebraucht. Das gilt zunächst nur für Deutschland.

**Später**
* Gemeinsame Weiterfahrt ab dem Treffpunkt (z.B. Köln → Remagen mit der RB): zweite Suche ab der späteren Ankunft plus Umstiegszeit. Braucht eine Provider-Suche mit Abfahrtszeit.
* Eine Regel für Live-Daten (realTime) kommt später, wenn echte Antworten zeigen, ob sie nötig ist.

## Use Cases
* UC1: Nutzer gibt Start A, Start B und Treffpunkt D ein → bekommt Ergebnisliste.
* UC2: Nutzer klickt auf ein Verbindungspaar → sieht Reisedetails
* UC3: Nutzer klickt auf den Link (ein Link pro Person) → Seite des Zuganbieters öffnet sich
* UC4: Nutzer speichert ein Verbindungspaar → ein Verbindungspaar landet auf der Reiseliste
* UC5: Nutzer ruft die Liste ab → bekommt die Reiseliste
* UC6: Nutzer wählt Filterparameter → Ergebnisliste aktualisiert sich

## Datenquelle
### Externe API

**Station-ID erhalten** <br>
GET `api.transitous.org/api/v1/geocode`
* text=[location-name]
* type=STOP
* mode=RAIL

**Verbindungen mit Ankunftszeit** <br>
GET `api.transitous.org/api/v6/plan`
* fromPlace=[Id]
* toPlace=[Id]
* transitModes=RAIL
* detailedLegs=false
* time=[date-time in UTC]
* arriveBy=true
* maxTransfers=[number]
* pageCursor
* searchWindow=[number] (Sekunden)

Für nur Direktverbindungen `maxTransfers=0` setzen

### Relevante Felder
* **Geocode**
  * id
  * name
  * lat
  * lon
* **plan**
  * previousPageCursor
  * nextPageCursor
* **itineraries (Verbindungen)**
  * duration
  * startTime
  * endTime
  * transfers
  * legs
* **legs (Teilstrecke)**
  * mode
  * tripShortName
  * cancelled
  * scheduledStartTime
  * scheduledEndTime
  * realTime
  * from (stopId, name, lat, lon)
  * to (stopId, name, lat, lon)
  * startTime
  * endTime

## Interne API
> GET /api/stations
### Request
#### Query
**text** `string` required
### Response
**200**
```
[
    {
    "id": string,
    "name": string,
    "lat": double,
    "lon": double
    },
    ...,
]
```
**400** Bad Request
```
{
  "error": "string"
}
```

**500** Internal Server Error
```
{
  "error": "string"
}
```
___
> GET /api/search
### Request
#### Query
**fromA** `string, (id)` required

**fromB** `string, (id)` required

**to** `string, (id)` required

**latestArrival** `string, (date-time)` required

**maxWaitingMinutes** `integer, (minutes)`

**maxTransfers** `integer`
### Response
**200**
```
{
  "pairs": [
    {
      "connectionA": {
        "startTime": "2026-12-08T13:20:00Z",
        "endTime": "2026-12-08T17:43:00Z",
        "durationMinutes": 263,
        "transfers": 1,
        "bookingLink": null,
        "legs": [ { "mode": "...", "tripShortName": "...", "from": {...}, "to": {...},
                    "startTime": "...", "endTime": "...", "scheduledStartTime": "...",
                    "scheduledEndTime": "...", "cancelled": false, "realTime": true } ]
      },
      "connectionB": { ... },
      "waitingMinutes": 30,
      "totalDurationMinutes": 526
    }
  ]
}
```
**400** Bad Request
```
{
  "error": "string"
}
```

**500** Internal Server Error
```
{
  "error": "string"
}
```

## Datenmodell
### Transitous DTOs
**GeocodeDto** (String id, String name, double lat, double lon)

**PlaceDto** (String stopId, String name, double lat, double lon) <br>
**LegDto** (String mode, PlaceDto from, PlaceDto to, Instant startTime, Instant endTime, Instant scheduledStartTime, Instant scheduledEndTime, String tripShortName, boolean cancelled, boolean realTime) <br>
**ItineraryDto** (int duration, Instant startTime, Instant endTime, int transfers, List<LegDto> legs) <br> 
**PlanResponseDto** (List<ItineraryDto> itineraries, String previousPageCursor, String nextPageCursor)

### Domain Models
**Station** (String id, String name, double lat, double lon, Integer eva) <br>
**Leg** (String mode, Station from, Station to, Instant startTime, Instant endTime, Instant scheduledStartTime, Instant scheduledEndTime, String tripShortName, boolean cancelled, boolean realTime) <br>
**Connection** (Instant startTime, Instant endTime, int transfers, List<Leg> legs) Duration duration() <br>
**ConnectionPair** (Connection connectionA, Connection connectionB) Duration waitingTime() Duration totalDuration() <br>
**SearchRequest** (String fromIdA, String fromIdB, String toId, Instant latestArrival, Duration maxWaitingTime, int maxTransfers, Duration searchWindow) <br>

`totalDuration()` ist die Summe beider Fahrtdauern.

### Domain Matching
**PairMatcher** () List<ConnectionPair> match(List<Connection> connectionsA, List<Connection> connectionsB, Duration maxWaitingTime) <br>
**ConnectionFilter** () List<Connection> filter(List<Connection> connections, double maxDetourFactor) <br>

`PairMatcher` liefert höchstens MAX_PAIR_RESULT Paare (10). Liegen Paare innerhalb der maximalen Wartezeit, kommen nur diese (höchstens 10). Liegt keins innerhalb, kommen die 10 mit der kleinsten Wartezeit, jeweils mit ihrer tatsächlichen Wartezeit.

`ConnectionFilter` in dieser Reihenfolge: Stornierte entfernen, Duplikate entfernen, Umwege entfernen. Duplikate: von mehreren Duplikaten bleibt die Erste. Zwei Verbindungen sind Duplikate, wenn sie in allen Teilstrecken (in gleicher Reihenfolge) derselbe tripShortName und dieselbe geplante Abfahrt (scheduledStartTime) haben. Storniert: mindestens eine Teilstrecke hat cancelled = true.
Umweg: Dauer größer als die der schnellsten verbleibenden Verbindung × Faktor<br>

### Domain Ports (Interface)
**ConnectionProvider** () List<Connection> findConnections(String fromId, String toId, Duration searchWindow, Instant latestArrival, int maxTransfers) <br>

`ConnectionProvider` liefert nur Verbindungen mit endTime ≤ latestArrival und frühestens latestArrival − searchWindow.

**StationProvider** () List<Station> searchStations(String query)

## Schichten
### api
```
controller/     SearchController, StationController
dto/            SearchResponse, StationResponse
SearchResultMapper
BookingLinkBuilder
ApiExceptionHandler
```

### service
```
SearchService
SearchService.search(SearchRequest) liefert List<ConnectionPair>

Ablauf:
1. ConnectionProvider.findConnections für A -> Treffpunkt
2. ConnectionProvider.findConnections für B -> Treffpunkt
3. ConnectionFilter.filter für Liste A und für Liste B (mit maxDetourFactor aus der Konfiguration) aufrufen
4. PairMatcher.match(listeA, listeB, maxWaitingTime) aufrufen
5. Paare zurückgeben. Ist eine Liste leer, kommt eine leere Liste zurück.
```

### domain
```
model/      Station, Leg, Connection, ConnectionPair, SearchRequest
matching/   PairMatcher, ConnectionFilter
port/       ConnectionProvider, StationProvider
```

### infrastructure
```
transitous/
TransitousClient                  HTTP-Aufrufe
TransitousConnectionProvider      setzt ConnectionProvider um
TransitousStationProvider         setzt StationProvider um
TransitousMapper                  DTO → Domain
dto/      GeocodeDto, PlaceDto, LegDto, ItineraryDto, PlanResponseDto
stationdata/
EvaLookup                         Koordinaten → EVA-Nummer
persistence/   (später)
SavedTripEntity, SavedTripRepository
```

## Standardwerte
* Standardwert für `searchWindow` sind 3600 Sekunden 
* Standardwert für `maxWaitingTime` sind 30 Minuten 
* Standardwert für `maxTransfers` sind 1 Umstieg
* Standardwert für `maxDetourFactor` ist 1,3. Konfiguration (application.properties)
* maximale Anzahl Paare: 10

## Glossar
Wartezeit = Betrag des Unterschieds der Ankunftszeiten. "Innerhalb der maximalen Wartezeit" heißt: Wartezeit ≤ maximale Wartezeit. Die Grenze gilt für beide Personen.