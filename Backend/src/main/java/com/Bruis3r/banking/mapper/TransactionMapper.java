package com.Bruis3r.banking.mapper;

import com.Bruis3r.banking.dto.CreateTransactionRequest;
import com.Bruis3r.banking.dto.TransactionDTO;
import com.Bruis3r.banking.entity.*;;

/**
 * Mapper for converting between Transaction entities and DTOs.
 */
public class TransactionMapper {

    private TransactionMapper() {
    }

    /**
     * Convert Transaction entity to DTO.
     */
    public static TransactionDTO toDTO(Transaction transaction) {
        String type;
        Double incomingInterest = null;
        Double outgoingInterest = null;
        String sender = null;
        String recipient = null;

        if (transaction instanceof Payment payment) {
            type = "PAYMENT";
            incomingInterest = payment.getIncomingInterest();
            outgoingInterest = payment.getOutgoingInterest();
        } else if (transaction instanceof IncomingTransfer transfer) {
            type = "INCOMING_TRANSFER";
            sender = transfer.getSender();
            recipient = transfer.getRecipient();
        } else if (transaction instanceof OutgoingTransfer transfer) {
            type = "OUTGOING_TRANSFER";
            sender = transfer.getSender();
            recipient = transfer.getRecipient();
        } else if (transaction instanceof Transfer transfer) {
            type = "TRANSFER";
            sender = transfer.getSender();
            recipient = transfer.getRecipient();
        } else {
            type = "UNKNOWN";
        }

        return new TransactionDTO(
                transaction.getId(),
                type,
                transaction.getDate(),
                transaction.getAmount(),
                transaction.calculate(),
                transaction.getDescription(),
                incomingInterest,
                outgoingInterest,
                sender,
                recipient,
                transaction.getCreatedAt());
    }

    /**
     * Create Transaction entity from request DTO.
     */
    public static Transaction fromRequest(CreateTransactionRequest request) {
        return switch (request.type()) {
            case PAYMENT -> new Payment(
                    request.date(),
                    request.amount(),
                    request.description());
            case INCOMING_TRANSFER -> new IncomingTransfer(
                    request.date(),
                    request.amount(),
                    request.description(),
                    request.sender(),
                    request.recipient());
            case OUTGOING_TRANSFER -> new OutgoingTransfer(
                    request.date(),
                    request.amount(),
                    request.description(),
                    request.sender(),
                    request.recipient());
        };
    }
}