import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves the park to a text file and builds it again from that file.
 *
 * Why one file and not one file per attraction: the park is one connected set of
 * objects. The same visitor can be waiting at one attraction and already served
 * at another, and the same staff member can operate two attractions. Writing
 * everything into one file means the snapshot is either complete or obviously
 * broken, instead of half a park spread over several files with no idea which
 * pieces belong to the same run. The price is that one damaged line sits
 * next to good ones, so loading reports the bad line and carries on with the
 * rest rather than throwing the whole file away.
 *
 * The format is one record per line, fields separated by commas, and the first
 * field says what kind of record it is. The order of the lines on disk follows
 * the dependencies, so a record never points at something that has not been
 * written yet:
 *
 * <pre>
 * PROG2004,PARK,1
 * STAFF,101,Mia Torres,29,Ride operator
 * VISITOR,201,Amy Chen,26,Day pass
 * ATTRACTION,R1,Ride,Copper Coaster,2,3
 * OPERATOR,R1,101
 * QUEUE,R1,201,202
 * HISTORY,R1,201
 * </pre>
 *
 * Names, roles and ticket types are assumed to contain no comma, which is true
 * for every value this program creates. An empty field at the end of a QUEUE or
 * HISTORY line simply means nobody.
 */
public class ParkStorage {

    /** Header written as the first line, so it is easy to see which file this is. */
    private static final String HEADER = "PROG2004,PARK,1";

    /**
     * Nothing to construct. The class is used as save(...) and load(...), so the
     * format lives in exactly one place and no object has to be created for it.
     */
    private ParkStorage() {
    }

    /**
     * Writes the park to a file: its attractions, who operates them, the visitors
     * still waiting, and the visitors already served.
     *
     * @param park the park to save
     * @param file the file to write
     * @return true when the whole park was written
     */
    public static boolean save(ThemePark park, File file) {
        if (park == null || file == null) {
            System.out.println("[SAVE] Nothing to save: the park or the file was missing.");
            return false;
        }

        // try-with-resources closes the writer on every way out of this block,
        // including an exception halfway through, so the file is never left open.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(HEADER);
            writer.newLine();

            // Staff first, then visitors. Everything written after this only
            // refers to them by ID, so they have to exist before they are named.
            for (Staff staff : park.getOperators().values()) {
                writer.write("STAFF," + staff.getId() + "," + staff.getName() + ","
                        + staff.getAge() + "," + staff.getRole());
                writer.newLine();
            }
            for (Visitor visitor : park.getKnownVisitors().values()) {
                writer.write("VISITOR," + visitor.getId() + "," + visitor.getName() + ","
                        + visitor.getAge() + "," + visitor.getTicketType());
                writer.newLine();
            }

            List<Attraction> attractions = park.getAllAttractions();
            for (Attraction attraction : attractions) {
                writer.write("ATTRACTION," + attraction.getIdentifier() + "," + attraction.getKind()
                        + "," + attraction.getName() + "," + attraction.getSeatsPerCycle()
                        + "," + attraction.getCyclesRun());
                writer.newLine();
            }
            // One loop per record type, so each block reads like the section of
            // the file it produces.
            for (Attraction attraction : attractions) {
                if (attraction.getOperator() != null) {
                    writer.write("OPERATOR," + attraction.getIdentifier() + ","
                            + attraction.getOperator().getId());
                    writer.newLine();
                }
            }
            for (Attraction attraction : attractions) {
                writer.write("QUEUE," + attraction.getIdentifier() + ","
                        + joinVisitorIds(attraction.getWaitingVisitors()));
                writer.newLine();
            }
            for (Attraction attraction : attractions) {
                writer.write("HISTORY," + attraction.getIdentifier() + ","
                        + joinVisitorIds(attraction.getVisitHistory()));
                writer.newLine();
            }
        } catch (IOException e) {
            // Only the file name is printed, not the full path: the console
            // encoding on this machine turns long paths into noise.
            System.out.println("[SAVE] Could not write " + file.getName() + ": " + e.getMessage());
            return false;
        }

        System.out.println("[SAVE] " + park.getAttractionCount() + " attraction(s) and "
                + park.getKnownVisitors().size() + " visitor(s) written to " + file.getName());
        return true;
    }

    /**
     * Builds a park from a file.
     *
     * A file that is missing or cannot be read gives an empty park instead of an
     * exception, and a damaged line is reported and skipped so the rest of the
     * park still comes back.
     *
     * @param file the file to read
     * @return the restored park, empty if nothing could be read
     */
    public static ThemePark load(File file) {
        ThemePark park = new ThemePark();

        // Three checks before anything is opened, so each failure gets its own
        // clear message instead of one generic IOException.
        if (file == null) {
            System.out.println("[LOAD] No file was supplied; starting with an empty park.");
            return park;
        }
        if (!file.exists()) {
            System.out.println("[LOAD] " + file.getName() + " does not exist; starting with an empty park.");
            return park;
        }
        if (!file.isFile() || !file.canRead()) {
            System.out.println("[LOAD] " + file.getName() + " cannot be read; starting with an empty park.");
            return park;
        }

        // The whole file is read into memory first. Two passes are needed
        // anyway, and doing it this way means the file is open for as short a
        // time as possible.
        List<String> lines = new ArrayList<String>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            while (line != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
                line = reader.readLine();
            }
        } catch (IOException e) {
            System.out.println("[LOAD] Could not read " + file.getName() + ": " + e.getMessage());
            return park;
        }

        Map<String, Staff> staff = new HashMap<String, Staff>();
        Map<String, Visitor> visitors = new HashMap<String, Visitor>();
        Map<String, Attraction> attractions = new HashMap<String, Attraction>();
        int skipped = 0;

        // First pass: only the objects that the other records refer to.
        int lineNumber = 0;
        for (String line : lines) {
            lineNumber++;
            // -1 keeps empty fields at the end, so a QUEUE line with nobody in
            // it is not read as a broken line.
            String[] fields = line.split(",", -1);
            String tag = fields[0].trim();
            try {
                if (tag.equals("PROG2004")) {
                    continue; // the header carries no data
                } else if (tag.equals("STAFF")) {
                    requireFields(fields, 5, tag);
                    Staff member = new Staff(fields[1], fields[2],
                            Integer.parseInt(fields[3].trim()), fields[4]);
                    staff.put(member.getId(), member);
                } else if (tag.equals("VISITOR")) {
                    requireFields(fields, 5, tag);
                    Visitor visitor = new Visitor(fields[1], fields[2],
                            Integer.parseInt(fields[3].trim()), fields[4]);
                    visitors.put(visitor.getId(), visitor);
                } else if (tag.equals("ATTRACTION")) {
                    requireFields(fields, 6, tag);
                    String identifier = fields[1].trim();
                    String kind = fields[2].trim();
                    Attraction attraction;
                    // Only the two kinds the park actually has. Anything else in
                    // the file is treated as a bad line and skipped.
                    if (kind.equals("Ride")) {
                        attraction = new Ride(identifier, fields[3], Integer.parseInt(fields[4].trim()));
                    } else if (kind.equals("Show")) {
                        attraction = new Show(identifier, fields[3], Integer.parseInt(fields[4].trim()));
                    } else {
                        throw new IllegalArgumentException("unknown attraction kind: " + kind);
                    }
                    attraction.restoreCyclesRun(Integer.parseInt(fields[5].trim()));
                    park.register(attraction);
                    attractions.put(attraction.getIdentifier(), attraction);
                } else if (!isReferenceRecord(tag)) {
                    throw new IllegalArgumentException("unknown record type: " + tag);
                }
                // OPERATOR, QUEUE and HISTORY name records that may be further
                // down the file, so the second pass handles them.
            } catch (RuntimeException e) {
                // One bad line, one message, then carry on with the next line.
                skipped++;
                System.out.println("[LOAD] line " + lineNumber + " skipped - " + e.getMessage());
            }
        }

        // Second pass: the references between those objects, now that every
        // attraction, staff member and visitor they name has been read.
        for (int i = 0; i < lines.size(); i++) {
            String[] fields = lines.get(i).split(",", -1);
            String tag = fields[0].trim();
            if (!isReferenceRecord(tag)) {
                continue;
            }
            int number = i + 1;
            try {
                requireFields(fields, 3, tag);
                String identifier = fields[1].trim();
                Attraction attraction = attractions.get(identifier);
                if (attraction == null) {
                    throw new IllegalArgumentException("no attraction with identifier " + identifier);
                }

                if (tag.equals("OPERATOR")) {
                    Staff operator = staff.get(fields[2].trim());
                    if (operator == null) {
                        throw new IllegalArgumentException("no staff member with ID " + fields[2]);
                    }
                    attraction.assignOperator(operator);
                } else {
                    // QUEUE and HISTORY lines list visitor IDs after the attraction ID.
                    for (int j = 2; j < fields.length; j++) {
                        String visitorId = fields[j].trim();
                        if (visitorId.isEmpty()) {
                            continue; // a trailing empty field simply means nobody
                        }
                        Visitor visitor = visitors.get(visitorId);
                        if (visitor == null) {
                            // Only this one visitor is dropped, not the line, so
                            // the rest of the queue still comes back.
                            skipped++;
                            System.out.println("[LOAD] line " + number + ": unknown visitor "
                                    + visitorId + " skipped.");
                            continue;
                        }
                        if (tag.equals("QUEUE")) {
                            attraction.addVisitor(visitor);
                        } else {
                            attraction.recordVisit(visitor);
                        }
                    }
                }
            } catch (RuntimeException e) {
                skipped++;
                System.out.println("[LOAD] line " + number + " skipped - " + e.getMessage());
            }
        }

        // Waiting plus served, so the number can be compared with what the park
        // printed before it was saved.
        int restoredVisitors = 0;
        for (Attraction attraction : park.getAllAttractions()) {
            restoredVisitors += attraction.getWaitingCount() + attraction.getSeatsServed();
        }
        System.out.println("[LOAD] restored " + park.getAttractionCount() + " attraction(s), "
                + restoredVisitors + " visitor record(s); " + skipped + " bad record(s) skipped.");
        return park;
    }

    /**
     * Joins visitor IDs with commas for a QUEUE or HISTORY line.
     *
     * @param visitors the visitors to write after the attraction ID
     * @return the IDs, or an empty string when there are none
     */
    private static String joinVisitorIds(List<Visitor> visitors) {
        String joined = "";
        for (Visitor visitor : visitors) {
            if (!joined.isEmpty()) {
                joined = joined + ",";
            }
            joined = joined + visitor.getId();
        }
        return joined;
    }

    /**
     * Whether a record only refers to other records.
     * OPERATOR, QUEUE and HISTORY all point at something that has to be created
     * first, which is why the loading is done in two passes.
     *
     * @param tag the first field of a record
     * @return true for OPERATOR, QUEUE and HISTORY
     */
    private static boolean isReferenceRecord(String tag) {
        return tag.equals("OPERATOR") || tag.equals("QUEUE") || tag.equals("HISTORY");
    }

    /**
     * Checks that a record has at least the fields its kind needs.
     *
     * @param fields   the fields of the line
     * @param expected how many are required
     * @param tag      the record type, used in the message
     * @throws IllegalArgumentException if the record is too short
     */
    private static void requireFields(String[] fields, int expected, String tag) {
        if (fields.length < expected) {
            throw new IllegalArgumentException(
                    "a " + tag + " record needs " + expected + " fields but has " + fields.length);
        }
    }
}