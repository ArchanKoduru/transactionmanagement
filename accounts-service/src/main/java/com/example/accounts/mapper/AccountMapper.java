package com.example.accounts.mapper;

import com.example.accounts.dto.AccountRequestDTO;
import com.example.accounts.dto.AccountResponseDTO;
import com.example.accounts.dto.TransactionResponse;
import com.example.accounts.model.Account;
import com.example.accounts.model.Transaction;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "transactions", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Account toEntity(AccountRequestDTO dto);

    AccountResponseDTO toDto(Account entity);

    // Optional: if later you want transactions mapped automatically,
    // you can add helper mapping methods:
    TransactionResponse toDto(Transaction transaction);
    List<TransactionResponse> toDto(List<Transaction> transactions);

    // This will update only non-null fields from dto → entity
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(AccountRequestDTO dto, @MappingTarget Account entity);
}
