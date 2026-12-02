public class RunnableTest implements Runnable {
    private int counter = 0;

    @Override
    public void run() {
        while (true) {
            System.out.println(Thread.currentThread().getName() + ": " + counter++);
            try {
                Thread.sleep(100);  
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    public static void main(String[] args) {
        new Thread(new RunnableTest()).start();
        new Thread(new RunnableTest()).start();
    }
}