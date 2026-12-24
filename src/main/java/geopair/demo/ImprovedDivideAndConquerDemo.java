package geopair.demo;

import geopair.algo.DivideAndConquer;

public final class ImprovedDivideAndConquerDemo {

    private ImprovedDivideAndConquerDemo() {
    }

    public static void main(String[] args) {
        System.out.println("CẶP ĐIỂM GẦN NHẤT - CHIA ĐỂ TRỊ CẢI TIẾN O(n log n)");
        DivideAndConquerDemo.runExample(new DivideAndConquer());
    }
}
