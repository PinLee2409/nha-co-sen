package com.example.identitypetservice.repository;

import com.example.identitypetservice.model.sitter_and_service.SitterService;
import com.example.identitypetservice.dto.response.PriceResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;
import com.example.identitypetservice.enums.ServiceType;

@Repository
public interface SitterServiceRepository extends JpaRepository<SitterService, UUID> {
    List<SitterService> findAllBySitter_UserId(UUID sitterId);

    // Chỉ tính dịch vụ đang mở của người chăm đã duyệt, đang nhận lịch
    @Query("""
            select new com.example.identitypetservice.dto.response.PriceResponse(
                    s.serviceType, c.id, min(s.basePrice), count(distinct p.userId))
            from SitterService s join s.animalCategory c join s.sitter p join p.user u
            where s.isActive = true and c.isActive = true and p.isAcceptingBookings = true
              and p.kycStatus = com.example.identitypetservice.enums.KycStatus.VERIFIED
              and u.status = com.example.identitypetservice.model.user_and_pet.enums.UserStatus.ACTIVE
            group by s.serviceType, c.id
            """)
    List<PriceResponse> findLowestPrices();

    // Cùng điều kiện với bảng giá, kèm sẵn người chăm và loài
    @Query("""
            select s from SitterService s
            join fetch s.animalCategory c join fetch s.sitter p join fetch p.user u
            where s.isActive = true and c.isActive = true and p.isAcceptingBookings = true
              and p.kycStatus = com.example.identitypetservice.enums.KycStatus.VERIFIED
              and u.status = com.example.identitypetservice.model.user_and_pet.enums.UserStatus.ACTIVE
            """)
    List<SitterService> findOpenServices();

    @Query("""
            select s from SitterService s
            join fetch s.animalCategory c join fetch s.sitter p join fetch p.user u
            where s.isActive = true and c.isActive = true and p.isAcceptingBookings = true
              and p.kycStatus = com.example.identitypetservice.enums.KycStatus.VERIFIED
              and u.status = com.example.identitypetservice.model.user_and_pet.enums.UserStatus.ACTIVE
              and p.userId = :sitterId
            """)
    List<SitterService> findOpenServicesOf(@Param("sitterId") UUID sitterId);

    Optional<SitterService> findByIdAndSitter_UserId(UUID id, UUID sitterId);

    boolean existsBySitter_UserIdAndAnimalCategory_IdAndServiceType(
            UUID sitterId, UUID animalCategoryId, ServiceType serviceType);

    boolean existsBySitter_UserIdAndAnimalCategory_IdAndServiceTypeAndIdNot(
            UUID sitterId, UUID animalCategoryId, ServiceType serviceType, UUID id);
}
