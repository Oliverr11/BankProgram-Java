import controller.AccountController;
import util.Singleton;

import java.util.Scanner;

public class Main {
    private final static Scanner scanner = new Scanner(System.in);

    private static final  AccountController accountController = Singleton.getControllerInstance();

    public static void main(String[] args) {
        while(true){
            System.out.println("""
                    1. Create Account
                    2. Find Account By Id
                    3. Transfer Money
                    4. Show Transaction Details
                    0. Exit
                    """);
            System.out.println("Enter an option : ");
            String op = scanner.nextLine();
            if(op == "0" ){
                break;
            }
            switch (op){
                case "1" -> accountController.createAccount();
                case "2" -> accountController.findById();
                case "3" -> accountController.transferMoney();
                case "4" -> accountController.transactionView();

                default -> System.out.println("Invalid Option!");
            }

        }
    }
}
