import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedList;
import java.util.concurrent.atomic.AtomicInteger;

public class Temp {
    static int counter = 1;
    static volatile boolean lock = true;

    static class T1 implements Runnable{
        @Override
        public void run() {
            while (counter <= 10) {
                while (!lock){
                    Thread.onSpinWait();
                }
                if (counter % 2 == 1) {
                    System.out.println("Count: " + (counter++) + " from thread: " + Thread.currentThread().getName());
                    lock = false;
                }
            }
        }
    }

    static class T2 implements Runnable{
        @Override
        public void run() {
            while (counter <= 10) {
                while (lock) {
                    Thread.onSpinWait();
                }
                if (counter % 2 == 0) {
                    System.out.println("Count: " + (counter++) + " from thread: " + Thread.currentThread().getName());
                    lock = true;
                }
            }
        }
    }

    public static void main(String[] args) {
        T1 t1 = new T1();
        T2 t2 = new T2();

        Thread thread1 = new Thread(t1);
        Thread thread2 = new Thread(t2);

        thread1.start();
        thread2.start();
    }
}
