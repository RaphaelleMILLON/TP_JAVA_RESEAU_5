public class ThreadTest extends Thread {
    private int counter = 0;

    @Override
    public void run() {
        while (true) {
            System.out.println(getName() + ": " + counter++);
            try {
                sleep(100);   
            } catch (InterruptedException e) {
                return;       
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ThreadTest t1 = new ThreadTest();
        ThreadTest t2 = new ThreadTest();
        ThreadTest t3 = new ThreadTest();

        System.out.println("Before start: " + t1.getState());
        t1.start();
        t2.start();
        t3.start();
        System.out.println("After start: " + t1.getState());

        Thread.sleep(1000);

        t1.interrupt();
        System.out.println("After interrupt: " + t1.getState());
        t1.join();
        System.out.println("After join: " + t1.getState());

        t2.interrupt();
        t3.interrupt();
    }
}