package kz.ektu.mwt.lab12.toleuzhanova.dina;

// сигнал, который можно подать только один раз
public class OneTimeSignal {
    private boolean signaled = false;
    private int waitingCount = 0;

    // подаёт сигнал; возвращает false, если сигнал уже был подан раньше
    public synchronized boolean signal() {
        if (signaled) {
            return false;
        }
        signaled = true;
        notifyAll();
        return true;
    }

    // ждёт сигнал; возвращает true, если потоку пришлось ждать
    public synchronized boolean await() throws InterruptedException {
        if (signaled) {
            return false;
        }
        waitingCount++;
        notifyAll(); // сообщает о новом ожидающем потоке
        try {
            while (!signaled) {
                wait();
            }
        } finally {
            waitingCount--;
        }
        return true;
    }

    // ждёт, пока сигнала будут ждать не меньше n потоков
    public synchronized void awaitWaiters(int n) throws InterruptedException {
        while (!signaled && waitingCount < n) {
            wait();
        }
    }

    public synchronized boolean isSignaled() {
        return signaled;
    }
}