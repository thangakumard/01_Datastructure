package coreJava.multiThreading.interviewQuest.threadsafeRunningAvg;

import java.util.concurrent.locks.ReentrantLock;

public class ThreadsafeRunningAverage_reentrantLock_2 {

    int counter = 0;
    int totalResponseTime = 0;
    ReentrantLock lock = new ReentrantLock();

    public void addResponseTime(int restime){
        lock.lock();
        try{
            totalResponseTime += restime;
            counter++;
        } finally {
            lock.unlock();
        }
    }

    public double averageResponseTime(){
        return (double) totalResponseTime/counter;
    }
}
