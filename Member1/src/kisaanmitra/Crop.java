
package kisanmitra;

import java.time.LocalDate;

public abstract class Crop {

    private String cropName;
    private LocalDate sowingDate;

    // Constructor
    public Crop(String cropName, LocalDate sowingDate) {

        if (cropName == null || cropName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Crop name cannot be empty");
        }

        if (sowingDate == null) {
            throw new IllegalArgumentException(
                    "Sowing date cannot be empty");
        }

        if (sowingDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Sowing date cannot be in the future");
        }

        this.cropName = cropName.trim();
        this.sowingDate = sowingDate;
    }

    // Getters
    public String getCropName() {
        return cropName;
    }

    public LocalDate getSowingDate() {
        return sowingDate;
    }

    // Abstract methods
    public abstract int getHarvestDays();

    public abstract void generateTaskSchedule();

    // Display crop details
    public void displayCropDetails() {

        System.out.println("Crop Name: " + cropName);
        System.out.println("Sowing Date: " + sowingDate);

        System.out.println("Expected Harvest Date: "
                + getExpectedHarvestDate());
    }

    // Calculate expected harvest date
    public LocalDate getExpectedHarvestDate() {
        return sowingDate.plusDays(getHarvestDays());
    }
}
