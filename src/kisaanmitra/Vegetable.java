
package kisanmitra;

import java.time.LocalDate;

public class Vegetable extends Crop {

    public Vegetable(String cropName, LocalDate sowingDate) {
        super(cropName, sowingDate);
    }

    @Override
    public int getHarvestDays() {
        return 75;
    }

    @Override
    public void generateTaskSchedule() {
        System.out.println("Vegetable Crop Task Schedule:");
        System.out.println("Watering: Every 2 days");
        System.out.println("Fertilizing: After 15 days");
        System.out.println("Harvesting: After "
                + getHarvestDays() + " days");
    }
}
