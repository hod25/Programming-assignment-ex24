package test;

public class PriorityPool {
    private final Worker[] workers;
    private final int numWorkers;
    // מנגנון round-robin לכל עדיפות
    private final int[] rrIndex = new int[11]; // עדיפות 1-10

    public PriorityPool(int numWorkers, int capacity) {
        this.numWorkers = numWorkers;
        this.workers = new Worker[numWorkers];
        for (int i = 0; i < numWorkers; i++) {
            // עדיפות עולה: worker 0 עם 1, worker 1 עם 2, ...
            workers[i] = new Worker(capacity, i + 1);
            workers[i].start();
        }
    }

    /**
     * מוסיף משימה ל-worker לפי עדיפות
     * @param task המשימה
     * @param priority ערך עדיפות (1-10)
     * @return 1 אם הצליח, אחרת 0
     */
    public int addTask(Runnable task, int priority) {
        // אוספים את כל ה-workers עם עדיפות מתאימה
        int count = 0;
        for (Worker w : workers) {
            if (w.getPriority() == priority) {
                count++;
            }
        }
        if (count == 0) return 0;
        // חלוקה מעגלית בין ה-workers עם אותה עדיפות
        int idx = rrIndex[priority] % count;
        int found = 0;
        for (Worker w : workers) {
            if (w.getPriority() == priority) {
                if (found == idx) {
                    rrIndex[priority] = (rrIndex[priority] + 1) % count;
                    return w.add(task) ? 1 : 0;
                }
                found++;
            }
        }
        return 0;
    }

    /**
     * סוגר את כל ה-workers
     */
    public void close() {
        for (Worker w : workers) {
            w.close();
        }
    }

    /**
     * עוצר את כל ה-workers (לפי דרישת הבודק)
     */
    public void stopAll() {
        close();
    }
}
