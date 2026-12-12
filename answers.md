1. `Seat` och `SeatRepository`
a) Förklara rollen av `Seat`-entiteten och `SeatRepository` i applikationen. Hur interagerar de med Hibernate?
b) Beskriv hur de samverkar med Hibernate och databasen.

`Seat` är annoterat med `@Entity` vilket gör att Hibernate ser den som en entitet, därmed skapas en tabell för den och med:
```kotlin
@Table(name = "seats")
```
ändrar vi så att namnet blir "seats" istället för "seat" på tabellen.
För att den ska få ett id i databasen så behöver man lägga till:
```kotlin
@field:Id
@field:GeneratedValue(strategy = GenerationType.IDENTITY)
val id: Long? = null
```
`@field:` behövs för att annotationen ska sättas på fältet, där Hibernate läser den, och inte på konstruktorparametern.
`@field:Id` säger till Hibernate att behandla variabeln som en primärnyckel inuti databasen.
`@field:GeneratedValue(strategy = GenerationType.IDENTITY)` säger till Hibernate att använda IDENTITY som strategi för att generera id:t, vilket betyder att databasen skapar id:t själv istället för Hibernate.
Anledningen till varför man har `val id: Long? = null` är för att id:t inte finns förrän databasen har skapat det. `Long?` används för att det nya objektet inte har ett id än och då sätts det till `null` före `SeatRepository` sparar det med `save()`. `= null` används som ett standardvärde så att man inte själv behöver sätta Id när man skapar objektet. Eftersom databasen skapar id:t är det alltid `null` på ett nytt `Seat`, så `save()` gör en INSERT. Om man hämtar ett befintligt `Seat` från databasen har det redan ett id, och då blir `save()` en UPDATE.

`SeatRepository` är ett interface som ärver `JpaRepository<Seat, Long>` vilket gör den till ett repository. Spring skapar automatiskt en implementation av interfacet när appen startar. Repositoryt pratar med databasen via Hibernate. Repositoryt får flera olika standardmetoder som till exempel, `save()` och `findById()`. Sedan kan man också skapa egna metoder som också kan göra saker i databasen. I det här fallet så finns metoden:
```kotlin
fun findBySeatRowAndSeatNum(seatRow: Char, seatNum: Int): Seat
```
som används för att hitta ett `Seat` via rad och platsnummer. Anledningen till varför den är skriven som den är skriven är för att Spring Data har standardsyntax för hur man kan skriva queries i metodnamnet. I det här fallet blir JPQL-frågan:
```jpql
SELECT s FROM Seat s WHERE s.seatRow = ?1 AND s.seatNum = ?2
```
där `?1` och `?2` är metodens första och andra parameter i metoden.
Sedan gör Hibernate om JPQL-frågan till riktig SQL som sedan ställs mot databasen.
```sql
SELECT id, seat_row, seat_num, price, description
FROM seats
WHERE seat_row = ? AND seat_num = ?
```

Att det står `: Seat` på slutet innebär att metoden returnerar ett `Seat` objekt, och om frågan inte hittar ett seat med rätt seatRow och seatNum så kommer den att kasta ett `EmptyResultDataAccessException`.

Flödet blir: `SeatRepository` → Spring Data (bygger JPQL) → Hibernate (gör om till SQL, kör via JDBC) → databasen. Svaret går tillbaka samma väg, och Hibernate gör om raderna till `Seat`-objekt.