package test;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class Worker extends Thread {
	private final ArrayBlockingQueue<Runnable> queue;
	private final AtomicBoolean running = new AtomicBoolean(true);

	public Worker(int capacity, int priority) {
		super();
		this.queue = new ArrayBlockingQueue<>(capacity);
		setPriority(priority);
	}

	/**
	 * מוסיף משימה לתור אם יש מקום
	 * @param task המשימה
	 * @return true אם הצליח, אחרת false
	 */
	public boolean add(Runnable task) {
		try {
			return queue.offer(task);
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * מפסיק את פעולת ה-worker
	 */
	public void close() {
		running.set(false);
		this.interrupt();
	}

	@Override
	public void run() {
		while (running.get()) {
			try {
				Runnable task = queue.take(); // מחכה אם ריק
				task.run(); // מריץ את המשימה
			} catch (InterruptedException e) {
				break; // יציאה מהלולאה אם נסגר
			}
		}
	}
}
