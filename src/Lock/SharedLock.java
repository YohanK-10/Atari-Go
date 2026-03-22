package Lock;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class SharedLock {
    public static final ReentrantLock lock = new ReentrantLock();
    public static final Condition lockCondition = lock.newCondition();
    public static boolean flag = false;
    public static boolean boardFlag = false;
    private SharedLock(){

    }
}
