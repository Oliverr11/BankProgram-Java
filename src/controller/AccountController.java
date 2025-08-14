package controller;

import model.Account;
import model.dto.TransactionRequest;
import model.dto.TransactionResponse;
import model.service_buisnesslayer.AccountService;
import view.AccountView;

import java.util.List;

public class AccountController {

    private final  AccountView accountView;
    private final  AccountService accountService;


    public AccountController(AccountView accountView, AccountService accountService) {
        this.accountView = accountView;
        this.accountService = accountService;
    }

    public void createAccount(){
        Account newAccount = accountView.showAccountCreation();
        accountService.createAccount(newAccount);
    }

    public void findById(){
        Integer accountId = accountView.showEnterId();
        try {
            accountView.showAccountDetail(accountService.findById(accountId));

        }catch (NullPointerException e){
            System.out.println("Id not found!" );
        }
    }

    public void transferMoney(){
        TransactionRequest transactionRequest = accountView.showTransactionInput();
        accountService.transactionMoney(transactionRequest);
    }

    public void transactionView(){
        List<TransactionResponse> transactionResponseList = accountService.showAllTransactions();
        try{
            accountView.showAllTransactions(transactionResponseList);
        }catch (NullPointerException e){
            System.out.println(e.getMessage());
        }
    }

}