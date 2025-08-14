package model.repository;

import com.sun.source.tree.TryTree;
import model.Account;
import model.db.DbConnection;
import model.dto.AccountResponse;
import model.dto.TransactionRequest;
import model.dto.TransactionResponse;

import javax.xml.transform.Result;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AccountRepository {

//    private Connection connection;
//
//    public AccountRepository(Connection connection){
//        this.connection = connection;
//    }

    public void createAccount(Account account) throws SQLException {
        Connection connection = DbConnection.getInstance();
        String sql = """
               insert into accounts (owner_name, balance) values (?, ?)
                """;
        // if i use dynamic statement i need to use PreparedStatement
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1,account.getOwnerName());
        ps.setDouble(2,account.getBalance());
        int rowAffected = ps.executeUpdate();
        if(rowAffected>0){
            System.out.println("Account created successfully!");
        }else {
            System.out.println("Failed to create the account!");
        }
        connection.close();
        ps.close();
    }

    public AccountResponse findById(Integer id) throws SQLException{
        if(!existById(id)){
            throw new SQLException("Id doesn't exist!");
        }
        try(Connection conn = DbConnection.getInstance()){
            String sql = """
                    select * from accounts where account_id = ?
                    """;
            try(PreparedStatement ps = conn.prepareStatement(sql)){
                ps.setInt(1,id);
                try(ResultSet rs = ps.executeQuery()){
                    if(rs.next()){
                        return  new AccountResponse(
                                rs.getInt("account_id"),
                                rs.getString("owner_name"),
                                rs.getDouble("balance")
                        );
                    }
                }
            }
        }
        throw new SQLException("Id doesn't exist!");
    }

    public Boolean existById(Integer id) throws SQLException{
        try(Connection conn = DbConnection.getInstance()){
            String sql = """
                    select 1 from accounts where account_id = ? 
                    """;
            try(PreparedStatement ps = conn.prepareStatement(sql)){
                ps.setInt(1,id);
                try(ResultSet rs = ps.executeQuery()){
                    if(rs.next()){
                        return  true   ;
                    }
                }
            }
        }
        return  false;
    }

    public void transactionMoney(TransactionRequest request) throws SQLException{
        //1. Deduct money from sender
        //2. Add Money to receiver
        //3. Insert Transaction record
        if (!existById(request.senderId())) {
            throw new SQLException("Sender doesn't exist!");
        }
        if (!existById(request.receiverId())) {
            throw new SQLException("Receiver doesn't exist!");
        }

        try(Connection conn = DbConnection.getInstance()){
            conn.setAutoCommit(false); // start transaction process
            try {
                String sql1 = """
                        update accounts set balance = balance - ? where account_id = ?
                        """;
                try(PreparedStatement ps = conn.prepareStatement(sql1)) {
                    ps.setDouble(1,request.amount());
                    ps.setInt(2,request.senderId());
                    int rowAffected = ps.executeUpdate();
                    if(rowAffected == 0){
                        throw new SQLException("Error sending money!");
                    }
                }

                String sql2 = """
                        update accounts set balance = balance + ? where account_id = ?
                        """;
                try(PreparedStatement ps = conn.prepareStatement(sql2)) {
                    ps.setDouble(1,request.amount());
                    ps.setInt(2,request.receiverId());
                    int rowAffected = ps.executeUpdate();
                    if(rowAffected == 0){
                        throw new SQLException("Error sending money!");
                    }
                }

                String sql3 = """
                        insert into transactions (from_account,to_account,amount) values(? , ? , ?)
                        """;
                try(PreparedStatement ps = conn.prepareStatement(sql3)){
                    ps.setInt(1,request.senderId());
                    ps.setInt(2,request.receiverId());
                    ps.setDouble(3,request.amount());
                    int rowAffected = ps.executeUpdate();
                    if(rowAffected == 0){
                        throw new SQLException("Error saving transaction record!");
                    }
                }
                conn.commit();
            }catch (SQLException e){
                conn.rollback();
                System.out.println(e.getMessage());
            }finally {
                conn.setAutoCommit(true);
            }
        }
    }


    public List<TransactionResponse> getAllTransactions() throws SQLException {
        List<TransactionResponse> transactionResponsesList = new ArrayList<>();

        try(Connection conn = DbConnection.getInstance()){
            String sql = """
                    select t.transaction_id,
                    sender.owner_name as sender_name,
                    receiver.owner_name as receiver_name,
                    t.amount as transfer_amount,
                    t.created_at as transaction_date
                    from transactions t
                    join accounts sender
                    on t.from_account = sender.account_id
                    join accounts receiver
                    on t.to_account = receiver.account_id
                    order by t.created_at desc
                    """;

            try (PreparedStatement ps = conn.prepareStatement(sql)){
                try(ResultSet rs = ps.executeQuery()){
                    while(rs.next()){
                        TransactionResponse transactionResponse = new TransactionResponse(
                                rs.getInt("transaction_id"),
                                rs.getString("sender_name"),
                                rs.getString("receiver_name"),
                                rs.getDouble("transfer_amount"),
                                String.valueOf(rs.getTimestamp("transaction_date"))
                        );
                        transactionResponsesList.add(transactionResponse);
                    }
                    return transactionResponsesList;
                }
            }
        }
    };
}
