package test;

public class PriorityPool {
    private final Worker[] workers;

    public PriorityPool(int workerThreads, int capacity){
        if (workerThreads < 1) workerThreads = 1;
        workers = new Worker[workerThreads];
        for (int i = 0; i < workerThreads; i++) {
            int prio = i + 1; // בתא 0 עדיפות 1, בתא 1 עדיפות 2, ...
            workers[i] = new Worker(capacity, prio);
        }
    }

    // מחזיר את עדיפות ה-worker שקיבל את המשימה, או 0 אם אף אחד לא קיבל
    public int addTask(Runnable task, int priority){
        if (task == null) return 0;
        if (priority < 1) priority = 1;
        if (priority > workers.length) priority = workers.length;

        // נסה worker עם העדיפות המבוקשת, ואם מלא – ירד בעדיפויות נמוכות יותר
        for (int p = priority; p >= 1; p--) {
            Worker w = workers[p - 1];
            if (w.add(task)) return p;
        }
        return 0;
    }

    public void stopAll(){
        for (Worker w : workers) {
            if (w != null) w.close();
        }
    }
}
