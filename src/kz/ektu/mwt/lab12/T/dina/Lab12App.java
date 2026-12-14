package kz.ektu.mwt.lab12.toleuzhanova.dina;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Lab12App {
    private static final int MIN_THREADS = 1;
    private static final int MAX_THREADS = 10;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== Лабораторная работа 12, вариант 1 =====");
            System.out.println("1. Задача 1. Одноразовый сигнал");
            System.out.println("2. Задача 2. Монитор доступа к ресурсу (не более 2 потоков)");
            System.out.println("0. Выход");
            System.out.print("Ваш выбор: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        runSignalDemo(readCount(scanner, MIN_THREADS));
                        break;
                    case "2":
                        runResourceDemo(readCount(scanner, 3));
                        break;
                    case "0":
                        running = false;
                        System.out.println("Работа завершена");
                        break;
                    default:
                        System.out.println("Ошибка: пункта \"" + choice + "\" нет в меню");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: количество потоков должно быть целым числом");
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (InterruptedException e) {
                System.out.println("Ошибка: главный поток был прерван");
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }

    private static int readCount(Scanner scanner, int min) {
        System.out.print("Введите количество потоков (" + min + "-" + MAX_THREADS + "): ");
        int count = Integer.parseInt(scanner.nextLine().trim());
        if (count < min || count > MAX_THREADS) {
            throw new IllegalArgumentException("количество потоков должно быть от " + min + " до " + MAX_THREADS);
        }
        return count;
    }

    // задача 1: потоки ждут сигнал, который подаётся один раз
    private static void runSignalDemo(int count) throws InterruptedException {
        OneTimeSignal signal = new OneTimeSignal();

        System.out.println("--- Сигнал ещё не подан ---");
        List<Thread> waiters = startWaiters(signal, count, "Ожидающий");
        signal.awaitWaiters(count);
        System.out.println("Сигнал ждут потоков: " + count);
        System.out.println("Первая подача сигнала: " + (signal.signal() ? "сигнал подан" : "сигнал уже был подан"));
        joinAll(waiters);

        System.out.println("--- Сигнал уже подан ---");
        System.out.println("Повторная подача сигнала: " + (signal.signal() ? "сигнал подан" : "сигнал уже был подан"));
        List<Thread> late = startWaiters(signal, count, "Опоздавший");
        joinAll(late);
        System.out.println("Все потоки завершены");
    }

    private static List<Thread> startWaiters(OneTimeSignal signal, int count, String prefix) {
        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            Thread thread = new Thread(() -> {
                String name = Thread.currentThread().getName();
                try {
                    boolean waited = signal.await();
                    System.out.println(name + ": " + (waited ? "дождался сигнала и продолжил работу"
                            : "сигнал уже был, продолжил работу без ожидания"));
                } catch (InterruptedException e) {
                    System.out.println(name + ": ожидание прервано");
                    Thread.currentThread().interrupt();
                }
            }, prefix + "-" + i);
            threads.add(thread);
            thread.start();
        }
        return threads;
    }

    // задача 2: к ресурсу обращаются count потоков, внутри одновременно не больше двух
    private static void runResourceDemo(int count) throws InterruptedException {
        LimitedResource resource = new LimitedResource(2);
        OneTimeSignal finishAllowed = new OneTimeSignal();
        List<Thread> workers = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            Thread thread = new Thread(() -> {
                String name = Thread.currentThread().getName();
                try {
                    resource.acquire(name);
                    try {
                        finishAllowed.await(); // поток занимает ресурс, пока главный поток не разрешит завершить
                    } finally {
                        resource.release(name);
                    }
                } catch (InterruptedException e) {
                    System.out.println(name + ": работа прервана");
                    Thread.currentThread().interrupt();
                }
            }, "Поток-" + i);
            workers.add(thread);
            thread.start();
        }

        resource.awaitFull(count - resource.getLimit());
        System.out.println("Состояние: внутри ресурса " + resource.getActive() + ", ждут " + resource.getWaiting());
        System.out.println("Главный поток разрешает завершить работу");
        finishAllowed.signal();
        joinAll(workers);

        System.out.println("Все " + count + " потоков завершили работу");
        System.out.println("Максимум потоков внутри ресурса одновременно: " + resource.getMaxActive());
    }

    private static void joinAll(List<Thread> threads) throws InterruptedException {
        for (Thread thread : threads) {
            thread.join();
        }
    }
}
