package view;

import model.Account;
import model.dto.AccountResponse;
import model.dto.TransactionRequest;
import model.dto.TransactionResponse;
import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.Table;

import java.util.List;
import java.util.Scanner;

public class AccountView {

    private final static Scanner scanner = new Scanner(System.in);

    public Account showAccountCreation(){
        System.out.println("Enter Your Name : ");
        String name = scanner.nextLine();
        System.out.println("Enter Your Balance : ");
        Double balance = Double.parseDouble(scanner.nextLine());

        return new Account(name,balance);
    }

    public Integer showEnterId(){
        System.out.println("Enter an Id : ");
        return Integer.parseInt(scanner.nextLine());
    }

    public void showAccountDetail(AccountResponse response){
        Table table = new Table(2, BorderStyle.UNICODE_BOX_DOUBLE_BORDER);
        table.addCell("  Account Detail  ",2);
        table.addCell("  Id  ");
        table.addCell(String.valueOf(response.id()));
        table.addCell("  Owner Name  ");
        table.addCell(response.ownerName());
        table.addCell("  Balance  ");
        table.addCell(String.valueOf(response.balance()));

        System.out.println(table.render());
    }

    public void showAllTransactions(List<TransactionResponse> response){
        Table table = new Table(5, BorderStyle.UNICODE_BOX_DOUBLE_BORDER);
        table.addCell(" Id ");
        table.addCell(" Sender ");
        table.addCell(" Receiver ");
        table.addCell(" Amount ");
        table.addCell(" Date ");
        for (TransactionResponse transactionResponse : response) {
            table.addCell(String.valueOf(transactionResponse.id()));
            table.addCell(transactionResponse.senderName());
            table.addCell(transactionResponse.receiverName());
            table.addCell(String.valueOf(transactionResponse.amount()));
            table.addCell(String.valueOf(transactionResponse.data()));
        }

        System.out.println(table.render());
    }

    public TransactionRequest showTransactionInput(){
        System.out.println("Enter Sender Id : ");
        Integer senderId = Integer.parseInt(scanner.nextLine());
        System.out.println("Enter Receiver Id : ");
        Integer receiverId = Integer.parseInt(scanner.nextLine());
        System.out.println("Enter Amount : ");
        Double transferAmount = Double.parseDouble(scanner.next());
        return  new TransactionRequest(senderId,receiverId,transferAmount);
    }

    

}
