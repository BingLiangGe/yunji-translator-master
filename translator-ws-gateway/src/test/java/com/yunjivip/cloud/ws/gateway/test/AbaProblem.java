package com.yunjivip.cloud.ws.gateway.test;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicStampedReference;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/8
 */
public class AbaProblem {

    private static AtomicInteger ai=new AtomicInteger(100);

    private static AtomicStampedReference<Integer> asr=new AtomicStampedReference<>(100,0);


    public static void main(String[] args) throws InterruptedException {
        Thread t1=new Thread(()->{
           ai.compareAndSet(100,101);
           ai.compareAndSet(101,100);
        });

        Thread t2=new Thread(()->{
            try {
                TimeUnit.SECONDS.sleep(1);
                boolean flag = ai.compareAndSet(100,101);
                System.out.println("Atomic flag is "+flag);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        Thread refT1=new Thread(()->{
            try {
                TimeUnit.SECONDS.sleep(1);
                asr.compareAndSet(100,101,asr.getStamp(),asr.getStamp()+1);
                asr.compareAndSet(101,100,asr.getStamp(),asr.getStamp()+1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        Thread refT2=new Thread(()->{
            try {
                int stamp = asr.getStamp();
                System.out.println("Before sleep: stamp = "+stamp);
                TimeUnit.SECONDS.sleep(2);
                System.out.println("After sleep：stamp = "+asr.getStamp());
                boolean flag = asr.compareAndSet(100, 101, stamp, stamp + 1);
                System.out.println("Reference flag is "+flag);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        refT1.start();
        refT2.start();
    }


}
