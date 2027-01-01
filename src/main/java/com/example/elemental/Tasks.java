package com.example.elemental;

import java.util.ArrayList;
import java.util.List;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Отложенные действия на сервере */
public class Tasks {
    private record Task(int at, Runnable action) {}

    private static final List<Task> TASKS = new ArrayList<>();
    private static int now;

    public static void later(int delay, Runnable action) {
        TASKS.add(new Task(now + delay, action));
    }

    public static void onTick(ServerTickEvent.Post event) {
        now++;
        List<Task> due = new ArrayList<>();
        for (Task task : TASKS) if (task.at() <= now) due.add(task);
        TASKS.removeAll(due);
        due.forEach(task -> task.action().run());
    }

    public static void onStop(ServerStoppedEvent event) {
        TASKS.clear();
    }
}
