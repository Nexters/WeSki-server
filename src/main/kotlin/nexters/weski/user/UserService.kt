package nexters.weski.user

import nexters.weski.auth.JwtTokenProvider
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class UserService(
    private val userRepository: UserRepository,
    private val oauthAccountRepository: OAuthAccountRepository,
    private val deviceAccountRepository: DeviceAccountRepository,
    private val jwtTokenProvider: JwtTokenProvider,
    private val refreshTokenRepository: RefreshTokenRepository,
) {
    /**
     * 소셜 로그인 또는 회원가입
     * 기존 계정이 있으면 로그인, 없으면 회원가입
     */
    fun loginOrSignup(
        provider: OAuthProvider,
        providerId: String,
        email: String? = null,
        nickname: String,
        profileImageUrl: String? = null,
        deviceId: String,
        deviceType: DeviceType,
        appleAuthCode: String? = null,
    ): UserLoginResponse {
        // 1. 기존 OAuth 계정 확인
        val existingOAuthAccount = oauthAccountRepository.findByProviderAndProviderId(provider, providerId)

        val (user, isNewUser) = if (existingOAuthAccount != null) {
            // 기존 사용자 로그인
            val user = existingOAuthAccount.user

            // 디바이스 등록 (중복이면 무시)
            registerDeviceIfNotExists(user, deviceId, deviceType)

            Pair(user, false)
        } else {
            // 새 사용자 회원가입
            val newUser = createNewUser(nickname, profileImageUrl)

            // OAuth 계정 생성
            createOAuthAccount(newUser, provider, providerId, email, appleAuthCode)

            // 디바이스 등록
            registerDeviceIfNotExists(newUser, deviceId, deviceType)

            Pair(newUser, true)
        }

        // JWT 토큰 생성
        val tokens = generateTokens(user.id!!)

        return UserLoginResponse.fromExistingUser(user, isNewUser, tokens.first, tokens.second)
    }

    /**
     * 디바이스 로그인 (OAuth 없이)
     * 기존 디바이스면 해당 사용자 반환, 새 디바이스면 새 사용자 생성
     */
    fun deviceLogin(
        deviceId: String,
        deviceType: DeviceType,
        nickname: String? = null,
    ): UserLoginResponse {
        // 기존 디바이스 계정 확인
        val existingDeviceAccount = deviceAccountRepository.findByDeviceId(deviceId)

        val (user, isNewUser) = if (existingDeviceAccount != null) {
            // 기존 사용자 로그인
            Pair(existingDeviceAccount.user, false)
        } else {
            // 새 사용자 생성
            val newUser = createNewUser(nickname ?: "사용자", null)

            // 디바이스 계정 생성
            val deviceAccount = DeviceAccount(
                user = newUser,
                deviceId = deviceId,
                deviceType = deviceType
            )
            deviceAccountRepository.save(deviceAccount)

            Pair(newUser, true)
        }

        // JWT 토큰 생성
        val tokens = generateTokens(user.id!!)

        return UserLoginResponse.fromExistingUser(user, isNewUser, tokens.first, tokens.second)
    }

    /**
     * 사용자 프로필 조회
     */
    @Transactional(readOnly = true)
    fun getUserProfile(userId: Long): UserProfileResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다: $userId") }

        val oauthAccounts = oauthAccountRepository.findByUserId(userId)
        val deviceAccounts = deviceAccountRepository.findByUserId(userId)

        return UserProfileResponse.fromEntity(user, oauthAccounts, deviceAccounts)
    }

    /**
     * 사용자 프로필 수정
     */
    fun updateUserProfile(
        userId: Long,
        nickname: String?,
        profileImageUrl: String?,
    ): UserProfileResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다: $userId") }

        nickname?.let { user.nickname = it }
        profileImageUrl?.let { user.profileImageUrl = it }

        val updatedUser = userRepository.save(user)

        val oauthAccounts = oauthAccountRepository.findByUserId(userId)
        val deviceAccounts = deviceAccountRepository.findByUserId(userId)

        return UserProfileResponse.fromEntity(updatedUser, oauthAccounts, deviceAccounts)
    }

    /**
     * 소셜 계정 연동
     */
    fun linkOAuthAccount(
        userId: Long,
        provider: OAuthProvider,
        providerId: String,
        email: String? = null,
        appleAuthCode: String? = null,
    ) {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다: $userId") }

        // 이미 연동된 플랫폼인지 확인
        if (oauthAccountRepository.existsByUserIdAndProvider(userId, provider)) {
            throw IllegalStateException("이미 ${provider.name} 계정이 연동되어 있습니다")
        }

        // 다른 사용자가 이미 사용 중인 계정인지 확인
        val existingAccount = oauthAccountRepository.findByProviderAndProviderId(provider, providerId)
        if (existingAccount != null) {
            throw IllegalStateException("이미 다른 계정에 연동된 ${provider.name} 계정입니다")
        }

        createOAuthAccount(user, provider, providerId, email, appleAuthCode)
    }

    /**
     * 소셜 계정 연동 해제
     */
    fun unlinkOAuthAccount(userId: Long, provider: OAuthProvider) {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다: $userId") }

        val oauthAccount = oauthAccountRepository.findByUserIdAndProvider(userId, provider)
            ?: throw IllegalArgumentException("연동된 ${provider.name} 계정을 찾을 수 없습니다")

        // 마지막 계정인지 확인 (디바이스 계정도 없으면 안됨)
        val oauthCount = oauthAccountRepository.countByUserId(userId)
        val deviceCount = deviceAccountRepository.findByUserId(userId).size

        if (oauthCount <= 1 && deviceCount == 0) {
            throw IllegalStateException("마지막 연동 계정은 해제할 수 없습니다")
        }

        oauthAccountRepository.delete(oauthAccount)
    }

    /**
     * 회원 탈퇴
     */
    fun withdrawUser(userId: Long) {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다: $userId") }

        // Apple 계정이 있으면 AuthCode 확인
        val appleAccount = oauthAccountRepository.findAppleAccountWithAuthCode(userId)
        if (appleAccount == null) {
            val hasApple = oauthAccountRepository.existsByUserIdAndProvider(userId, OAuthProvider.APPLE)
            if (hasApple) {
                throw IllegalStateException("Apple 계정 탈퇴를 위해서는 AuthCode가 필요합니다")
            }
        }

        // 사용자 상태를 DELETED로 변경 (실제 삭제 대신)
        user.status = AccountStatus.DELETED
        userRepository.save(user)
    }

    // === Private Helper Methods ===

    private fun createNewUser(nickname: String, profileImageUrl: String?): User {
        val user = User(
            nickname = nickname,
            profileImageUrl = profileImageUrl,
            status = AccountStatus.ACTIVE
        )
        return userRepository.save(user)
    }

    private fun createOAuthAccount(
        user: User,
        provider: OAuthProvider,
        providerId: String,
        email: String?,
        appleAuthCode: String?,
    ) {
        val oauthAccount = OAuthAccount(
            user = user,
            provider = provider,
            providerId = providerId,
            email = email,
            appleAuthCode = appleAuthCode
        )
        oauthAccountRepository.save(oauthAccount)
    }

    private fun registerDeviceIfNotExists(user: User, deviceId: String, deviceType: DeviceType) {
        if (!deviceAccountRepository.existsByUserIdAndDeviceId(user.id!!, deviceId)) {
            val deviceAccount = DeviceAccount(
                user = user,
                deviceId = deviceId,
                deviceType = deviceType
            )
            deviceAccountRepository.save(deviceAccount)
        }
    }

    /**
     * JWT 토큰 생성 및 RefreshToken 저장
     * @return Pair(accessToken, refreshToken)
     */
    private fun generateTokens(userId: Long): Pair<String, String> {
        val accessToken = jwtTokenProvider.generateAccessToken(userId)
        val refreshToken = jwtTokenProvider.generateRefreshToken(userId)

        // 기존 RefreshToken 삭제 후 새로 저장
        refreshTokenRepository.deleteByUserId(userId)

        val refreshTokenEntity = RefreshToken(
            userId = userId,
            token = refreshToken,
            expiresAt = LocalDateTime.now().plusDays(7)
        )
        refreshTokenRepository.save(refreshTokenEntity)

        return Pair(accessToken, refreshToken)
    }
}