package coreJava.multiThreading.interviewQuest.printAlternatively;

class Printer {

    private int number = 1;
    private final int max = 10;

    public synchronized void printOdd() throws InterruptedException {

        while (number <= max) {
            // Wait if it's not odd's turn
            while (number % 2 == 0 && number <= max) {
                wait();
            }
            if (number > max) {
                notifyAll();
                return;
            }
            System.out.println("Odd Thread: " + number);
            number++;
            // Wake up the other thread
            notifyAll();
        }
    }

    public synchronized void printEven() throws InterruptedException {

        while (number <= max) {
            // Wait if it's not even's turn
            while (number % 2 != 0 && number <= max) {
                wait();
            }
            if (number > max) {
                notifyAll();
                return;
            }
            System.out.println("Even Thread: " + number);
            number++;
            // Wake up the other thread
            notifyAll();
        }
    }
}
