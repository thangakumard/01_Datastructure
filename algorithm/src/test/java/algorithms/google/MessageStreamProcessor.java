package algorithms.google;

import java.util.*;

/***
 * Given a stream of message with timestamp,return the valid message in the same order of input
 * having conditions that any duplicate messages that are with in 10 sec should be
 * discarded (message at t and t+10 both need to be discarded).
 * Input:
 * 10 a
 * 12 b
 * 13 a
 * 15 c
 * 15 b
 * 22 a
 * 30 b
 * 35 a
 * 35 c
 * ....
 *
 * Output:
 * 15c
 * 30b
 * 35a
 * 35c
 * ...
 */

public class MessageStreamProcessor {

    static class MessageEvent {
        int index;
        int timestamp;
        String message;

        public MessageEvent(int index, int timestamp, String message) {
            this.index = index;
            this.timestamp = timestamp;
            this.message = message;
        }
    }

    public static List<String> processStream(List<String> inputLines) {
        List<MessageEvent> events = new ArrayList<>();
        Map<String, List<MessageEvent>> messageMap = new HashMap<>();

        // 1. Parse input and group by message content
        for (int i = 0; i < inputLines.size(); i++) {
            String line = inputLines.get(i).trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\s+");
            int timestamp = Integer.parseInt(parts[0]);
            String msg = parts[1];

            MessageEvent event = new MessageEvent(i, timestamp, msg);
            events.add(event);
            messageMap.computeIfAbsent(msg, k -> new ArrayList<>()).add(event);
        }

        // 2. Identify valid messages based on the 10-second window condition
        Set<Integer> validIndices = new HashSet<>();

        for (Map.Entry<String, List<MessageEvent>> entry : messageMap.entrySet()) {
            List<MessageEvent> list = entry.getValue();
            int n = list.size();

            for (int i = 0; i < n; i++) {
                boolean isValid = true;

                // Check against previous occurrence
                if (i > 0 && (list.get(i).timestamp - list.get(i - 1).timestamp) <= 10) {
                    isValid = false;
                }

                // Check against next occurrence
                if (i < n - 1 && (list.get(i + 1).timestamp - list.get(i).timestamp) <= 10) {
                    isValid = false;
                }

                if (isValid) {
                    validIndices.add(list.get(i).index);
                }
            }
        }

        // 3. Reconstruct output in original input order
        List<String> output = new ArrayList<>();
        for (MessageEvent event : events) {
            if (validIndices.contains(event.index)) {
                output.add(event.timestamp + " " + event.message);
            }
        }

        return output;
    }

    public static void main(String[] args) {
        List<String> input = Arrays.asList(
                "10 a",
                "12 b",
                "13 a",
                "15 c",
                "15 b",
                "22 a",
                "30 b",
                "35 a",
                "35 c"
        );

        List<String> result = processStream(input);

        System.out.println("Output:");
        for (String s : result) {
            System.out.println(s);
        }
    }
}