package nexters.weski.user

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface OAuthAccountRepository : JpaRepository<OAuthAccount, Long> {

    // 소셜 로그인 시 기존 계정 찾기
    fun findByProviderAndProviderId(
        provider: OAuthProvider,
        providerId: String
    ): OAuthAccount?

    // 사용자의 모든 소셜 계정 조회
    fun findByUserId(userId: Long): List<OAuthAccount>

    // 사용자의 특정 플랫폼 계정 조회
    fun findByUserIdAndProvider(
        userId: Long,
        provider: OAuthProvider
    ): OAuthAccount?

    // 사용자가 특정 플랫폼에 연결되어 있는지 확인
    fun existsByUserIdAndProvider(
        userId: Long,
        provider: OAuthProvider
    ): Boolean

    // 이메일로 계정 찾기 (계정 통합 시 사용)
    fun findByEmail(email: String): List<OAuthAccount>

    // 사용자의 연결된 소셜 계정 수 조회
    fun countByUserId(userId: Long): Long

    // Apple 계정 탈퇴를 위한 AuthCode가 있는 계정 조회
    @Query(
        """
        SELECT o
        FROM OAuthAccount o
        WHERE o.user.id = :userId
          AND o.provider = 'APPLE'
          AND o.appleAuthCode IS NOT NULL
        """
    )
    fun findAppleAccountWithAuthCode(@Param("userId") userId: Long): OAuthAccount?

    // 제공자별 계정 수 통계
    fun countByProvider(provider: OAuthProvider): Long

    // 특정 사용자의 모든 OAuth 계정 삭제
    fun deleteByUserId(userId: Long)

    // 특정 제공자의 모든 계정 조회 (관리자용)
    fun findByProvider(provider: OAuthProvider): List<OAuthAccount>
}
