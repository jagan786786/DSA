class Solution {
    public List<Integer> busiestServers(int k, int[] arrival, int[] load) {
        TreeSet<Integer> available = new TreeSet<>();

        for (int i = 0; i < k; i++) {
            available.add(i);
        }

        // Busy servers: [freeTime, serverIndex]
        PriorityQueue<int[]> busy = new PriorityQueue<>(
            (a, b) -> Integer.compare(a[0], b[0])
        );

        int[] count = new int[k];

        for (int i = 0; i < arrival.length; i++) {

            int currentTime = arrival[i];

            // Release servers that have completed their tasks
            while (!busy.isEmpty() &&
                   busy.peek()[0] <= currentTime) {

                int[] server = busy.poll();
                available.add(server[1]);
            }

            // If no server is available, drop the request
            if (available.isEmpty()) {
                continue;
            }

            // Find the first available server >= i % k
            int preferred = i % k;

            Integer server = available.ceiling(preferred);

            // Wrap around to the smallest available server
            if (server == null) {
                server = available.first();
            }

            // Assign request to this server
            available.remove(server);

            count[server]++;

            // Store server's next available time
            busy.offer(new int[]{
                currentTime + load[i],
                server
            });
        }

        // Find maximum number of requests handled
        int max = 0;

        for (int c : count) {
            max = Math.max(max, c);
        }

        // Collect all busiest servers
        List<Integer> result = new ArrayList<>();

        for (int i = 0; i < k; i++) {
            if (count[i] == max) {
                result.add(i);
            }
        }

        return result;
    }
}
