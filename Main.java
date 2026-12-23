import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        LockerRoom room = readRoom(scanner);
        if (room == null) {
            return; // the input ended
        }
        System.out.print(room.getStatus());

        while (scanner.hasNextLine()) {
            String[] words = scanner.nextLine().trim().split("\\s+");
            String command = words[0];
            if (command.equals("exit")) {
                break;
            }
            try {
                if (command.equals("put") && words.length == 3) {
                    put(room, words[1], parseNumber(words[2]));
                } else if (command.equals("take") && words.length == 2) {
                    take(room, words[1]);
                } else if (command.equals("where") && words.length == 2) {
                    Locker locker = room.find(words[1]);
                    System.out.println(words[1] + ": locker " + locker.getNumber());
                } else if (command.equals("status") && words.length == 1) {
                    System.out.print(room.getStatus());
                } else if (command.equals("report") && words.length == 1) {
                    System.out.print(room.getReport());
                } else if (command.equals("day") && words.length == 2) {
                    runDay(words[1]);
                } else {
                    System.out.println("Error: unknown command");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // Reads the number of lockers and their sizes until they are correct
    private static LockerRoom readRoom(Scanner scanner) {
        while (scanner.hasNextLine()) {
            try {
                int n = parseNumber(scanner.nextLine().trim());
                if (n < 1) {
                    throw new IllegalArgumentException("the number of lockers must be positive");
                }
                if (!scanner.hasNextLine()) {
                    return null;
                }
                String[] sizes = scanner.nextLine().trim().split("\\s+");
                if (sizes.length != n) {
                    throw new IllegalArgumentException("expected " + n + " sizes");
                }
                LockerRoom room = new LockerRoom(n);
                for (int i = 0; i < n; i++) {
                    room.addLocker(parseNumber(sizes[i]));
                }
                return room;
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        return null;
    }

    private static int parseNumber(String word) {
        try {
            return Integer.parseInt(word);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + word + "' is not a number");
        }
    }

    private static void put(LockerRoom room, String name, int bagSize) {
        Locker locker = room.put(new Student(name, bagSize));
        System.out.println(name + " -> locker " + locker.getNumber()
                + " (" + locker.getSize() + " l)");
    }

    private static void take(LockerRoom room, String name) {
        Locker locker = room.take(name);
        System.out.println(name + " took the bag from locker " + locker.getNumber());
    }

    // Task 4: each digit d of the barcode is a bag of (d + 1) * 5 liters
    private static void runDay(String barcode) {
        if (!barcode.matches("[0-9]{6}")) {
            throw new IllegalArgumentException("a barcode must have 6 digits");
        }
        LockerRoom room = new LockerRoom(6);
        int[] sizes = {10, 20, 20, 30, 50, 80};
        for (int i = 0; i < sizes.length; i++) {
            room.addLocker(sizes[i]);
        }
        for (int i = 0; i < 6; i++) {
            int digit = barcode.charAt(i) - '0';
            tryPut(room, "S" + (i + 1), (digit + 1) * 5);
        }
        tryTake(room, "S2");
        tryTake(room, "S5");
        tryPut(room, "S7", 40);
        tryPut(room, "S8", 15);
        System.out.print(room.getReport());
    }

    // A refused student must not stop the day, so the error is caught here
    private static void tryPut(LockerRoom room, String name, int bagSize) {
        try {
            put(room, name, bagSize);
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void tryTake(LockerRoom room, String name) {
        try {
            take(room, name);
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
