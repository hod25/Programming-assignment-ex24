package test;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Worker extends Thread {
	private final int capacity;
	private final int priority;
	private final ArrayBlockingQueue<Runnable> queue;
	private final AtomicInteger runningTasks = new AtomicInteger(0);
	private volatile boolean running = true;

	// constructor signature: (capacity, priority) to match test usage
	public Worker(int capacity, int priority) {
		this.capacity = capacity;
		this.priority = priority;
		this.queue = new ArrayBlockingQueue<>(capacity);
		setPriority(priority);
	}

	// Attempts to add a task to the queue if not exceeding capacity
	public boolean add(Runnable r) {
		   synchronized (this) {
			   if (!running) return false;
			   if (queue.size() + runningTasks.get() >= capacity) {
				   return false;
			   }
			   return queue.offer(r);
		   }
	}

	// Main thread loop: take and run tasks
	@Override
	public void run() {
		try {
			while (running) {
				Runnable r;
				try {
					r = queue.take();
				} catch (InterruptedException e) {
					break;
				}
				runningTasks.incrementAndGet();
				try {
					r.run();
				} catch (Throwable t) {
					// ignore task exceptions
				} finally {
					runningTasks.decrementAndGet();
				}
			}
		} finally {
			// Drain queue if closing
			queue.clear();
		}
	}

	// Immediately stop the worker
	   public void close() {
		   running = false;
		   this.interrupt();
		   try {
			   this.join();
		   } catch (InterruptedException e) {
			   Thread.currentThread().interrupt();
		   }
	   }
}
