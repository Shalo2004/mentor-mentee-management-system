package mms;

/** One mentee record. Stored as a single tab-separated line. */
public record Mentee(String regNo, String name, String mentor,
                     double marks, int attended, int totalClasses) {

    public Mentee {
        regNo = clean(regNo, "Register number");
        name = clean(name, "Name");
        mentor = clean(mentor, "Mentor");
        if (!(marks >= 0 && marks <= 100))
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        if (totalClasses < 0 || attended < 0 || attended > totalClasses)
            throw new IllegalArgumentException("Attended classes must be between 0 and total classes.");
    }

    private static String clean(String value, String field) {
        String v = value == null ? "" : value.replaceAll("[\\t\\r\\n]+", " ").strip();
        if (v.isEmpty()) throw new IllegalArgumentException(field + " is required.");
        return v;
    }

    public double attendancePercent() {
        return totalClasses == 0 ? 0 : 100.0 * attended / totalClasses;
    }

    String toLine() {
        return String.join("\t", regNo, name, mentor, String.valueOf(marks),
                String.valueOf(attended), String.valueOf(totalClasses));
    }

    static Mentee fromLine(String line) {
        String[] p = line.split("\t", -1);
        if (p.length != 6) throw new IllegalArgumentException("Expected 6 fields.");
        return new Mentee(p[0], p[1], p[2], Double.parseDouble(p[3]),
                Integer.parseInt(p[4]), Integer.parseInt(p[5]));
    }
}
