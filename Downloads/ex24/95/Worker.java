package test;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ArrayBlockingQueue;

public class Worker extends Thread {
    private final ArrayBlockingQueue<Runnable> queue;
    private final int capacity;
    // מונה "מקומות תפוסים" שמייצג: במשימה + בתור
    private final AtomicInteger inUse = new AtomicInteger(0);
    private volatile boolean closed = false;

    public Worker(int capacity, int priority){
        this.capacity = capacity;
        this.queue = new ArrayBlockingQueue<>(capacity);
    this.setPriority(priority);   // עדיפות הת’רד
    }

    private void releaseSlot() {
        inUse.decrementAndGet(); // מקום מתפנה רק לאחר סיום המשימה
    }

    // מוסיף Runnable אם ורק אם לא עוברים קיבולת לוגית (כולל רצות)
    public boolean add(Runnable task){
        if (task == null) return false;
        // רזרבה מקום בצורה בטוחה ל־thread
        while (true) {
            int cur = inUse.get();
            if (cur >= capacity || closed) return false;
            if (inUse.compareAndSet(cur, cur + 1)) break;
        }
        try {
            // add של ArrayBlockingQueue זורק IllegalStateException אם מלא פיזית
            queue.add(task);
            return true;
        } catch (IllegalStateException ex) {
            // לא אמור לקרות אם המניין תקין, אבל נגלגל לאחור למקרה קיצון
            releaseSlot();
            return false;
        }
    }

    // הפסקה מיידית של ה-worker
    public void close(){
    closed = true;
    this.interrupt();
    }

    @Override
    public void run(){
        try {
            while (true) {
                if (closed && queue.isEmpty()) break;
                Runnable task;
                try {
                    task = queue.take(); // ממתין אם התור ריק
                } catch (InterruptedException ie) {
                    if (closed) break;
                    else continue;
                }
                try {
                    task.run();
                } catch (Throwable t) {
                    // לא מפיל את ה-thread
                } finally {
                    // מקום מתפנה רק כאן – אחרי שהמשימה הסתיימה
                    releaseSlot();
                }
            }
        } finally {
            // ניקוי אחרון אם נשארו פריטים בתור
            while (queue.poll() != null) {
                releaseSlot();
            }
        }
    }
}
