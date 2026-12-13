## Del 1

1. MainController och Spring MVC
a) Förklara syftet med MainController i applikationen. Beskriv hur controllern samverkar med: 
    i.   Modellen (Model).
    ii.  Vyn (Thymeleaf).
    iii. TheaterService och BookingService.
b) Förklara också vad som händer när användaren skickar formuläret för att kontrollera en plats.

    a) `MainController` är annoterad med `@Controller` vilket innebär att den tar emot webbförfrågningar och tolkar returvärden så som `"seatBooking"` som namnet på en vy. Den har i det här fallet `@GetMapping` och `@PostMapping` vilket visar vilken typ av förfrågan metoden hanterar och det går att sätta vilken URL hanteringen händer på. `@GetMapping("/")` som exempel. `MainController` innehåller ingen affärslogik, den tar bara emot en förfrågan, frågar om ett svar från tjänsten och sedan lägger den till data i modellen och väljer vilken vy som ska visas på hemsidan. Den använder sig av constructor injection för att få tillgång till `TheaterService` och `BookingService`. 

    i. Modellen
    `Model` fungerar typ som en map med data som sedan skickas till vyn. Till exempel i `homePage` så läggs en ny `CheckAvailabilityBackingBean` till under namnet `"bean"`. Den går sedan att använda i vyn med värdena som finns i `CheckAvailabilityBackingBean`.

    ii. Vyn
    Metoden `homePage` returnerar `"seatBooking"` vilket innebär att Thymeleaf kommer att leta upp `seatBooking.html` under mappen `templates/`. Inuti filen så kopplar `th:object="${bean}"` formuläret till bönan. `th:field` kopplar dropdown listan till ett fält i bönan och `th:each` skapar ett alternativ i rullistan för varje värde i `seatNums` och `seatRows`. `th:action="@{/checkAvailability}"` säger till vart formuläret ska skickas. `th:if` och `th:text` visar `result`.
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

    iii. `TheaterService` och `BookingService`
    `TheaterService` skapar alla platser när programmet startar genom `init`, `find()` letar upp platsen och returnerar `Seat`.
    `BookingService` avgör om platsen är ledig med `isSeatFree` vilket alltid returnerar `true` just nu.
    Det innebär alltså att all logik händer i tjänsterna istället för i controllern.

    b) När användaren skickar formuläret så skickar webbläsaren en `POST /checkAvailability` med formulärdatan. Sedan hittar Spring metoden `checkAvailability` via `@PostMapping("/checkAvailability")`. Spring skapar en `CheckAvailabilityBackingBean` som den fyller med värdena från formuläret, gör automatiskt om värdena till `Int` och `Char` via data binding och skickar den till parametern `bean`. Sedan söker `theaterService.find` efter platsen och sedan sätter metoden värdet till `bean.result` med en `if`-sats. Bönan läggs sedan i modellen och metoden returnerar `"seatBooking"`. Då bygger Thymeleaf om sidan igen och visar svaret i `<p th:if="${bean.result}" th:text="${bean.result}"></p>`. Värdena i dropdown listorna stannar kvar tack vare `th:field`.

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

2. Kotlin jämfört med Java
a) Vilka fördelar kan Kotlin erbjuda jämfört med Java när man utvecklar en Spring Boot-applikation?  Beskriv minst tre fördelar och ge exempel på hur de kan användas i  projektet.

    En fördel jämfört med Java är att Kotlin har `null` safety, vilket innebär att man kan se om någonting kan vara `null` eller inte. Ett exempel skulle kunna vara:
    `val cantBeNull: String` och `val canBeNull: String?` om man jämför de två så ser man att `canBeNull`s typ har ett frågetecken efter sig `String?`, vilket innebär att det är tillåtet att den variabeln får vara `null`. Till skillnad från den andra som inte har ett frågetecken efter `String`. Om man försöker använda en `String?` direkt, till exempel `canBeNull.length` så hade man fått ett kompileringsfel. Det man istället måste göra är att kontrollera att det faktiskt inte är `null` före man använder variabeln, t.ex. `canBeNull?.length`. Det är mycket bra då man får fel redan när koden kompileras istället för när programmet körs. I det här projektet används det i `Seat` där `val id: Long? = null` får vara `null`. Jämfört med Java så kan alla objekt vara `null` och det innebär att man kan råka stöta på `NullPointerException` mycket oftare.

    En annan fördel är att Kotlin använder sig av ranges, till exempel i `CheckAvailabilityBackingBean`: `val seatRows = 'A'..'O'`. Det betyder att den variabeln är en `CharRange` med bokstäverna A till och med O. Det gör det mycket smidigt att skapa sådana variabler och det blir också mycket mer lättläst. I Java skulle man istället behöva använda sig av till exempel en for loop som fyller en lista med de värdena eller liknande.

    En annan fördel är att Kotlin har mindre boilerplate än Java när man till exempel skapar `Seat`. I Kotlin så skapas instansvariablerna direkt i konstruktorn och getters skapas automatiskt vilket är mycket smidigt. Kotlin skapar också både getters och setters för `var` men bara getters för `val` eftersom `val` är immutable. I Java skulle man istället behöva skriva privata instansvariabler, egna konstruktorer, och en getter per variabel. Här är ett kodexempel som jämför båda språken.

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


3. Förbättra `find()`-funktionen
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

    Problemet med denna metod är att `hiddenSeats.first` kastar ett `NoSuchElementException` om den inte hittar ett säte som matchar. Användaren kommer därför få ett "Whitelabel Error Page"-fel med status 500 istället för ett vanligt svar, vilket inte säger någonting förutom att det är något internt fel.

    b) Nu skriver vi om funktionen så att den istället hanterar `null`:
    ```kotlin
    fun find(row: Char, num: Int): Seat? {
        return hiddenSeats.firstOrNull { it.row == row && it.num == num }
    }
    ```

    c) Nu kan funktionen hantera och returnera `null` när platsen inte finns. Problemen som kvarstår är att rätta till de andra ställen i koden som använder sig av `find()`.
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

    Nu hanterar `checkAvailability` `null` genom att skriva ut "Seat does not exist" när ett säte inte finns och när den har kollat att det inte är `null` vet den att `seat` kan skickas till `isSeatFree`. Det heter smart cast. Det blir nu mycket tydligare för användaren vad som händer.

## Del 2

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
