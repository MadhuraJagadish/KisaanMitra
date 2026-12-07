
package kisanmitra;

import java.time.LocalDate;

public class CropFactory {

    public static Crop createCrop(
            String cropType,
            String cropName,
            LocalDate sowingDate) {

        // Validate crop type
        if (cropType == null || cropType.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Crop type cannot be empty");
        }

        // Create crop based on type
        if (cropType.equalsIgnoreCase("Vegetable")) {

            return new Vegetable(cropName, sowingDate);

        } else if (cropType.equalsIgnoreCase("Cereal")) {

            return new Cereal(cropName, sowingDate);

        } else if (cropType.equalsIgnoreCase("Fruit")) {

            return new Fruit(cropName, sowingDate);

        } else {

            throw new IllegalArgumentException(
                    "Invalid crop type: " + cropType);
        }
    }
}
