package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());

        for (int i = 0; i < inputs.size(); i++) {
            T input = inputs.get(i);
            try {
                R value = function.apply(input);
                results.add(TaskResult.success(i, value));
            } catch (Exception e) {
                results.add(TaskResult.failure(i, e));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {

        List<Callable<TaskResult<R>>> tasks = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            final int index = i;
            final T input = inputs.get(i);
            tasks.add(() -> {
                try {
                    R value = function.apply(input);
                    return TaskResult.success(index, value);
                } catch (Exception e) {
                    return TaskResult.failure(index, e);
                }
            });
        }

        List<Future<TaskResult<R>>> futures = new ArrayList<>(tasks.size());
        try {
            for (Callable<TaskResult<R>> task : tasks) {
                futures.add(executor.submit(task));
            }

            List<TaskResult<R>> results = new ArrayList<>(futures.size());
            for (Future<TaskResult<R>> future : futures) {
                try {
                    results.add(future.get());
                } catch (ExecutionException e) {
                    results.add(TaskResult.failure(-1, e.getCause()));
                }
            }
            return results;
        } catch (InterruptedException e) {
            for (Future<TaskResult<R>> future : futures) {
                future.cancel(true);
            }
            throw e;
        }
    }
}