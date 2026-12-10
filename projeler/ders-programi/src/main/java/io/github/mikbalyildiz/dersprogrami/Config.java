package io.github.mikbalyildiz.dersprogrami;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Immutable description of a school week: the grid size, the teachers with
 * the slots they cannot teach in, and the lessons every class must receive.
 *
 * <p>A slot is addressed by a single integer {@code day * periodsPerDay + period},
 * both parts zero based. This keeps the solver's bookkeeping in flat arrays.
 *
 * @param days           day names in display order
 * @param periodsPerDay  number of lesson periods on each day
 * @param maxConsecutive upper bound for back-to-back hours of the same lesson
 *                       in one class on one day
 * @param unavailable    teacher name to the set of slots that teacher is busy
 * @param classes        classes in display order
 */
public record Config(List<String> days,
                     int periodsPerDay,
                     int maxConsecutive,
                     Map<String, Set<Integer>> unavailable,
                     List<SchoolClass> classes) {

    public Config {
        days = List.copyOf(days);
        unavailable = Map.copyOf(unavailable);
        classes = List.copyOf(classes);
    }

    /** A lesson taught to one class by one teacher a fixed number of hours a week. */
    public record Lesson(String name, String teacher, int hours) {
    }

    /** A class (group of students) and the lessons on its curriculum. */
    public record SchoolClass(String name, List<Lesson> lessons) {
        public SchoolClass {
            lessons = List.copyOf(lessons);
        }
    }

    public int slotCount() {
        return days.size() * periodsPerDay;
    }

    public int slot(int day, int period) {
        return day * periodsPerDay + period;
    }

    /** Teachers sorted by name; every teacher referenced by a lesson is declared. */
    public List<String> teachers() {
        return unavailable.keySet().stream().sorted().toList();
    }

    /** Human readable form of a slot, e.g. {@code Sali-3}. */
    public String describe(int slot) {
        return days.get(slot / periodsPerDay) + "-" + (slot % periodsPerDay + 1);
    }
}
