package model.service_buisnesslayer;


import model.Account;
import model.dto.AccountResponse;
import model.dto.TransactionRequest;
import model.dto.TransactionResponse;
import model.repository.AccountRepository;

import java.lang.invoke.CallSite;
import java.rmi.server.ExportException;
import java.sql.SQLException;
import java.sql.SQLSyntaxErrorException;
import java.util.List;

public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository){
        this.accountRepository = accountRepository;
    }

    public void createAccount(Account account) {
        if(account.getOwnerName().isBlank()){
            throw  new RuntimeException("Owner name is required!");
        }
        if(account.getBalance() < 0 ){
            throw    new RuntimeException("Balance must be greater than 0!");
        }
        try {
            accountRepository.createAccount(account);
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    public AccountResponse findById(int id){
        try {
            return accountRepository.findById(id);
        }catch (SQLException e){
            System.out.println("Error ->>> " + e.getMessage());
        }catch (NullPointerException e){
            System.out.println("Error ->> " + e.getMessage());
        }
        return null;
    }

    public void transactionMoney(TransactionRequest request){

        if(request.amount()<0){
            throw new RuntimeException("Amount must be greater than 0");
        }
        if(request.senderId()==null){
            return;
        }
        if(request.receiverId()==null){
            return;
        }
        try {
            accountRepository.transactionMoney(request);
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }

    }

    public List<TransactionResponse> showAllTransactions()  {
        try {
           return  accountRepository.getAllTransactions();
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
        return null;
    }
}
