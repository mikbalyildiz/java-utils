package io.github.mikbalyildiz.dersprogrami;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Backtracking timetable solver.
 *
 * <p>Each step places a single hour of one lesson. The lesson chosen is the
 * most constrained one: the lesson with the fewest legal slots left relative
 * to the hours it still needs. A lesson whose legal slots fall below its
 * remaining hours prunes the branch at once.
 *
 * <p>Hours of the same lesson are interchangeable, so trying them in every
 * order would explore the same schedule many times. To avoid that, the slots
 * of one lesson are always filled in increasing rank, where the rank comes
 * from a random permutation of the week. The permutation is what makes
 * different seeds produce different, but reproducible, timetables.
 */
public final class Solver {

    /** Default limit on search steps before the solver gives up. */
    public static final long DEFAULT_STEP_LIMIT = 5_000_000L;

    private final Config config;
    private final long stepLimit;

    // Flattened lessons: index -> owning class, teacher index, lesson itself.
    private final List<Config.Lesson> lessons = new ArrayList<>();
    private final List<Integer> lessonClass = new ArrayList<>();
    private int[] lessonTeacher;

    private int[] slotAtRank;
    private int[] remaining;
    private int[] lastRank;
    private int[][] classGrid;       // class -> slot -> lesson index or -1
    private boolean[][] teacherBusy; // teacher -> slot -> taken or unavailable
    private long steps;

    public Solver(Config config) {
        this(config, DEFAULT_STEP_LIMIT);
    }

    public Solver(Config config, long stepLimit) {
        this.config = config;
        this.stepLimit = stepLimit;
    }

    /**
     * Builds a timetable.
     *
     * @param seed seed for the slot permutation; equal seeds give equal results
     * @throws UnsolvableException if the constraints cannot all be met, or the
     *                             search exceeded its step limit
     */
    public Timetable solve(long seed) throws UnsolvableException {
        int slots = config.slotCount();
        List<String> teachers = config.teachers();
        Map<String, Integer> teacherIndex = new HashMap<>();
        for (int t = 0; t < teachers.size(); t++) {
            teacherIndex.put(teachers.get(t), t);
        }

        lessons.clear();
        lessonClass.clear();
        for (int c = 0; c < config.classes().size(); c++) {
            for (Config.Lesson lesson : config.classes().get(c).lessons()) {
                lessons.add(lesson);
                lessonClass.add(c);
            }
        }
        int n = lessons.size();
        lessonTeacher = new int[n];
        remaining = new int[n];
        lastRank = new int[n];
        for (int l = 0; l < n; l++) {
            lessonTeacher[l] = teacherIndex.get(lessons.get(l).teacher());
            remaining[l] = lessons.get(l).hours();
            lastRank[l] = -1;
        }

        teacherBusy = new boolean[teachers.size()][slots];
        for (int t = 0; t < teachers.size(); t++) {
            for (int s : config.unavailable().get(teachers.get(t))) {
                teacherBusy[t][s] = true;
            }
        }
        classGrid = new int[config.classes().size()][slots];
        for (int[] row : classGrid) {
            java.util.Arrays.fill(row, -1);
        }

        checkCapacity(teachers);

        slotAtRank = new int[slots];
        for (int s = 0; s < slots; s++) {
            slotAtRank[s] = s;
        }
        Random random = new Random(seed);
        for (int i = slots - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int tmp = slotAtRank[i];
            slotAtRank[i] = slotAtRank[j];
            slotAtRank[j] = tmp;
        }

        steps = 0;
        if (!search()) {
            throw new UnsolvableException("no timetable satisfies all constraints");
        }

        Config.Lesson[][] grid = new Config.Lesson[classGrid.length][slots];
        for (int c = 0; c < classGrid.length; c++) {
            for (int s = 0; s < slots; s++) {
                grid[c][s] = classGrid[c][s] < 0 ? null : lessons.get(classGrid[c][s]);
            }
        }
        return new Timetable(config, grid);
    }

    /** Cheap counting arguments that rule out hopeless inputs before searching. */
    private void checkCapacity(List<String> teachers) throws UnsolvableException {
        int slots = config.slotCount();
        for (Config.SchoolClass sc : config.classes()) {
            int hours = sc.lessons().stream().mapToInt(Config.Lesson::hours).sum();
            if (hours > slots) {
                throw new UnsolvableException(String.format(
                        "class %s needs %d hours but the week has only %d slots", sc.name(), hours, slots));
            }
        }
        for (int t = 0; t < teachers.size(); t++) {
            int hours = 0;
            for (int l = 0; l < lessons.size(); l++) {
                if (lessonTeacher[l] == t) {
                    hours += lessons.get(l).hours();
                }
            }
            int free = slots - config.unavailable().get(teachers.get(t)).size();
            if (hours > free) {
                throw new UnsolvableException(String.format(
                        "teacher %s must teach %d hours but is available for only %d", teachers.get(t), hours, free));
            }
        }
    }

    private boolean search() throws UnsolvableException {
        if (++steps > stepLimit) {
            throw new UnsolvableException("search gave up after " + stepLimit + " steps");
        }

        // Pick the lesson with the least slack between legal slots and needed hours.
        int best = -1;
        int bestSlack = Integer.MAX_VALUE;
        for (int l = 0; l < lessons.size(); l++) {
            if (remaining[l] == 0) {
                continue;
            }
            int legal = 0;
            for (int r = lastRank[l] + 1; r < slotAtRank.length; r++) {
                if (canPlace(l, slotAtRank[r])) {
                    legal++;
                }
            }
            int slack = legal - remaining[l];
            if (slack < 0) {
                return false;
            }
            if (slack < bestSlack) {
                bestSlack = slack;
                best = l;
            }
        }
        if (best < 0) {
            return true; // every hour has been placed
        }

        int c = lessonClass.get(best);
        int t = lessonTeacher[best];
        int previousRank = lastRank[best];
        for (int r = previousRank + 1; r < slotAtRank.length; r++) {
            int s = slotAtRank[r];
            if (!canPlace(best, s)) {
                continue;
            }
            classGrid[c][s] = best;
            teacherBusy[t][s] = true;
            remaining[best]--;
            lastRank[best] = r;

            if (search()) {
                return true;
            }

            classGrid[c][s] = -1;
            teacherBusy[t][s] = false;
            remaining[best]++;
            lastRank[best] = previousRank;
        }
        return false;
    }

    private boolean canPlace(int l, int slot) {
        int c = lessonClass.get(l);
        if (classGrid[c][slot] >= 0 || teacherBusy[lessonTeacher[l]][slot]) {
            return false;
        }
        // Count the run of this lesson that the new hour would join on its day.
        int periods = config.periodsPerDay();
        int dayStart = slot - slot % periods;
        int run = 1;
        for (int s = slot - 1; s >= dayStart && classGrid[c][s] == l; s--) {
            run++;
        }
        for (int s = slot + 1; s < dayStart + periods && classGrid[c][s] == l; s++) {
            run++;
        }
        return run <= config.maxConsecutive();
    }
}
