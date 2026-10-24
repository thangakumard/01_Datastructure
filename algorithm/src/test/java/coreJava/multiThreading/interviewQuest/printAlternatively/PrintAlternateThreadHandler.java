package coreJava.multiThreading.interviewQuest.printAlternatively;

public class PrintAlternateThreadHandler {

        public static void main(String[] args)
                throws InterruptedException {

            Printer printer = new Printer();

            Thread oddThread = new Thread(() -> {
                try {
                    printer.printOdd();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            Thread evenThread = new Thread(() -> {
                try {
                    printer.printEven();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            oddThread.start();
            evenThread.start();

            oddThread.join();
            evenThread.join();
        }
}
