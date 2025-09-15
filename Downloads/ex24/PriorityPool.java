package test;

public class PriorityPool {
	private final Worker[] workers;
	private final int numWorkers;

	public PriorityPool(int numWorkers, int capacity) {
		this.numWorkers = numWorkers;
		this.workers = new Worker[numWorkers];
		for (int i = 0; i < numWorkers; i++) {
			// עדיפות מתחילה מ-1
			// Worker constructor expects (capacity, priority)
			workers[i] = new Worker(capacity, i + 1);
			workers[i].start();
		}
	}

	// מנסה להוסיף משימה ל-worker עם העדיפות המתאימה, ואם לא מצליח יורד לעדיפויות נמוכות יותר
	// priority: 1-10 (1 הכי גבוהה)
	public int addTask(Runnable r, int priority) {
		// ממפה עדיפות ל-worker (עדיפות 1 -> worker[0], 2 -> worker[1] ...)
		int idx = priority - 1;
		   // ננסה קודם את ה-worker עם העדיפות הגבוהה (idx), ואם מלא נרד לעדיפויות נמוכות יותר (idx+1, idx+2...)
		   for (int i = idx; i < numWorkers; i++) {
			   if (workers[i].add(r)) {
				   return i + 1;
			   }
		   }
		   // אם לא הצלחנו, ננסה גם את כל ה-workers עם עדיפות גבוהה יותר (idx-1, idx-2...)
		   for (int i = idx - 1; i >= 0; i--) {
			   if (workers[i].add(r)) {
				   return i + 1;
			   }
		   }
		   return 0;
	}

	// סוגר את כל ה-workers
	public void stopAll() {
		for (Worker w : workers) {
			w.close();
		}
	}
}
