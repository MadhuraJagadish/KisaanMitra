import kisanmitra.Harvest;

public class HarvestTest {

    public static void main(String[] args) {

        Harvest harvest = new Harvest(
            0,
            1,
            100,
            50
        );

        harvest.saveHarvest();

        System.out.println("Harvest Income: Rs. "
            + harvest.calculateIncome());
    }
}