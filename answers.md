# Inlämning 3 David Lindberg

## Del 1

### 1. MainController och Spring MVC
a. Förklara syftet med MainController i applikationen. Beskriv hur controllern samverkar med: 
- Modellen (Model).
- Vyn (Thymeleaf).
- TheaterService och BookingService.

b. Förklara också vad som händer när användaren skickar formuläret för att kontrollera en plats.

a) `MainController` är annoterad med `@Controller` vilket innebär att den tar emot webbförfrågningar och tolkar returvärden så som `"seatBooking"` som namnet på en vy. Den har i det här fallet `@GetMapping` och `@PostMapping` vilket visar vilken typ av förfrågan metoden hanterar och det går att sätta vilken URL hanteringen händer på. `@GetMapping("/")` som exempel. `MainController` innehåller ingen affärslogik, den tar bara emot en förfrågan, frågar om ett svar från tjänsten och sedan lägger den till data i modellen och väljer vilken vy som ska visas på hemsidan. Den använder sig av constructor injection för att få tillgång till `TheaterService` och `BookingService`. 

#### Modellen

`Model` fungerar typ som en map med data som sedan skickas till vyn. Till exempel i `homePage` så läggs en ny `CheckAvailabilityBackingBean` till under namnet `"bean"`. Den går sedan att använda i vyn med värdena som finns i `CheckAvailabilityBackingBean`.

#### Vyn

Metoden `homePage` returnerar `"seatBooking"` vilket innebär att Thymeleaf kommer att leta upp `seatBooking.html` under mappen `templates/`. Inuti filen så kopplar `th:object="${bean}"` formuläret till bönan. `th:field` kopplar dropdown-listan till ett fält i bönan och `th:each` skapar ett alternativ i dropdown-listan för varje värde i `seatNums` och `seatRows`. `th:action="@{/checkAvailability}"` säger till vart formuläret ska skickas. `th:if` och `th:text` visar `result`.
```html
<form th:action="@{/checkAvailability}"
        th:object="${bean}"
        method="POST">

    <p>
        Check if seat number

        <select th:field="*{selectedSeatNum}">
            <option th:each="n : *{seatNums}"
                    th:value="${n}"
                    th:text="${n}">
            </option>
        </select>

        in row

        <select th:field="*{selectedSeatRow}">
            <option th:each="r : *{seatRows}"
                    th:value="${r}"
                    th:text="${r}">
            </option>
        </select>

        is available

        <input type="submit" value="Check availability"/>
    </p>

</form>

<p th:if="${bean.result}" th:text="${bean.result}"></p>
```

#### `TheaterService` och `BookingService`

`TheaterService` skapar alla platser när programmet startar genom `init`, `find()` letar upp platsen och returnerar `Seat`.
`BookingService` avgör om platsen är ledig med `isSeatFree` vilket alltid returnerar `true` just nu.
Det innebär alltså att all logik händer i tjänsterna istället för i controllern.

b) När användaren skickar formuläret så skickar webbläsaren en `POST /checkAvailability` med formulärdatan. Sedan hittar Spring metoden `checkAvailability` via `@PostMapping("/checkAvailability")`. Spring skapar en `CheckAvailabilityBackingBean` som den fyller med värdena från formuläret, gör automatiskt om värdena till `Int` och `Char` via data binding och skickar den till parametern `bean`. Sedan söker `theaterService.find` efter platsen och sedan sätter metoden värdet till `bean.result` med en `if`-sats. Bönan läggs sedan i modellen och metoden returnerar `"seatBooking"`. Då bygger Thymeleaf om sidan igen och visar svaret i `<p th:if="${bean.result}" th:text="${bean.result}"></p>`. Värdena i dropdown-listorna stannar kvar tack vare `th:field`.

```kotlin
@PostMapping("/checkAvailability")
fun checkAvailability(
    @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
    model: Model
): String {
    val seat = theaterService.find(bean.selectedSeatRow, bean.selectedSeatNum)

    bean.result = 
        if (bookingService.isSeatFree(seat)) "Seat $seat is available"
        else "Seat $seat is booked"

    model.addAttribute("bean", bean)
    return "seatBooking"
}
```

### 2. Kotlin jämfört med Java
a. Vilka fördelar kan Kotlin erbjuda jämfört med Java när man utvecklar en Spring Boot-applikation?  Beskriv minst tre fördelar och ge exempel på hur de kan användas i  projektet.

En fördel jämfört med Java är att Kotlin har nullsäkerhet, vilket innebär att man kan se om någonting kan vara `null` eller inte. Ett exempel skulle kunna vara:
`val cantBeNull: String` och `val canBeNull: String?` om man jämför de två så ser man att `canBeNull`s typ har ett frågetecken efter sig `String?`, vilket innebär att det är tillåtet att den variabeln får vara `null`. Till skillnad från den andra som inte har ett frågetecken efter `String`. Om man försöker använda en `String?` direkt, till exempel `canBeNull.length` så hade man fått ett kompileringsfel. Det man istället måste göra är att kontrollera att det faktiskt inte är `null` innan `SeatRepository` använder variabeln, till exempel `canBeNull?.length`. Det är mycket bra då man får fel redan när koden kompileras istället för när programmet körs. I det här projektet används det i `Seat` där `val id: Long? = null` får vara `null`. Jämfört med Java så kan alla objekt vara `null` och det innebär att man kan råka stöta på `NullPointerException` mycket oftare.

En annan fördel är att Kotlin använder sig av ranges, till exempel i `CheckAvailabilityBackingBean`: `val seatRows = 'A'..'O'`. Det betyder att den variabeln är en `CharRange` med bokstäverna A till och med O. Det gör det mycket smidigt att skapa sådana variabler och det blir också mycket mer lättläst. I Java skulle man istället behöva använda sig av till exempel en for-loop som fyller en lista med de värdena eller liknande.

En annan fördel är att Kotlin har mindre boilerplate än Java när man till exempel skapar `Seat`. I Kotlin så skapas properties direkt i konstruktorn och getters skapas automatiskt vilket är mycket smidigt. Kotlin skapar också både getters och setters för `var` men bara getters för `val` eftersom `val` är immutable. I Java skulle man istället behöva skriva privata instansvariabler, egna konstruktorer, och en getter per variabel. Här är ett kodexempel som jämför båda språken.

Kotlin:
```kotlin
class Seat(val seatNum: Int)
```
Java:
```java
public class Seat {
    private final int seatNum;

    public Seat(int seatNum) {
        this.seatNum = seatNum;
    }

    public int getSeatNum() {
        return seatNum;
    }
}   
```

Ett till exempel från projektet är att constructor injection blir betydligt renare i Kotlin. Till exempel i `MainController` så ser det ut så här:
```kotlin
@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService
)
```
Om man jämför i Java så hade det sett ut så här:
```java
@Controller
public class MainController {
    private final TheaterService theaterService;
    private final BookingService bookingService;

    public MainController(
        TheaterService theaterService,
        BookingService bookingService
    ) {
        this.theaterService = theaterService;
        this.bookingService = bookingService;
    }
}
```
I Kotlin så deklareras och tilldelas fälten på samma ställe, medan man i Java måste skriva samma sak tre gånger.


### 3. Förbättra `find()`-funktionen
I den ursprungliga Kotlin Spring Boot-övningen finns en funktion som heter `find()` i `TheaterService`. Funktionen används för att hitta en plats i teatern genom att söka i listan med platser.
Utgå från implementationen innan JPA införs.

a. Vilket problem kan uppstå med den ursprungliga implementationen om den efterfrågade platsen inte finns?

b. Skriv om funktionen så att den kan hantera situationen där platsen inte finns.

c. Funktionen ska nu kunna returnera `null`. Vilka andra delar av koden påverkas av att funktionens returtyp ändras?

d. Visa hur den berörda koden i MainController behöver uppdateras så att applikationen kan hantera både situationen där platsen finns och situationen där den inte finns.

När jag gjorde första uppgiften så hanterade min `find()` redan `null` från början, men jag skriver ett exempel här som visar på hur det hade fungerat om man inte hanterade `null`.

a) Vi har följande "find-metod" från början:
```kotlin
fun find(row: Char, num: Int): Seat {
    return hiddenSeats.first { it.row == row && it.num == num }
}
```

Problemet med denna metod är att `hiddenSeats.first` kastar ett `NoSuchElementException` om den inte hittar en plats som matchar. Användaren kommer därför få ett "Whitelabel Error Page"-fel med status 500 istället för ett vanligt svar, vilket inte säger någonting förutom att det är något internt fel.

b) Nu skriver vi om funktionen så att den istället hanterar `null`:
```kotlin
fun find(row: Char, num: Int): Seat? {
    return hiddenSeats.firstOrNull { it.row == row && it.num == num }
}
```

c) Nu kan funktionen hantera och returnera `null` när platsen inte finns. Problemen som kvarstår är att rätta till de andra ställena i koden som använder sig av `find()`.
Det ställe som använder sig av `find()` är `checkAvailability` i `MainController` som sedan skickar vidare resultaten till `isSeatFree` i `BookingService`. `isSeatFree` har en parameter som har typen `Seat` vilket innebär att den inte accepterar `null`, så raden `bookingService.isSeatFree(seat)` kommer då få ett kompileringsfel.
```kotlin
@PostMapping("/checkAvailability")
fun checkAvailability(
    @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
    model: Model
): String {
    val seat = theaterService.find(bean.selectedSeatRow, bean.selectedSeatNum)

    bean.result = if (bookingService.isSeatFree(seat)) "Seat $seat is available"
                    else "Seat $seat is booked"

    model.addAttribute("bean", bean)
    return "seatBooking"
}
```

d) Nu ändrar vi så att den istället hanterar `null` och visar ett bra felmeddelande till användaren:
```kotlin
@PostMapping("/checkAvailability")
fun checkAvailability(
    @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
    model: Model
): String {
    val seat = theaterService.find(bean.selectedSeatRow, bean.selectedSeatNum)

    bean.result = when {
        seat == null -> "Seat does not exist"
        bookingService.isSeatFree(seat) -> "Seat $seat is available"
        else -> "Seat $seat is booked"
    }

    model.addAttribute("bean", bean)
    return "seatBooking"
}
```

Nu hanterar `checkAvailability` `null` genom att skriva ut "Seat does not exist" när en plats inte finns och när den har kollat att det inte är `null` vet den att `seat` kan skickas till `isSeatFree`. Det heter smart cast. Det blir nu mycket tydligare för användaren vad som händer.

## Del 2

### 1. `Seat` och `SeatRepository`
a. Förklara rollen av `Seat`-entiteten och `SeatRepository` i applikationen. Hur interagerar de med Hibernate?
b. Beskriv hur de samverkar med Hibernate och databasen.

a) `Seat` är annoterad med `@Entity` vilket gör att Hibernate ser den som en entitet, därmed skapas en tabell för den och med:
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
`@field:Id` säger till Hibernate att behandla propertyn som en primärnyckel inuti tabellen.
`@field:GeneratedValue(strategy = GenerationType.IDENTITY)` säger till Hibernate att använda IDENTITY som strategi för att generera id:t, vilket betyder att databasen skapar id:t själv istället för Hibernate.
Anledningen till varför man har `val id: Long? = null` är för att id:t inte finns förrän databasen har skapat det. `Long?` används för att det nya objektet inte har ett id än och då sätts det till `null` före `SeatRepository` sparar det med `save()`. `= null` används som ett standardvärde så att man inte själv behöver sätta id när man skapar objektet. Eftersom databasen skapar id:t är det alltid `null` på ett nytt `Seat`, så `save()` gör en INSERT. Om man hämtar ett befintligt `Seat` från databasen har det redan ett id, och då blir `save()` en UPDATE.

`SeatRepository` är ett interface som ärver `JpaRepository<Seat, Long>` vilket gör den till ett repository. Spring skapar automatiskt en implementation av interfacet när programmet startar. Repositoryt pratar med databasen via Hibernate. Repositoryt får flera olika standardmetoder som till exempel, `save()` och `findById()`. Sedan kan man också skapa egna metoder som också kan göra saker i databasen. I det här fallet så finns metoden:
```kotlin
fun findBySeatRowAndSeatNum(seatRow: Char, seatNum: Int): Seat
```
som används för att hitta ett `Seat` via rad och platsnummer. Anledningen till varför den är skriven som den är skriven är för att Spring Data har standardsyntax för hur man kan skriva frågor i metodnamnet. I det här fallet blir JPQL-frågan:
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

Att det står `: Seat` på slutet innebär att metoden returnerar ett `Seat`-objekt, och om frågan inte hittar en plats med rätt seatRow och seatNum så kommer den att kasta ett `EmptyResultDataAccessException`.

b)  Flödet blir: `SeatRepository` → Spring Data (bygger JPQL) → Hibernate (gör om till SQL, kör via JDBC) → databasen. Svaret går tillbaka samma väg, och Hibernate gör om raderna till `Seat`-objekt.

### 2. Nullsäkerhet i Kotlin och JPA
Hur fungerar nullsäkerhet i Kotlin? Förklara särskilt:
* Skillnaden mellan en nullable och en non-nullable variabel.
* Varför ett databasgenererat ID kan behöva vara nullable i en JPA-entitet.
* Hur man kan hantera ett värde som eventuellt är null.

I Kotlin så får variabler antingen vara `null` eller inte. Ett exempel på en variabel som får vara `null` är `val number: Int?`. Frågetecknet säger till Kotlin att den här variabeln får antingen vara en `Int` eller `null`. En variabel som aldrig får vara `null` skrivs `val number: Int`. Att använda en nullable variabel i Kotlin fungerar lite annorlunda än i Java, man behöver nämligen hantera att den kan vara null innan man kan börja använda den, annars får man ett kompileringsfel. Som exempel så har vi variabeln `val maybeNull: Int?` som vi ska använda nedan.
```kotlin
val number: Int = maybeNull + 2
println(number)
```
Detta kommer inte att fungera eftersom vi inte vet om `maybeNull` är `null` eller en `Int` vid det stadiet. Därför måste vi först kontrollera om `maybeNull` faktiskt är `null` eller inte.
```kotlin
if (maybeNull != null) {
    val number: Int = maybeNull + 2
    println(number)
} else {
    println("maybeNull är null")
}
```
Det här fungerar eftersom Kotlin har någonting som kallas smart cast. Det innebär att när den vet att vi har hanterat `null` så kan den använda `maybeNull` som en vanlig `Int`.

Ett annat exempel på hur man kan hantera `null` i Kotlin är om vi har en variabel `val name: String?` och vi vill skriva ut längden på variabeln så kan vi skriva `val length = name?.length ?: 0` här använder vi oss av ett safe call `name?.length` som följs upp av en Elvis-operator `?: 0` som istället för `null` ger oss `0` som svar när `name` är `null`.

I koden så har jag klassen `Seat` som innehåller 
```kotlin
@field:Id
@field:GeneratedValue(strategy = GenerationType.IDENTITY)
val id: Long? = null
``` 
Anledningen till varför vi vill sätta ett databasgenererat id till `null` är för att databasen genererar id:t istället för vår kod. Id:t finns därför inte förrän objektet har sparats i databasen. Man skriver inte `Long` som typ eftersom Kotlin då hade krävt ett värde till exempel `0`, som kan misstas för ett riktigt id. Därför skriver man istället `Long?` och sätter `= null` som standardvärde så att man vet att det inte finns ett id än. Det är också praktiskt eftersom Spring Data kollar om värdet på id:t är `null` eller inte när den anropar `save()`. Om det är `null` så blir anropet till databasen en INSERT och om värdet inte är `null` så blir det en UPDATE på raden som redan finns. 

### 3. Skapa initial data
Vad gör funktionen createInitialData() i MainController?
Beskriv steg för steg:
* Varifrån kommer informationen om platserna?
* Vad gör seatRepository.saveAll()?
* Hur sparas informationen i databasen?
* Vad händer när funktionen anropar homePage(model)?

`createInitialData()` skapar all data en gång vid anrop av URL:en `http://localhost:8080/bootstrap`. Den får all information från `TheaterService` som har ett `init`-block som körs vid start av programmet. Den skapar alla platser, sätter olika priser och beskrivningar beroende på logiken i de privata metoderna som finns i `TheaterService` och lägger till dem i en lista som heter `hiddenSeats`. Sedan kommer man åt den listan via en property med en egen getter som heter `seats`. Det finns en `if`-sats `if (seatRepository.count() == 0L)` som kollar ifall tabellen är tom, ifall den är tom så anropas `seatRepository.saveAll()` som tar in alla `theaterService.seats` och sparar dem i databasen. `saveAll` fungerar som en loop så den itererar över alla `seats` som anropar `save` för varje plats och lägger in den som en rad i `seats`-tabellen i databasen. Eftersom id:t är `null` så räknas varje plats som ny, och då skapar Hibernate en INSERT för varje plats. Databasen ger sedan varje plats ett id och allt sker i en och samma transaktion, så om någonting går fel så återställer den till före `saveAll` kördes. Sedan returnerar `createInitialData` resultatet av `homePage(model)` vilket innebär att den kör metoden `homePage` som visar samma vy som startsidan. Det fungerar så att `homePage(model)` lägger en tom `CheckAvailabilityBackingBean` i modellen och returnerar sedan `"seatBooking"`. Då visas samma sida som startsidan men vi ligger kvar på samma adress, alltså `/bootstrap`.


### 4. Hämta platser från databasen
* Skriv ett exempel på en metod i SeatRepository som hämtar alla platser i en viss rad, till exempel rad A.
* Förklara också hur Spring Data JPA vet vilken fråga som ska köras utifrån metodens namn.

Ett exempel på en metod som hämtar alla platser i en viss rad kan se ut så här `fun findBySeatRow(seatRow: Char): List<Seat>`. Ett anrop i koden kan se ut så här `val seatsInRowA = seatRepository.findBySeatRow('A')`. Det här fungerar eftersom Spring Data JPA gör om orden på metoden till en faktisk JPQL-fråga. I det här fallet så blir frågan `SELECT s FROM Seat s WHERE s.seatRow = ?1`. `find` betyder `SELECT`, `BySeatRow` betyder `WHERE s.seatRow = ?1` där `?1` är parametern i metoden, `seatRow`. Den vet att det gäller `Seat` eftersom `SeatRepository` ärver `JpaRepository<Seat, Long>`. Vi returnerar `List<Seat>`, det innebär att alla platser som matchar returneras istället för bara en. Det hade kastats ett `IncorrectResultSizeDataAccessException` om man bara hade returnerat `Seat` på `findBySeatRow` eftersom det finns fler platser än en.

### 5. Vanlig klass eller data class?
I JPA-övningen använder vi en vanlig Kotlin-klass för Seat i stället för en data class.
Förklara varför en vanlig klass ofta är ett bättre val för JPA-entiteter.
Nämn minst två egenskaper hos Kotlin data class som kan skapa problem när klassen används som en JPA-entitet.

En data class i Kotlin skapar automatiskt `equals()`, `hashCode()`, `toString()` och `copy()`. Den gör det utifrån alla properties i konstruktorn. Det innebär att det kan skapa flera problem. Ett problem är att `equals()` och `hashCode()` kommer att bygga på alla properties, även `id`-propertyn som i vårt fall är `null` innan objektet har sparats. Det kommer att göra så att `hashCode()` ändras när databasen ger objektet ett id. Så om objektet ligger i till exempel ett `HashSet` går det inte längre att hitta eftersom det är lagrat med det gamla hashvärdet. Ett till problem är att `toString()`, `equals()` och `hashCode()` läser alla properties även de med relationer såsom `@OneToMany` eller `@ManyToOne`. I vårt fall blir det inget problem med `Seat` men om vi skulle haft det hade det kunnat bli problem. Ett exempel är att om relationen är lazy loaded (`FetchType.LAZY`) kommer `toString()` att tvinga Hibernate att hämta den. Det skapar extra databasfrågor, eller ger ett `LazyInitializationException` om man redan har stängt sessionen. En vanlig klass är därför bättre eftersom den använder standardversionen av `equals()`, som bara ger true om det är exakt samma objekt. Man bestämmer också själv vad `toString()`, `equals()` och `hashCode()` ska göra. Exempel från min kod:
```kotlin
override fun toString(): String = "$seatRow-$seatNum, $$price, ($description)"
```

### 6. Databasgenererade ID:n
I Seat-entiteten används @Id och @GeneratedValue.

Förklara:
1. Vad dessa annoteringar gör.
2. När ID:t får sitt värde.
3. Varför ID-fältet kan deklareras som Long? och få startvärdet null.

```kotlin
@field:Id
@field:GeneratedValue(strategy = GenerationType.IDENTITY)
val id: Long? = null
```

1. `@Id` talar om för Hibernate att propertyn är tabellens primärnyckel. `@GeneratedValue(strategy = GenerationType.IDENTITY)` betyder att databasen skapar id:t, inte koden. Det räknas upp automatiskt, 1, 2, 3, etc. `@field:` behövs i Kotlin för att annotationerna ska hamna på fältet där Hibernate kommer att läsa dem.

2. När man skapar ett nytt `Seat` i koden, så har `id` först inget värde utan det är `null`. När vi använder repositoryt för att anropa `save()` så kommer Hibernate att skicka en INSERT till databasen utan id:t. Då förstår databasen att den ska skapa id:t och skickar tillbaka det. Sedan sätter Hibernate värdet på `id`. Med `GenerationType.IDENTITY` tvingas Hibernate att köra en INSERT direkt vid `save()`, eftersom id:t bara går att få från databasen. Då får `id` ett värde direkt när `save()` är färdig. Hibernate kan sätta id:t trots att det är en `val`, eftersom det skriver direkt i fältet med reflection.

3. Anledningen till varför `id` är `Long? = null` är för att id:t inte finns förrän objektet har sparats, så den måste tillåtas att vara null. Med `Long` hade man istället behövt ha ett låtsasvärde, `0` till exempel, som kan misstas för ett riktigt id. `= null` gör så att vi inte behöver skicka med ett id när vi skapar objektet. Spring Data använder även `null` för att veta om `save()` ska göra en INSERT när det är `null` eller annars en UPDATE. 