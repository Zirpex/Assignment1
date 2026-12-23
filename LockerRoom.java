public class LockerRoom {
    private Locker[] lockers;
    private int count; // how many lockers are added

    public LockerRoom(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("the number of lockers must be positive");
        }
        lockers = new Locker[capacity];
        count = 0;
    }

    public void addLocker(int size) {
        if (count == lockers.length) {
            throw new IllegalStateException("the locker room is full");
        }
        lockers[count] = new Locker(count + 1, size);
        count++;
    }

    // Rules 2 and 3
    public Locker put(Student student) {
        if (findByName(student.getName()) != null) {
            throw new IllegalStateException(student.getName() + " already has a locker");
        }
        Locker best = null;
        for (int i = 0; i < count; i++) {
            Locker locker = lockers[i];
            boolean fits = locker.isFree() && locker.getSize() >= student.getBagSize();
            // strictly "<": for equal sizes the smaller number stays
            if (fits && (best == null || locker.getSize() < best.getSize())) {
                best = locker;
            }
        }
        if (best == null) {
            throw new IllegalStateException("no free locker for " + student.getName());
        }
        best.put(student);
        return best;
    }

    public Locker take(String name) {
        Locker locker = find(name);
        locker.take();
        return locker;
    }

    public Locker find(String name) {
        Locker locker = findByName(name);
        if (locker == null) {
            throw new IllegalStateException(name + " has no locker");
        }
        return locker;
    }

    private Locker findByName(String name) {
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree() && lockers[i].getOwner().getName().equals(name)) {
                return lockers[i];
            }
        }
        return null;
    }

    public String getStatus() {
        String text = "";
        for (int i = 0; i < count; i++) {
            text += describe(lockers[i]) + "\n";
        }
        return text;
    }

    public String getReport() {
        String text = "";
        int occupied = 0;
        int freeVolume = 0;
        int occupiedVolume = 0;
        int emptyVolume = 0;
        for (int i = 0; i < count; i++) {
            Locker locker = lockers[i];
            text += describe(locker);
            if (locker.isFree()) {
                freeVolume += locker.getSize();
            } else {
                occupied++;
                occupiedVolume += locker.getSize();
                emptyVolume += locker.getEmptySpace();
                text += ", empty " + locker.getEmptySpace() + " l";
            }
            text += "\n";
        }
        int bagVolume = occupiedVolume - emptyVolume;
        text += "Occupied lockers: " + occupied + " of " + count + "\n";
        text += "Free volume: " + freeVolume + " l\n";
        text += "Occupied volume: " + occupiedVolume + " l (bags " + bagVolume
                + " l, empty " + emptyVolume + " l)\n";
        return text;
    }

    private String describe(Locker locker) {
        String text = "Locker " + locker.getNumber() + " (" + locker.getSize() + " l): ";
        if (locker.isFree()) {
            return text + "free";
        }
        Student owner = locker.getOwner();
        return text + owner.getName() + ", bag " + owner.getBagSize() + " l";
    }
}
