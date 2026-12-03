import kotlin.math.roundToInt
import kotlin.random.Random

// ==========================================
// 1. DATA MODELS & SHARED STATE
// ==========================================
data class BusTrip(
    val operator: String,
    val busClass: String,
    val departTime: String,
    val arriveTime: String,
    val duration: String,
    val bay: String,
    val baseFare: Int,
    val ticketsLeft: Int
)

data class ClaimedTicket(
    val refId: String,
    val operator: String,
    val busClass: String,
    val destination: String,
    val date: String,
    val departTime: String,
    val arriveTime: String,
    val duration: String,
    val bay: String,
    val passengerName: String,
    val regularQty: Int,
    val discountQty: Int,
    val totalFare: Int,
    val isPaid: Boolean,
    val paymentLabel: String, // e.g., "GCash", "Maya", or "Cash at Counter"
    val statusCategory: String // "Active", "Upcoming", "Past"
)

object AppState {
    var selectedDestination = "Cubao Terminal"
    var selectedDate = "Dec 05, 2026"
    var initialTicketCount = 2

    val availableTrips = listOf(
        BusTrip("Victory Liner", "Deluxe Aircon", "08:30 AM", "10:45 AM", "2h 15m", "Bay 04", 280, 14),
        BusTrip("Genesis Transport", "Regular Aircon", "09:15 AM", "11:45 AM", "2h 30m", "Bay 02", 240, 8),
        BusTrip("Five Star Bus", "Deluxe Aircon", "10:00 AM", "12:15 PM", "2h 15m", "Bay 05", 280, 22)
    )

    val tickets = mutableListOf(
        ClaimedTicket(
            refId = "#TMA-84920",
            operator = "Victory Liner",
            busClass = "Deluxe Aircon",
            destination = "Cubao Terminal",
            date = "Dec 05, 2026",
            departTime = "08:30 AM",
            arriveTime = "10:45 AM",
            duration = "2h 15m",
            bay = "Bay 04",
            passengerName = "Juan Dela Cruz",
            regularQty = 2,
            discountQty = 0,
            totalFare = 560,
            isPaid = true,
            paymentLabel = "GCash",
            statusCategory = "Active"
        ),
        ClaimedTicket(
            refId = "#TMA-84915",
            operator = "Genesis Transport",
            busClass = "Regular Aircon",
            destination = "Baguio Terminal",
            date = "Dec 05, 2026",
            departTime = "01:00 PM",
            arriveTime = "03:30 PM",
            duration = "2h 30m",
            bay = "Bay 02",
            passengerName = "Juan Dela Cruz",
            regularQty = 1,
            discountQty = 0,
            totalFare = 240,
            isPaid = false,
            paymentLabel = "Cash at Counter",
            statusCategory = "Active"
        ),
        ClaimedTicket(
            refId = "#TMA-85102",
            operator = "Five Star Bus",
            busClass = "Deluxe Aircon",
            destination = "Pasay Terminal",
            date = "Dec 12, 2026",
            departTime = "09:00 AM",
            arriveTime = "11:15 AM",
            duration = "2h 15m",
            bay = "Bay 05",
            passengerName = "Juan Dela Cruz",
            regularQty = 1,
            discountQty = 0,
            totalFare = 280,
            isPaid = true,
            paymentLabel = "Maya",
            statusCategory = "Upcoming"
        ),
        ClaimedTicket(
            refId = "#TMA-79311",
            operator = "Victory Liner",
            busClass = "Deluxe Aircon",
            destination = "Cubao Terminal",
            date = "Nov 20, 2026",
            departTime = "07:00 AM",
            arriveTime = "09:15 AM",
            duration = "2h 15m",
            bay = "Bay 04",
            passengerName = "Juan Dela Cruz",
            regularQty = 2,
            discountQty = 0,
            totalFare = 560,
            isPaid = true,
            paymentLabel = "GCash",
            statusCategory = "Past"
        )
    )
}

// ==========================================
// 2. CLI FORMATTING & INPUT HELPERS
// ==========================================
fun printHeader(title: String, subtitle: String? = null) {
    println("\n=======================================================")
    println("  $title")
    if (subtitle != null) println("  $subtitle")
    println("=======================================================")
}

fun promptChoice(label: String = "Select option"): String {
    print("\n$label > ")
    return readlnOrNull()?.trim() ?: ""
}

fun formatStatusBadge(ticket: ClaimedTicket): String {
    return when {
        ticket.statusCategory == "Past" -> "[COMPLETED]"
        ticket.isPaid -> "[PAID • READY TO BOARD (${ticket.paymentLabel})]"
        else -> "[UNPAID • PAY AT COUNTER]"
    }
}

// ==========================================
// 3. SCREEN 1: HOME ("Where to?")
// ==========================================
fun showHomeScreen() {
    while (true) {
        printHeader("SCREEN 1: BUS TERMINAL A — WHERE TO?", "End-User Online Bus Ticket Claiming")
        println("  FROM (Fixed) : Bus Terminal A")
        println("  TO           : ${AppState.selectedDestination}")
        println("  DEPARTURE    : ${AppState.selectedDate}")
        println("  TICKETS      : ${AppState.initialTicketCount} Ticket(s)")
        println("-------------------------------------------------------")

        val readyTicket = AppState.tickets.firstOrNull { it.statusCategory == "Active" }
        if (readyTicket != null) {
            val paxTotal = readyTicket.regularQty + readyTicket.discountQty
            println("  READY TO BOARD:")
            println("  * ${readyTicket.operator} (${readyTicket.refId}) ${formatStatusBadge(readyTicket)}")
            println("    ${readyTicket.departTime} -> ${readyTicket.arriveTime} | Terminal A to ${readyTicket.destination}")
            println("    ${readyTicket.bay} • $paxTotal Ticket(s)")
            println("-------------------------------------------------------")
        }

        println("  [1] Search Buses (Edit Destination, Date & Qty)")
        if (readyTicket != null) {
            println("  [2] View Ready-to-Board QR Pass (${readyTicket.refId})")
        }
        println("  [3] My Tickets (Active / Upcoming / Past)")
        println("  [4] Terminal Info (Hours, Bays & Discount Rules)")
        println("  [0] Exit Application")

        when (promptChoice()) {
            "1" -> configureSearchAndProceed()
            "2" -> if (readyTicket != null) showTicketPassScreen(readyTicket)
            "3" -> showMyTicketsScreen()
            "4" -> showTerminalInfoScreen()
            "0" -> {
                println("\nThank you for using Bus Terminal A Ticketing. Safe travels!")
                return
            }
            else -> println("Invalid selection. Please try again.")
        }
    }
}

fun configureSearchAndProceed() {
    printHeader("CONFIGURE TRIP SEARCH", "Origin is locked to Bus Terminal A")
    println("  Select Destination:")
    println("  [1] Cubao Terminal")
    println("  [2] Baguio Terminal")
    println("  [3] Pasay Terminal")
    println("  [Enter] Keep current (${AppState.selectedDestination})")
    when (promptChoice("Destination")) {
        "1" -> AppState.selectedDestination = "Cubao Terminal"
        "2" -> AppState.selectedDestination = "Baguio Terminal"
        "3" -> AppState.selectedDestination = "Pasay Terminal"
    }

    println("\n  Select Departure Date:")
    println("  [1] Dec 05, 2026")
    println("  [2] Dec 06, 2026")
    println("  [3] Dec 07, 2026")
    println("  [Enter] Keep current (${AppState.selectedDate})")
    when (promptChoice("Date")) {
        "1" -> AppState.selectedDate = "Dec 05, 2026"
        "2" -> AppState.selectedDate = "Dec 06, 2026"
        "3" -> AppState.selectedDate = "Dec 07, 2026"
    }

    print("\n  Enter Ticket Quantity [1-10] (Enter to keep ${AppState.initialTicketCount}): ")
    val qtyInput = readlnOrNull()?.trim()?.toIntOrNull()
    if (qtyInput != null && qtyInput in 1..10) {
        AppState.initialTicketCount = qtyInput
    }

    showResultsScreen()
}

// ==========================================
// 4. SCREEN 2: BUS TRIP RESULTS
// ==========================================
fun showResultsScreen() {
    var activeFilter = "All"

    while (true) {
        val sortedTrips = when (activeFilter) {
            "Earliest" -> AppState.availableTrips.sortedBy { it.departTime }
            "Lowest Fare" -> AppState.availableTrips.sortedBy { it.baseFare }
            else -> AppState.availableTrips
        }

        printHeader(
            "SCREEN 2: AVAILABLE BUSES",
            "Terminal A to ${AppState.selectedDestination} | ${AppState.selectedDate} • ${AppState.initialTicketCount} Ticket(s)"
        )
        println("  Active Filter: [$activeFilter]   (Filters: [A] All | [E] Earliest | [L] Lowest Fare)")
        println("-------------------------------------------------------")

        sortedTrips.forEachIndexed { index, trip ->
            println("  [${index + 1}] ${trip.operator} (${trip.busClass})  --  [${trip.ticketsLeft} left]")
            println("      ${trip.departTime} --(${trip.duration})--> ${trip.arriveTime} | ${trip.bay}")
            println("      Fare: PHP ${trip.baseFare} / ticket")
            println()
        }
        println("  [0] Back to Home")

        when (val choice = promptChoice("Select bus [1-${sortedTrips.size}] or filter [A/E/L]").uppercase()) {
            "A" -> activeFilter = "All"
            "E" -> activeFilter = "Earliest"
            "L" -> activeFilter = "Lowest Fare"
            "0" -> return
            else -> {
                val idx = choice.toIntOrNull()?.minus(1)
                if (idx != null && idx in sortedTrips.indices) {
                    val claimCompleted = showCheckoutScreen(sortedTrips[idx])
                    if (claimCompleted) return // Returns cleanly to Home hub after pass flow
                } else {
                    println("Invalid option. Enter 1-${sortedTrips.size}, A, E, L, or 0.")
                }
            }
        }
    }
}

// ==========================================
// 5. SCREEN 3: CLAIM & CHECKOUT
// ==========================================
fun showCheckoutScreen(trip: BusTrip): Boolean {
    var passengerName = "Juan Dela Cruz"
    var mobileNumber = "0917 123 4567"
    var regQty = AppState.initialTicketCount
    var discQty = 0
    var isEWallet = true
    var walletProvider = "GCash"

    val discountedFare = (trip.baseFare * 0.8).roundToInt()

    while (true) {
        val totalFare = (regQty * trip.baseFare) + (discQty * discountedFare)
        val ctaLabel = if (isEWallet) "Pay PHP $totalFare.00 & Claim Ticket" else "Generate Counter Claim Pass"

        printHeader(
            "SCREEN 3: CLAIM BUS TICKET",
            "${trip.operator} (${trip.busClass}) | Terminal A -> ${AppState.selectedDestination}"
        )
        println("  Schedule       : ${AppState.selectedDate} at ${trip.departTime} (${trip.bay})")
        println("-------------------------------------------------------")
        println("  PASSENGER INFORMATION:")
        println("  [1] Full Name      : $passengerName")
        println("  [2] Mobile Number  : $mobileNumber")
        println("-------------------------------------------------------")
        println("  TICKET QUANTITY (No Seat Selection):")
        println("  [3] Regular (PHP ${trip.baseFare})             : $regQty")
        println("  [4] Student/Senior/PWD (PHP $discountedFare)   : $discQty")
        println("-------------------------------------------------------")
        println("  CLAIM / PAYMENT OPTION:")
        if (isEWallet) {
            println("  [5] (•) E-Wallet (GCash / Maya)  <-- SELECTED")
            println("          Instant QR • Proceed straight to Boarding Bay")
            println("          Active Wallet: [$walletProvider] (Linked to $mobileNumber)")
            println("      ( ) Pay Cash at Terminal Counter")
        } else {
            println("  [5] ( ) E-Wallet (GCash / Maya)")
            println("      (•) Pay Cash at Terminal Counter  <-- SELECTED")
            println("          Unpaid claim slip • Pay at Cashier 30 mins before trip")
        }
        println("-------------------------------------------------------")
        println("  TOTAL FARE: PHP $totalFare.00")
        println("  [6] >> $ctaLabel <<")
        println("  [0] Back to Bus Results")

        when (promptChoice("Select field to edit [1-5] or [6] to Claim")) {
            "1" -> {
                print("  Enter Full Name: ")
                val input = readlnOrNull()?.trim()
                if (!input.isNullOrEmpty()) passengerName = input
            }
            "2" -> {
                print("  Enter Mobile Number: ")
                val input = readlnOrNull()?.trim()
                if (!input.isNullOrEmpty()) mobileNumber = input
            }
            "3" -> {
                print("  Enter Regular Ticket Quantity: ")
                val q = readlnOrNull()?.trim()?.toIntOrNull()
                if (q != null && q >= 0 && (q + discQty) >= 1) regQty = q
                else println("  Total tickets must be at least 1.")
            }
            "4" -> {
                print("  Enter Student/Senior/PWD Ticket Quantity: ")
                val q = readlnOrNull()?.trim()?.toIntOrNull()
                if (q != null && q >= 0 && (regQty + q) >= 1) discQty = q
                else println("  Total tickets must be at least 1.")
            }
            "5" -> {
                println("\n  Choose Payment / Claim Method:")
                println("  [1] E-Wallet — GCash (Instant QR)")
                println("  [2] E-Wallet — Maya (Instant QR)")
                println("  [3] Pay Cash at Terminal Counter (Unpaid Claim Pass)")
                when (promptChoice("Method")) {
                    "1" -> { isEWallet = true; walletProvider = "GCash" }
                    "2" -> { isEWallet = true; walletProvider = "Maya" }
                    "3" -> { isEWallet = false }
                }
            }
            "6" -> {
                // Decision Diamond: Confirm Claim?
                println("\n-------------------------------------------------------")
                println("  CONFIRM TICKET CLAIM?")
                println("  Passenger : $passengerName ($mobileNumber)")
                println("  Route     : Terminal A -> ${AppState.selectedDestination}")
                println("  Tickets   : ${regQty}x Regular, ${discQty}x Discounted")
                println("  Method    : ${if (isEWallet) "E-Wallet ($walletProvider)" else "Pay Cash at Counter"}")
                println("  Total     : PHP $totalFare.00")
                println("-------------------------------------------------------")
                val confirm = promptChoice("Confirm claim? [Y = Confirm / N = Cancel to Home]").uppercase()

                if (confirm == "Y") {
                    val newTicket = ClaimedTicket(
                        refId = "#TMA-${Random.nextInt(10000, 99999)}",
                        operator = trip.operator,
                        busClass = trip.busClass,
                        destination = AppState.selectedDestination,
                        date = AppState.selectedDate,
                        departTime = trip.departTime,
                        arriveTime = trip.arriveTime,
                        duration = trip.duration,
                        bay = trip.bay,
                        passengerName = passengerName,
                        regularQty = regQty,
                        discountQty = discQty,
                        totalFare = totalFare,
                        isPaid = isEWallet,
                        paymentLabel = if (isEWallet) walletProvider else "Cash at Counter",
                        statusCategory = "Active"
                    )
                    // Update Active Tickets State for Screen 5 & Screen 1
                    AppState.tickets.add(0, newTicket)
                    showTicketPassScreen(newTicket)
                    return true
                } else {
                    // Flowchart branch: [Cancel] loops directly back to Screen 1 (Home)
                    println("\n  Claim cancelled. Returning to Home...")
                    return true
                }
            }
            "0" -> return false
            else -> println("Invalid choice.")
        }
    }
}

// ==========================================
// 6. SCREEN 4: DIGITAL TICKET PASS (QR CODE)
// ==========================================
fun showTicketPassScreen(ticket: ClaimedTicket) {
    while (true) {
        printHeader("SCREEN 4: YOUR DIGITAL TICKET PASS", "Reference ID: ${ticket.refId}")
        println("  +---------------------------------------------------+")
        println("  | ${ticket.operator.padEnd(28)} ${ticket.refId.padStart(20)} |")
        println("  |                                                   |")
        println("  | ${ticket.departTime}  ---[ ${ticket.duration} ]--->  ${ticket.arriveTime}         |")
        println("  | Terminal A  ->  ${ticket.destination.padEnd(33)} |")
        println("  |---------------------------------------------------|")
        println("  | TERMINAL        BAY               CLASS           |")
        println("  | Term. A         ${ticket.bay.padEnd(17)} ${ticket.busClass.substringBefore(" ").padEnd(15)} |")
        println("  |---------------------------------------------------|")
        println("  | Claimed By : ${ticket.passengerName.padEnd(36)} |")
        val summary = "${ticket.regularQty}x Regular, ${ticket.discountQty}x Discounted • PHP ${ticket.totalFare}.00"
        println("  | Tickets    : ${summary.padEnd(36)} |")
        println("  | Status     : ${formatStatusBadge(ticket).padEnd(36)} |")
        println("  |---------------------------------------------------|")
        println("  |                 [ QR CODE: ${ticket.refId.removePrefix("#")} ]                 |")
        println("  |                 █▀▀▀█ ▄▀▄ █▀▀▀█                   |")
        println("  |                 █ █ █ ▀▄▀ █ █ █                   |")
        println("  |                 █▄▄▄█ ▀ ▀ █▄▄▄█                   |")
        println("  +---------------------------------------------------+")

        val gateNote = if (ticket.isPaid) {
            "Instruction: Present QR at Terminal A Boarding Gate (${ticket.bay})."
        } else {
            "Instruction: Present QR at Ticket Counter 1-3 to pay PHP ${ticket.totalFare}.00."
        }
        println("  $gateNote")
        println("\n  [1] Download & Save Pass")
        println("  [0] Back")

        when (promptChoice()) {
            "1" -> println("\n  [SUCCESS] Ticket ${ticket.refId} saved to device! Ready to present at Terminal A.")
            "0" -> return
            else -> println("Invalid choice.")
        }
    }
}

// ==========================================
// 7. SCREEN 5: MY TICKETS ("Tickets" Tab)
// ==========================================
fun showMyTicketsScreen() {
    var selectedTab = "Active"

    while (true) {
        val filtered = AppState.tickets.filter { it.statusCategory == selectedTab }

        printHeader("SCREEN 5: MY TICKETS", "Filter Tabs: [1] Active | [2] Upcoming | [3] Past")
        println("  Current Tab: [ $selectedTab ] (${filtered.size} ticket(s))")
        println("-------------------------------------------------------")

        if (filtered.isEmpty()) {
            println("  No $selectedTab tickets found.")
        } else {
            filtered.forEachIndexed { index, t ->
                val totalPax = t.regularQty + t.discountQty
                println("  [${index + 1}] ${t.operator} (${t.refId})  ${formatStatusBadge(t)}")
                println("      ${t.date} • ${t.departTime} -> ${t.arriveTime}")
                println("      Terminal A -> ${t.destination} • ${t.bay} • $totalPax Ticket(s)")
                println("      -> Enter [${index + 1}] to View QR Pass")
                println()
            }
        }
        println("  [0] Back to Home")

        val choice = promptChoice("Switch tab [1-3]? Or enter [V1..V${filtered.size}] to view QR").uppercase()
        when {
            choice == "0" -> return
            choice == "1" && filtered.isEmpty() -> selectedTab = "Active"
            choice == "2" && filtered.isEmpty() -> selectedTab = "Upcoming"
            choice == "3" && filtered.isEmpty() -> selectedTab = "Past"
            choice == "T1" -> selectedTab = "Active"
            choice == "T2" -> selectedTab = "Upcoming"
            choice == "T3" -> selectedTab = "Past"
            else -> {
                val num = choice.removePrefix("V").toIntOrNull()
                if (num != null && num in 1..filtered.size) {
                    showTicketPassScreen(filtered[num - 1])
                } else {
                    println("  Tip: Type T1 (Active), T2 (Upcoming), T3 (Past), 1-${filtered.size} to open QR, or 0 for Home.")
                }
            }
        }
    }
}

// ==========================================
// 8. SCREEN 6: TERMINAL INFO ("Info" Tab)
// ==========================================
fun showTerminalInfoScreen() {
    printHeader("SCREEN 6: BUS TERMINAL A GUIDE", "Passenger Information & Policies")
    println("  1. OPERATING HOURS")
    println("     Daily: 4:00 AM - 11:30 PM")
    println("     Ticket Counters 1-3 & QR Boarding Gates open for all trips.\n")
    println("  2. BOARDING BAY DIRECTORY")
    println("     Bays 01-03 : Northbound Routes (Baguio, Pangasinan)")
    println("     Bays 04-06 : Metro Manila Routes (Cubao, Pasay)\n")
    println("  3. FARE DISCOUNT POLICY")
    println("     20% discount for Students, Senior Citizens, and PWDs.")
    println("     Present valid ID at the boarding gate alongside your QR pass.")
    println("-------------------------------------------------------")
    promptChoice("Press [Enter] to return to Home")
}

// ==========================================
// ENTRY POINT
// ==========================================
fun main() {
    showHomeScreen()
}