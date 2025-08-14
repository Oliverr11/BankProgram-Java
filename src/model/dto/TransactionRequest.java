package model.dto;

public record TransactionRequest(Integer senderId, Integer receiverId, Double amount) {
}
