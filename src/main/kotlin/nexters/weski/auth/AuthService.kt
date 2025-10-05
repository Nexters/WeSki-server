package nexters.weski.auth

import nexters.weski.user.RefreshToken
import nexters.weski.user.RefreshTokenRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class AuthService(
    private val jwtTokenProvider: JwtTokenProvider,
    private val refreshTokenRepository: RefreshTokenRepository
) {

    /**
     * Refresh Token으로 새로운 Access Token 발급
     */
    fun refreshToken(refreshToken: String): TokenResponse {
        // Refresh Token 유효성 검증
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw IllegalArgumentException("유효하지 않은 Refresh Token입니다")
        }

        // DB에서 Refresh Token 조회
        val storedToken = refreshTokenRepository.findByToken(refreshToken)
            ?: throw IllegalArgumentException("등록되지 않은 Refresh Token입니다")

        // 만료 확인
        if (storedToken.expiresAt.isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(storedToken)
            throw IllegalArgumentException("만료된 Refresh Token입니다")
        }

        // 새로운 토큰 발급
        val userId = storedToken.userId
        val newAccessToken = jwtTokenProvider.generateAccessToken(userId)
        val newRefreshToken = jwtTokenProvider.generateRefreshToken(userId)

        // 기존 Refresh Token 삭제 후 새로 저장
        refreshTokenRepository.delete(storedToken)
        val newTokenEntity = RefreshToken(
            userId = userId,
            token = newRefreshToken,
            expiresAt = LocalDateTime.now().plusDays(7)
        )
        refreshTokenRepository.save(newTokenEntity)

        return TokenResponse(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }

    /**
     * 로그아웃 - Refresh Token 삭제
     */
    fun logout(refreshToken: String) {
        val storedToken = refreshTokenRepository.findByToken(refreshToken)
        storedToken?.let {
            refreshTokenRepository.delete(it)
        }
    }
}
