package org.example.encoding;

public final class EncodingBenchmarkRunner {
    private EncodingBenchmarkRunner() {
    }

    public static void main(String[] args) {
        int warmup = 200_000;
        int total = 2_000_000;
        if (args.length > 0) {
            total = Integer.parseInt(args[0]);
        }

        ShortCodeGeneratorService generator = ShortCodeGeneratorService.defaultService(1);

        for (int i = 0; i < warmup; i++) {
            generator.generate();
        }

        long started = System.nanoTime();
        for (int i = 0; i < total; i++) {
            generator.generate();
        }
        long elapsed = System.nanoTime() - started;
        double seconds = elapsed / 1_000_000_000.0;
        double throughput = total / seconds;

        System.out.println("total_generated=" + total);
        System.out.println("elapsed_seconds=" + seconds);
        System.out.println("throughput_per_sec=" + throughput);
    }
}
