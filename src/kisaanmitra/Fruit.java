
package kisanmitra;

import java.time.LocalDate;

public class Fruit extends Crop {

    public Fruit(String cropName, LocalDate sowingDate) {
        super(cropName, sowingDate);
    }

    @Override
    public int getHarvestDays() {
        // Approximate value for this project demonstration
        return 180;
    }

    @Override
    public void generateTaskSchedule() {
        System.out.println("Fruit Crop Task Schedule:");
        System.out.println("Watering: Every 3 days");
        System.out.println("Task: Apply organic manure");
        System.out.println("Task: Monitor fruit growth");
        System.out.println("Task: Check for pests and diseases");
        System.out.println("Task: Prune plants when required");
    }
}
