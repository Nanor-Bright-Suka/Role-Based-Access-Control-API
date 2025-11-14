package com.nanor.inventorysystem.repositories;

import com.nanor.inventorysystem.entities.RefreshTokens;
import com.nanor.inventorysystem.entities.UserEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;
import static com.nanor.inventorysystem.repositories.Queries.DISABLE_OLD_REFRESH_TOKENS_FROM_USER;
import static com.nanor.inventorysystem.repositories.Queries.FIND_REFRESH_TOKEN_BY_CODE_AND_AVAILABLE_TRUE;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshTokens, UUID> {

    @Transactional
    @Modifying
    @Query(DISABLE_OLD_REFRESH_TOKENS_FROM_USER)
     void disableOldRefreshTokens(UUID id);

    @Query(FIND_REFRESH_TOKEN_BY_CODE_AND_AVAILABLE_TRUE)
    Optional<RefreshTokens> findByTokenAndAvailableTrue(String token);

    void deleteAllByUser(UserEntity user);
}
