package com.sh.sh.pos.system.store.mapper;

import com.sh.sh.pos.system.user.mapper.UserMapper;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.store.model.StoreType;
import com.sh.sh.pos.system.store.model.StoreContact;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.store.dto.StoreDTO;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        uses = { UserMapper.class },
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface StoreMapper {

    // Entity -> Response DTO
    @Mapping(target = "storeTypeId", source = "storeType.id")
    @Mapping(target = "storeTypeName", source = "storeType.name")
    @Mapping(target = "storeAdminId", source = "storeAdmin.id")
    @Mapping(target = "storeAdmin", source = "storeAdmin")
    StoreDTO toDTO(Store store);


    // Request DTO -> Entity
    // Relationships are supplied by the service, not trusted from the DTO.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "storeType", ignore = true)
    @Mapping(target = "storeAdmin", source = "storeAdmin")
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Store toEntity(StoreDTO storeDTO, User storeAdmin);


    // Partial update
    // Null fields in the request do not overwrite existing values.
    @BeanMapping(
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "storeType", ignore = true)
    @Mapping(target = "storeAdmin", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "contact", ignore = true)
    void updateEntity(
            StoreDTO storeDTO,
            @MappingTarget Store store
    );


    // Handle nested StoreContact partial updates.
    @AfterMapping
    default void updateContact(
            StoreDTO storeDTO,
            @MappingTarget Store store
    ) {
        if (storeDTO == null || storeDTO.getContact() == null) {
            return;
        }

        StoreContact incoming = storeDTO.getContact();
        StoreContact existing = store.getContact();

        if (existing == null) {
            store.setContact(
                    StoreContact.builder()
                            .address(incoming.getAddress())
                            .email(incoming.getEmail())
                            .phone(incoming.getPhone())
                            .build()
            );
            return;
        }

        if (incoming.getAddress() != null) {
            existing.setAddress(incoming.getAddress());
        }

        if (incoming.getEmail() != null) {
            existing.setEmail(incoming.getEmail());
        }

        if (incoming.getPhone() != null) {
            existing.setPhone(incoming.getPhone());
        }
    }
}