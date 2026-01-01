package com.yunjivip.cloud.ws.gateway.test;

import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.RecursiveTask;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/2
 */
public class ForkJoinTest {

    static final int NCPU = Runtime.getRuntime().availableProcessors();

    static final long NPS = (1000L * 1000 * 1000);

    static long calcSum;

    static final boolean reportSteals = true;

    public static void main(String[] args) throws ExecutionException, InterruptedException {
        int[] array = Utils.buildRandomIntArray(500000000);
        System.out.println("cpu-num："+NCPU);
        long start = System.currentTimeMillis();
        calcSum = seqSun(array);
        long startAndEnd = System.currentTimeMillis();
        System.out.println(String.format("Seq Num：%d. 耗时：%d /ms",calcSum, (startAndEnd- start)));

        LongSum ls=new LongSum(array,0,array.length);
        ForkJoinPool fjp=new ForkJoinPool(NCPU);
        ForkJoinTask<Long> result=fjp.submit(ls);
        long end = System.currentTimeMillis();
        System.out.println("ForkJoin sum="+result.get()+". 耗时："+(end-startAndEnd)+"/ms");
        fjp.shutdown();
    }


    static long seqSun(int[] array){
        long sum=0;
        for (int i = 0; i < array.length; i++) {
            sum+=array[i];
        }
        return sum;
    }


    static class LongSum extends RecursiveTask<Long> {

        static final int SEQUENTIAL_THRESHOLD = 1000;
        static final long NPS = (1000L * 1000 * 1000);

        static final boolean extraWork = true;

        int low;

        int high;

        int[] array;

        LongSum(int[] arr, int lo, int hi) {
            this.array = arr;
            this.low = lo;
            this.high = hi;
        }

        @Override
        protected Long compute() {

            if (high - low <= SEQUENTIAL_THRESHOLD) {
                long sum = 0;
                for (int i = low; i < high; ++i) {
                    sum += array[i];
                }
                return sum;
            } else {
                int mid = low + (high - low) / 2;
                LongSum left = new LongSum(array, low, mid);
                LongSum right = new LongSum(array, mid, high);
                left.fork();
                right.fork();
                Long leftAns = left.join();
                Long rightAns = right.join();
                return leftAns+rightAns;
            }
        }
    }

    static class Utils {

        public static int[] buildRandomIntArray(int length){
            int[] array = new int[length];
            Random random = new Random();
            for (int i = 0; i < length; i++) {
                array[i] = random.nextInt();
            }
            return array;
        }

    }

}
