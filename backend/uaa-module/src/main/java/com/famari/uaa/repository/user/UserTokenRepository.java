package com.famari.uaa.repository.user;

import com.famari.uaa.entity.user.UserToken;
import com.famari.uaa.enums.user.UserTokenType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserTokenRepository extends JpaRepository<UserToken, Long> {

    @EntityGraph(attributePaths = {"user"})
    Optional<UserToken> findByTokenHashAndType(String tokenHash, UserTokenType type);

    /** Marks every unused token of this type for the user as used (only the newest link works). */
    @Modifying
    @Query("update UserToken t set t.usedAt = :now where t.user.id = :userId and t.type = :type and t.usedAt is null")
    int invalidateActive(@Param("userId") Long userId, @Param("type") UserTokenType type, @Param("now") LocalDateTime now);

    @Modifying
    @Query("delete from UserToken t where t.user.id = :userId")
    int deleteByUserId(@Param("userId") Long userId);
}
