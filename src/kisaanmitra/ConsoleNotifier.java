
package kisanmitra;

public class ConsoleNotifier implements Notifier {

    @Override
    public void sendReminder(String message) {

        System.out.println("\n===== FARM TASK REMINDER =====");
        System.out.println(message);
        System.out.println("==============================");
    }
}
