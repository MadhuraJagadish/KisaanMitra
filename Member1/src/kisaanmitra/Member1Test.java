package kisanmitra;

import java.time.LocalDate;

public class Member1Test {
    public static void main(String[] args) {

        Farm farm = new Farm("Ramesh", "Green Farm");

        Field field = new Field(farm.getFarmId(), "Field 1", 2.5);

        Crop crop = CropFactory.createCrop(
            "Vegetable", "Tomato", LocalDate.now()
        );

        CropCycle cycle = new CropCycle(field.getFieldId(), crop);

        field.addCropCycle(cycle);
        farm.addField(field);

        farm.displayFarmDetails();

        System.out.println("\n========== TASK SCHEDULE ==========");
        crop.generateTaskSchedule();
    }
}