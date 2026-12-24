package geopair.demo;

import geopair.algo.DivideAndConquer;

public final class DivideAndConquerDemo {

    private DivideAndConquerDemo() {
    }

    public static void main(String[] args) {
        System.out.println("Cap diem gan nhat - Divide and Conquer O(n log n)");
        DivideAndConquerClosestPairDemo.runExample(new DivideAndConquer());
    }
}
