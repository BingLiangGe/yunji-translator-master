package com.cloud.api.test.mq;

import jodd.util.concurrent.ThreadFactoryBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * @author monster
 */
public class Test {
    private static List<String> list = new ArrayList<>();
    static ThreadPoolExecutor executorService = null;
    static {
        int availableThreads = Runtime.getRuntime().availableProcessors();
        executorService = new ThreadPoolExecutor(availableThreads, availableThreads,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(), new ThreadFactoryBuilder().get());
    }
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        for(int i = 0; i < 20; i++){
            FutureTask<String> futureTask = new FutureTask<>(new ThreadPoolTask("TASK" + i));
            executorService.execute(futureTask);
        }
        while (true){
            if(executorService.getCompletedTaskCount() == 20){
                System.out.println("---------任务已完成------------");
                System.out.println("结果：" + list);
                break;
            }
        }
    }


    /**
     * 线程池执行的任务
     * @author hdpan
     */
    public static class ThreadPoolTask implements Callable<String> {
        // 保存任务所需要的数据

        private String threadPoolTaskData;
        ThreadPoolTask(String tasks) {
            this.threadPoolTaskData = tasks;
        }

        @Override
        public String call() throws Exception {
            // TODO Auto-generated method stub
            list.add(threadPoolTaskData);
            System.out.println(Thread.currentThread().getName() + " 正在执行" + threadPoolTaskData);
            try {
                Thread.sleep(1000);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return threadPoolTaskData.toUpperCase();
        }
    }
}