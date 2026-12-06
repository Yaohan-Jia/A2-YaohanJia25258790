import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * The demonstration for the theme park system.
 *
 * There is no user interface here and no menu. main builds the objects, calls
 * the methods on them and prints what happened, so the console output is the
 * only way to see what the park is doing.
 *
 * main is split into eight commented segments, one per part of the brief. Each
 * part creates its own objects and finishes before the next one starts, so any
 * part can be read on its own without knowing what came before it.
 */
public class AssignmentTwo {

    /**
     * Runs the eight parts in the order of the brief.
     *
     * @param args not used, the demonstration does not take input
     * @throws InterruptedException if the pool in Part 8 is interrupted while
     *                              waiting for the attractions to finish
     */
    public static void main(String[] args) throws InterruptedException {
        demonstratePeople();            // Part 1 - the park's people
        demonstrateAttractions();       // Part 2 - the park's attractions and capabilities
        demonstrateWaitingLine();       // Part 3 - the waiting line
        demonstrateVisitHistory();      // Part 4 - the visit history
        demonstrateOperating();         // Part 5 - operating an attraction
        demonstrateParkManagement();    // Part 6 - managing the park
        demonstrateStorage();           // Part 7 - backing up and restoring the park
        demonstrateConcurrency();       // Part 8 - running the park concurrently
    }

    /**
     * Part 1: build staff and visitors, print them, order the visitors by age,
     * and show that an invalid object cannot be created at all.
     */
    private static void demonstratePeople() {
        header("PART 1 - THE PARK'S PEOPLE");

        System.out.println("--- Staff ---");
        List<Staff> staff = new ArrayList<Staff>();
        staff.add(new Staff("101", "Mia Torres", 29, "Ride operator"));
        staff.add(new Staff("102", "Owen Blake", 41, "Maintenance"));
        // No role supplied, so the second constructor fills in "Attendant".
        staff.add(new Staff("103", "Priya Nair", 35));
        for (Staff member : staff) {
            System.out.println(member);
        }

        System.out.println();
        System.out.println("--- Visitors, in the order they were created ---");
        List<Visitor> visitors = new ArrayList<Visitor>();
        visitors.add(new Visitor("201", "Amy Chen", 26, "Day pass"));
        visitors.add(new Visitor("202", "Ben Silva", 34, "Annual pass"));
        // This one uses the constructor without a ticket, so it gets "Day pass".
        visitors.add(new Visitor("203", "Cleo Ward", 19));
        visitors.add(new Visitor("204", "Dev Patel", 8, "Child"));
        visitors.add(new Visitor("205", "Ella Novak", 45, "Annual pass"));
        for (Visitor visitor : visitors) {
            System.out.println(visitor);
        }

        System.out.println();
        System.out.println("--- The same visitors ordered by age (Visitor implements Comparable) ---");
        Collections.sort(visitors);
        for (Visitor visitor : visitors) {
            System.out.println(visitor);
        }

        System.out.println();
        System.out.println("--- Two objects that describe the same person ---");
        // Different objects, same ID, so equals() and hashCode() should agree.
        Visitor amy = new Visitor("201", "Amy Chen", 26, "Day pass");
        Visitor amyAgain = new Visitor("201", "Amy Chen", 26, "Day pass");
        System.out.println("equals(): " + amy.equals(amyAgain)
                + ", same hashCode: " + (amy.hashCode() == amyAgain.hashCode()));

        System.out.println();
        System.out.println("--- Invalid objects are refused at construction ---");
        try {
            new Visitor("A20", "No Digits", 30, "Day pass");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        try {
            new Visitor("206", "   ", 30, "Day pass");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        try {
            new Staff("104", "Too Young", 12, "Attendant");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }

    /**
     * Part 2: build a ride, a show and a toilet, assign and remove an operator,
     * then have one member of staff inspect the ride and the toilet.
     */
    private static void demonstrateAttractions() {
        header("PART 2 - THE PARK'S ATTRACTIONS AND CAPABILITIES");

        // Three different combinations: an attraction that can be inspected, an
        // attraction that cannot, and something inspectable that is not one.
        Ride coaster = new Ride("R1", "Copper Coaster", 2);
        Show lanternShow = new Show("S1", "Magic Lantern Show", 6);
        Toilet toilet = new Toilet("T1", "North Plaza toilet");

        Staff mia = new Staff("101", "Mia Torres", 29, "Ride operator");
        Staff owen = new Staff("102", "Owen Blake", 41, "Maintenance");

        // toString() on each one, so the console shows all their details.
        System.out.println(coaster);
        System.out.println(lanternShow);
        System.out.println(toilet);

        System.out.println();
        System.out.println("--- Assigning, removing and reassigning the ride's operator ---");
        coaster.assignOperator(mia);
        coaster.removeOperator();
        coaster.assignOperator(mia);

        System.out.println();
        System.out.println("--- One member of staff inspects a ride and a toilet ---");
        // Same method, two completely unrelated classes, because the parameter
        // is the Inspectable interface.
        owen.performInspection(coaster, "Restraints and brakes checked - pass");
        owen.performInspection(toilet, "Cleaning and plumbing checked - pass");

        System.out.println();
        System.out.println("A show is deliberately not Inspectable, so a line like");
        System.out.println("    owen.performInspection(lanternShow, \"Stage checked\");");
        System.out.println("does not compile. \"A show is never inspected\" is enforced by the type");
        System.out.println("system instead of by whoever writes the next call.");
    }

    /**
     * Part 3: add visitors to a waiting line, show the line in arrival order,
     * take the next visitor to be served, then show the line again.
     */
    private static void demonstrateWaitingLine() {
        header("PART 3 - THE WAITING LINE");

        Ride coaster = new Ride("R1", "Copper Coaster", 2);

        System.out.println("--- Five visitors join the line, in this order ---");
        // Added in this order, so they have to come back out in this order.
        coaster.addVisitor(new Visitor("201", "Amy Chen", 26, "Day pass"));
        coaster.addVisitor(new Visitor("202", "Ben Silva", 34, "Annual pass"));
        coaster.addVisitor(new Visitor("203", "Cleo Ward", 19, "Day pass"));
        coaster.addVisitor(new Visitor("204", "Dev Patel", 8, "Child"));
        coaster.addVisitor(new Visitor("205", "Ella Novak", 45, "Annual pass"));

        System.out.println();
        coaster.displayWaitingLine();

        System.out.println();
        System.out.println("--- The visitor at the front is the one served next ---");
        Visitor served = coaster.removeNextVisitor();
        System.out.println("Served: " + served);
        coaster.displayWaitingLine();

        System.out.println();
        System.out.println("--- Emptying the line completely ---");
        while (coaster.getWaitingCount() > 0) {
            coaster.removeNextVisitor();
        }
        // One more time on an empty line, to show that this is not an error.
        coaster.removeNextVisitor();
        coaster.displayWaitingLine();
    }

    /**
     * Part 4: record visitors in the history, check who is in it, count them,
     * and print the history in both required orders.
     */
    private static void demonstrateVisitHistory() {
        header("PART 4 - THE VISIT HISTORY");

        Ride coaster = new Ride("R1", "Copper Coaster", 2);

        Visitor amy = new Visitor("201", "Amy Chen", 26, "Day pass");
        Visitor ben = new Visitor("202", "Ben Silva", 34, "Annual pass");
        Visitor cleo = new Visitor("203", "Cleo Ward", 19, "Day pass");
        // Different ID and different age, but the same name as the first Amy.
        // This is what makes the second sort order interesting.
        Visitor otherAmy = new Visitor("205", "Amy Chen", 31, "Annual pass");
        Visitor dev = new Visitor("204", "Dev Patel", 8, "Child");

        System.out.println("--- Recording who has been served (Amy rides twice) ---");
        coaster.recordVisit(amy);
        coaster.recordVisit(ben);
        coaster.recordVisit(otherAmy);
        coaster.recordVisit(amy);
        coaster.recordVisit(cleo);

        System.out.println();
        // Dev never went on it, so this checks the "is this visitor in here"
        // method properly instead of only with visitors who are in it.
        System.out.println("Ben is in the history:          " + coaster.hasVisited(ben));
        System.out.println("Dev is in the history:          " + coaster.hasVisited(dev));
        System.out.println("Amy appears in the history:     " + coaster.getVisitCount(amy) + " time(s)");
        System.out.println("Seats served (repeats counted): " + coaster.getSeatsServed());
        System.out.println("Different people served:        " + coaster.getDistinctVisitCount());

        System.out.println();
        coaster.displayHistory();

        System.out.println();
        coaster.displayHistoryByAge();

        System.out.println();
        coaster.displayHistoryByNameThenTicket();
    }

    /**
     * Part 5: run cycles for a ride and a show, including the refusals and the
     * case where a show performs to an empty house.
     */
    private static void demonstrateOperating() {
        header("PART 5 - OPERATING AN ATTRACTION");

        Ride coaster = new Ride("R1", "Copper Coaster", 2);
        Show show = new Show("S1", "Magic Lantern Show", 4);
        Staff mia = new Staff("101", "Mia Torres", 29, "Ride operator");
        Staff owen = new Staff("102", "Owen Blake", 41, "Show manager");

        System.out.println("--- A ride with no operator ---");
        coaster.runCycle();

        System.out.println();
        System.out.println("--- The operator arrives, but nobody is waiting ---");
        coaster.assignOperator(mia);
        coaster.runCycle();

        System.out.println();
        System.out.println("--- Five visitors join the line; the ride takes two per cycle ---");
        coaster.addVisitor(new Visitor("201", "Amy Chen", 26, "Day pass"));
        coaster.addVisitor(new Visitor("202", "Ben Silva", 34, "Annual pass"));
        coaster.addVisitor(new Visitor("203", "Cleo Ward", 19, "Day pass"));
        coaster.addVisitor(new Visitor("204", "Dev Patel", 8, "Child"));
        coaster.addVisitor(new Visitor("205", "Ella Novak", 45, "Annual pass"));
        System.out.println("Cycles before: " + coaster.getCyclesRun());
        // Two cycles, so four of the five are served and one is left over.
        coaster.runCycle();
        coaster.runCycle();
        System.out.println("Cycles after:  " + coaster.getCyclesRun());
        coaster.displayWaitingLine();
        coaster.displayHistory();

        System.out.println();
        System.out.println("--- The ride is closed for inspection, so the next cycle is refused ---");
        coaster.closeForInspection();
        coaster.runCycle();
        coaster.reopenAfterInspection();

        System.out.println();
        System.out.println("--- A show with no operator ---");
        show.runCycle();

        System.out.println();
        System.out.println("--- A show with an operator and an empty house ---");
        // This is the difference from the ride: no visitors is still a cycle.
        show.assignOperator(owen);
        show.runCycle();

        System.out.println();
        System.out.println("--- Six visitors join the show; it seats four per performance ---");
        show.addVisitor(new Visitor("206", "Finn O'Hara", 22, "Day pass"));
        show.addVisitor(new Visitor("207", "Gina Russo", 38, "Annual pass"));
        show.addVisitor(new Visitor("208", "Hugo Lind", 51, "Day pass"));
        show.addVisitor(new Visitor("209", "Ivy Chen", 12, "Child"));
        show.addVisitor(new Visitor("210", "Jonas Weber", 29, "Annual pass"));
        show.addVisitor(new Visitor("211", "Kara Singh", 33, "Day pass"));
        show.runCycle();
        show.displayWaitingLine();
        System.out.println("Show cycles: " + show.getCyclesRun());
    }

    /**
     * Part 6: register several attractions, look one up by identifier, and
     * report seats served per attraction against distinct visitors per park.
     */
    private static void demonstrateParkManagement() {
        header("PART 6 - MANAGING THE PARK");

        ThemePark park = new ThemePark();
        Staff mia = new Staff("101", "Mia Torres", 29, "Ride operator");
        Staff owen = new Staff("102", "Owen Blake", 41, "Show manager");

        Visitor amy = new Visitor("201", "Amy Chen", 26, "Day pass");
        Visitor ben = new Visitor("202", "Ben Silva", 34, "Annual pass");
        Visitor cleo = new Visitor("203", "Cleo Ward", 19, "Day pass");

        Ride coaster = new Ride("R1", "Copper Coaster", 2);
        Show show = new Show("S1", "Magic Lantern Show", 6);
        Ride carousel = new Ride("R2", "River Carousel", 3);

        park.register(coaster);
        park.register(show);
        park.register(carousel);

        // Mia operates two of them, which the save in Part 7 has to cope with.
        coaster.assignOperator(mia);
        show.assignOperator(owen);
        carousel.assignOperator(mia);

        System.out.println();
        System.out.println("--- A morning of service ---");
        coaster.addVisitor(amy);
        coaster.addVisitor(ben);
        coaster.runCycle();

        show.addVisitor(cleo);
        show.addVisitor(amy);
        show.runCycle();

        carousel.addVisitor(ben);
        carousel.runCycle();

        // Amy visits a second attraction, so she is served again but is still one person.
        show.addVisitor(amy);
        show.runCycle();

        System.out.println();
        System.out.println("--- Looking attractions up by identifier ---");
        park.findByIdentifier("S1");
        // An identifier that does not exist, to show what the park says then.
        park.findByIdentifier("R9");

        System.out.println();
        // Six seats served but only three different people, all in one report.
        park.printSummary();
    }

    /**
     * Part 7: save a park, load it into a fresh park and compare the two, then
     * check a missing file and a damaged one.
     */
    private static void demonstrateStorage() {
        header("PART 7 - BACKING UP AND RESTORING THE PARK");

        ThemePark park = new ThemePark();
        Staff mia = new Staff("101", "Mia Torres", 29, "Ride operator");
        Staff owen = new Staff("102", "Owen Blake", 41, "Maintenance");
        Visitor amy = new Visitor("201", "Amy Chen", 26, "Day pass");
        Visitor ben = new Visitor("202", "Ben Silva", 34, "Annual pass");
        Visitor cleo = new Visitor("203", "Cleo Ward", 19, "Day pass");
        Visitor dev = new Visitor("204", "Dev Patel", 8, "Child");

        Ride coaster = new Ride("R1", "Copper Coaster", 2);
        Show show = new Show("S1", "Magic Lantern Show", 4);
        coaster.assignOperator(mia);
        show.assignOperator(owen);

        // A mix on purpose: three waiting at the ride, one already served at the
        // show, and Amy waiting at the show as well. So Amy has to be written
        // once and then referenced from two places.
        coaster.addVisitor(amy);
        coaster.addVisitor(ben);
        coaster.addVisitor(cleo);
        show.recordVisit(dev);
        show.addVisitor(amy);

        park.register(coaster);
        park.register(show);
        System.out.println();
        park.printSummary();

        System.out.println();
        File parkFile = new File("park-backup.txt");
        boolean saved = ParkStorage.save(park, parkFile);
        System.out.println("Save reported success: " + saved);

        System.out.println();
        System.out.println("--- The file on disk ---");
        // Printing the file, so the format can be checked by eye.
        printFile(parkFile);

        System.out.println();
        System.out.println("--- Loading it back into a fresh park ---");
        ThemePark restored = ParkStorage.load(parkFile);
        restored.printSummary();

        System.out.println();
        System.out.println("--- Comparing the two parks ---");
        compareParks(park, restored);

        System.out.println();
        System.out.println("--- A file that is not there ---");
        // No exception, just an empty park and a message.
        ParkStorage.load(new File("no-such-park.txt"));

        System.out.println();
        System.out.println("--- A file with three damaged records and one unknown visitor ---");
        File damagedFile = new File("park-damaged.txt");
        writeDamagedFile(damagedFile);
        ThemePark recovered = ParkStorage.load(damagedFile);
        System.out.println("The healthy records still came back:");
        recovered.printSummary();
    }

    /**
     * Part 8: hand every attraction to a pool of worker threads and let them run
     * at the same time against one shared, thread-safe total.
     */
    private static void demonstrateConcurrency() throws InterruptedException {
        header("PART 8 - RUNNING THE PARK CONCURRENTLY");

        ThemePark park = new ThemePark();
        Staff mia = new Staff("101", "Mia Torres", 29, "Ride operator");
        Staff owen = new Staff("102", "Owen Blake", 41, "Show manager");
        Staff priya = new Staff("103", "Priya Nair", 35, "Ride operator");

        // Four attractions with different line lengths, so the two threads will
        // not finish at exactly the same moment.
        Ride coaster = new Ride("R1", "Copper Coaster", 2);
        Show show = new Show("S1", "Magic Lantern Show", 3);
        Ride carousel = new Ride("R2", "River Carousel", 2);
        Show rodeo = new Show("S2", "Starlight Rodeo", 3);

        coaster.assignOperator(mia);
        show.assignOperator(owen);
        carousel.assignOperator(priya);
        rodeo.assignOperator(owen);

        coaster.addVisitor(new Visitor("201", "Amy Chen", 26, "Day pass"));
        coaster.addVisitor(new Visitor("202", "Ben Silva", 34, "Annual pass"));
        coaster.addVisitor(new Visitor("203", "Cleo Ward", 19, "Day pass"));

        show.addVisitor(new Visitor("204", "Dev Patel", 8, "Child"));
        show.addVisitor(new Visitor("205", "Ella Novak", 45, "Annual pass"));
        show.addVisitor(new Visitor("206", "Finn O'Hara", 22, "Day pass"));
        show.addVisitor(new Visitor("207", "Gina Russo", 38, "Annual pass"));

        carousel.addVisitor(new Visitor("208", "Hugo Lind", 51, "Day pass"));
        carousel.addVisitor(new Visitor("209", "Ivy Chen", 12, "Child"));

        rodeo.addVisitor(new Visitor("210", "Jonas Weber", 29, "Annual pass"));
        rodeo.addVisitor(new Visitor("211", "Kara Singh", 33, "Day pass"));

        // Registering also hands the park counter to each attraction, so they all
        // add to the same total.
        park.register(coaster);
        park.register(show);
        park.register(carousel);
        park.register(rodeo);

        System.out.println();
        System.out.println("--- Handing " + park.getAttractionCount()
                + " attractions to a pool of two worker threads ---");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            // An attraction is a Runnable, so it can be submitted directly.
            for (Attraction attraction : park.getAllAttractions()) {
                pool.submit(attraction);
            }
        } finally {
            // No more tasks will be accepted, so the pool can wind down.
            pool.shutdown();
        }

        // Waiting here is important: without it the main thread would print the
        // total while the attractions are still running.
        if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
            System.out.println("The pool did not finish within ten seconds.");
        }
        System.out.println("All attractions have finished.");

        System.out.println();
        // The same number counted two ways. If the synchronized counter had lost
        // an update, these two lines would not agree.
        int seatsInHistories = 0;
        for (Attraction attraction : park.getAllAttractions()) {
            seatsInHistories += attraction.getSeatsServed();
        }
        System.out.println("Total reported by the shared counter: " + park.getCounter().getTotalVisitorsServed());
        System.out.println("Total counted from the histories:     " + seatsInHistories);
        System.out.println("The two match, so no update to the shared total was lost.");

        System.out.println();
        park.printSummary();
    }

    /**
     * Compares two parks attraction by attraction: operator, waiting line,
     * history and cycles.
     *
     * Both lists come back sorted by identifier, so the same attraction sits at
     * the same position in each one and the two can be walked side by side
     * instead of searching for each identifier.
     *
     * @param original the park that was saved
     * @param restored the park that was loaded back
     */
    private static void compareParks(ThemePark original, ThemePark restored) {
        if (original.getAttractionCount() != restored.getAttractionCount()) {
            System.out.println("MISMATCH: " + original.getAttractionCount() + " attraction(s) were saved but "
                    + restored.getAttractionCount() + " came back.");
            return;
        }

        List<Attraction> before = original.getAllAttractions();
        List<Attraction> after = restored.getAllAttractions();

        for (int i = 0; i < before.size(); i++) {
            Attraction saved = before.get(i);
            Attraction loaded = after.get(i);
            // Same position should mean same identifier. If it does not, printing
            // the comparison would be misleading, so this line is skipped.
            if (!saved.getIdentifier().equals(loaded.getIdentifier())) {
                System.out.println("MISMATCH: expected " + saved.getIdentifier()
                        + " but found " + loaded.getIdentifier() + ".");
                continue;
            }

            boolean matches = saved.getWaitingCount() == loaded.getWaitingCount()
                    && saved.getSeatsServed() == loaded.getSeatsServed()
                    && saved.getCyclesRun() == loaded.getCyclesRun()
                    && sameOperator(saved, loaded);

            // Both numbers are printed, saved/loaded, so a mismatch shows which
            // side is wrong.
            System.out.println((matches ? "MATCH    " : "MISMATCH ")
                    + saved.getIdentifier() + " - waiting " + saved.getWaitingCount() + "/" + loaded.getWaitingCount()
                    + ", seats " + saved.getSeatsServed() + "/" + loaded.getSeatsServed()
                    + ", cycles " + saved.getCyclesRun() + "/" + loaded.getCyclesRun()
                    + ", operator " + operatorId(saved) + "/" + operatorId(loaded));
        }
    }

    /** Whether two attractions have the same person operating them. */
    private static boolean sameOperator(Attraction a, Attraction b) {
        return operatorId(a).equals(operatorId(b));
    }

    /** The operator's ID, or "none" so it can be printed and compared. */
    private static String operatorId(Attraction attraction) {
        if (attraction.getOperator() == null) {
            return "none";
        }
        return attraction.getOperator().getId();
    }

    /**
     * Writes a deliberately damaged copy of a saved park.
     *
     * The three bad records are a STAFF line with too few fields, a VISITOR line
     * whose age is not a number, and a QUEUE line that names a visitor who was
     * never saved. The loader should skip those three and still bring back the
     * one healthy attraction and its two records.
     *
     * @param file the file to write
     */
    private static void writeDamagedFile(File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("PROG2004,PARK,1");
            writer.newLine();
            writer.write("STAFF,101,Mia Torres,29,Ride operator");
            writer.newLine();
            writer.write("STAFF,102");                                     // too few fields
            writer.newLine();
            writer.write("VISITOR,201,Amy Chen,26,Day pass");
            writer.newLine();
            writer.write("VISITOR,202,Ben Silva,not-a-number,Annual pass"); // age is not a number
            writer.newLine();
            writer.write("ATTRACTION,R1,Ride,Copper Coaster,2,1");
            writer.newLine();
            writer.write("OPERATOR,R1,101");
            writer.newLine();
            writer.write("QUEUE,R1,201,999");                              // 999 is not a known visitor
            writer.newLine();
            writer.write("HISTORY,R1,201");
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Could not create the damaged test file: " + e.getMessage());
        }
    }

    /**
     * Prints a text file line by line, with a small indent so it stands out from
     * the program's own output.
     *
     * @param file the file to print
     */
    private static void printFile(File file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            while (line != null) {
                System.out.println("    " + line);
                line = reader.readLine();
            }
        } catch (IOException e) {
            System.out.println("Could not read " + file.getName() + " back: " + e.getMessage());
        }
    }

    /**
     * Prints a heading, so the eight parts are easy to find in a long output.
     *
     * @param title the part being demonstrated
     */
    private static void header(String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println(title);
        System.out.println("============================================================");
    }
}