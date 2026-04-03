import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class MultiThreadedSimulation {
    static class SimulationTask implements Callable<Long> {
        private static long numPoints;

        SimulationTask(long numPoints){
            this.numPoints = numPoints;
        }

        @Override
        public Long call(){
            long insideCircle = 0;
            for (long i = 1; i < numPoints; i++){
                double x = ThreadLocalRandom.current().nextDouble(-1,1);
                double y = ThreadLocalRandom.current().nextDouble(-1,1);
                if (x * x + y * y <= 1.0){
                    insideCircle++;
                }
            }
            return insideCircle;
        }
    }

    public static void main(String[] args) {
        long[] pointCount = {1_000_000L, 100_000_000L, 1_000_000_000L};

        for(long totalPoints : pointCount){
            System.out.println("Total number of points: " + totalPoints);
            ExecutorService executor = Executors.newFixedThreadPool(4);
            long startTime = System.currentTimeMillis();

            long pointsPerTask = totalPoints / 4;
            List<Future<Long>> futures = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                futures.add(executor.submit(new SimulationTask(pointsPerTask)));
            }

            long totalInsideCircle = 0;
            for (Future<Long> future : futures) {
                try {
                    totalInsideCircle += future.get();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } catch (ExecutionException e) {
                    throw new RuntimeException(e);
                }
            }

            double pi = 4.0 * totalInsideCircle / totalPoints;

            long endTime = System.currentTimeMillis();
            long runtime = endTime - startTime;

            executor.shutdown();

            System.out.println("Estimated π: " + pi);
            System.out.println("Runtime: " + runtime + " ms");
            System.out.println();
        }
    }
}
