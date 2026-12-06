package org.example.service;

import org.example.model.Book;

import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

/** Фондық ағын: дерекқорды үнемі тексеріп, таусылған кітаптарды табады. */
public class LowStockMonitor implements Runnable {
    private final BookService service;
    private final Consumer<List<Book>> onResult;
    private final Consumer<String> onError;
    private final long intervalMs;
    private volatile boolean running = true;

    public LowStockMonitor(BookService service, long intervalMs,
                           Consumer<List<Book>> onResult, Consumer<String> onError) {
        this.service = service;
        this.intervalMs = intervalMs;
        this.onResult = onResult;
        this.onError = onError;
    }

    @Override
    public void run() {
        while (running) {
            try {
                onResult.accept(service.findOutOfStock());
            } catch (SQLException e) {
                onError.accept("Тексеру қатесі: " + e.getMessage());
            }
            try {
                Thread.sleep(intervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void stop() {
        running = false;
    }
}
