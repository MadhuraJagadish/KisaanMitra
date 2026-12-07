
package kisanmitra;

public class CropValidationTest {

    public static void main(String[] args) {

        try {
            Farm farm = new Farm("Ramesh", "");

            System.out.println("ERROR: Empty farm name was accepted!");

        } catch (IllegalArgumentException e) {
            System.out.println("Validation passed!");
            System.out.println(e.getMessage());
        }

        try {
            Farm farm = new Farm("", "Green Farm");

            System.out.println("ERROR: Empty farmer name was accepted!");

        } catch (IllegalArgumentException e) {
            System.out.println("Validation passed!");
            System.out.println(e.getMessage());
        }
    }
}
