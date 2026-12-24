import java.util.ArrayList;
import java.util.List;

public class Day09Notifier {
    interface Notifier {
        void send(String message);
    }

    static final class ConsoleNotifier implements Notifier {
        @Override
        public void send(String message) {
            System.out.println(message);
        }
    }

    static final class RecordingNotifier implements Notifier {
        private final List<String> messages = new ArrayList<>();

        @Override
        public void send(String message) {
            messages.add(message);
        }

        List<String> messages() {
            return List.copyOf(messages);
        }
    }

    static final class ApprovalService {
        private final Notifier notifier;

        ApprovalService(Notifier notifier) {
            this.notifier = notifier;
        }

        void approved(long requestId) {
            notifier.send("批准申请 #" + requestId);
        }
    }

    public static void main(String[] args) {
        new ApprovalService(new ConsoleNotifier()).approved(42);
        var recorder = new RecordingNotifier();
        new ApprovalService(recorder).approved(43);
        System.out.println(recorder.messages());
    }
}
