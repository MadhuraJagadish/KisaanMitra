
package kisanmitra;

import java.time.LocalDate;

public class Cereal extends Crop {

    public Cereal(String cropName, LocalDate sowingDate) {
        super(cropName, sowingDate);
    }

    @Override
    public int getHarvestDays() {
        return 120;
    }

    @Override
    public void generateTaskSchedule() {
        System.out.println("Cereal Crop Task Schedule:");
        System.out.println("Watering: Every 5 days");
        System.out.println("Fertilizing: After 30 days");
        System.out.println("Harvesting: After "
                + getHarvestDays() + " days");
    }
}
