package kz.ektu.mwt.lab12.toleuzhanova.dina;

// ресурс, которым одновременно могут пользоваться не более limit потоков
public class LimitedResource {
    private final int limit;
    private int active = 0;
    private int waiting = 0;
    private int maxActive = 0;

    public LimitedResource(int limit) {
        this.limit = limit;
    }

    // поток входит в ресурс или ждёт, если места нет
    public synchronized void acquire(String name) throws InterruptedException {
        waiting++;
        notifyAll(); // сообщает об изменении состояния
        try {
            while (active == limit) {
                wait();
            }
        } finally {
            waiting--;
        }
        active++;
        maxActive = Math.max(maxActive, active);
        System.out.println(name + ": получил доступ к ресурсу (внутри: " + active + ")");
        notifyAll();
    }

    public synchronized void release(String name) {
        active--;
        System.out.println(name + ": освободил ресурс (внутри: " + active + ")");
        notifyAll(); // будит ожидающие потоки, место освободилось
    }

    // ждёт, пока ресурс будет занят полностью и ещё waitingCount потоков будут ждать
    public synchronized void awaitFull(int waitingCount) throws InterruptedException {
        while (active < limit || waiting < waitingCount) {
            wait();
        }
    }

    public synchronized int getActive() {
        return active;
    }

    public synchronized int getWaiting() {
        return waiting;
    }

    public synchronized int getMaxActive() {
        return maxActive;
    }

    public int getLimit() {
        return limit;
    }
}
