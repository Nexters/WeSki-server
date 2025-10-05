package nexters.weski.user

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class AdminUserService(
    private val userRepository: UserRepository,
    private val oauthAccountRepository: OAuthAccountRepository,
    private val deviceAccountRepository: DeviceAccountRepository,
) {
    /**
     * 모든 사용자 조회 (관리자용 - 페이징)
     */
    @Transactional(readOnly = true)
    fun getAllUsers(pageable: Pageable): Page<AdminUserResponse> {
        return userRepository.findAll(pageable)
            .map { user ->
                val oauthAccounts = oauthAccountRepository.findByUserId(user.id!!)
                val deviceAccounts = deviceAccountRepository.findByUserId(user.id!!)
                AdminUserResponse.fromEntity(user, oauthAccounts, deviceAccounts)
            }
    }

    /**
     * 특정 상태의 사용자들 조회
     */
    @Transactional(readOnly = true)
    fun getUsersByStatus(status: AccountStatus): List<AdminUserResponse> {
        return userRepository.findByStatus(status)
            .map { user ->
                val oauthAccounts = oauthAccountRepository.findByUserId(user.id!!)
                val deviceAccounts = deviceAccountRepository.findByUserId(user.id!!)
                AdminUserResponse.fromEntity(user, oauthAccounts, deviceAccounts)
            }
    }

    /**
     * 특정 사용자 상세 조회 (관리자용)
     */
    @Transactional(readOnly = true)
    fun getUserDetail(userId: Long): AdminUserDetailResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다: $userId") }

        val oauthAccounts = oauthAccountRepository.findByUserId(userId)
        val deviceAccounts = deviceAccountRepository.findByUserId(userId)

        return AdminUserDetailResponse.fromEntity(user, oauthAccounts, deviceAccounts)
    }

    /**
     * 사용자 상태 변경 (관리자용)
     */
    fun updateUserStatus(userId: Long, status: AccountStatus): AdminUserResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다: $userId") }

        user.status = status
        val updatedUser = userRepository.save(user)

        val oauthAccounts = oauthAccountRepository.findByUserId(userId)
        val deviceAccounts = deviceAccountRepository.findByUserId(userId)

        return AdminUserResponse.fromEntity(updatedUser, oauthAccounts, deviceAccounts)
    }

    /**
     * 사용자 강제 탈퇴 (관리자용)
     */
    fun forceDeleteUser(userId: Long, reason: String) {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다: $userId") }

        if (user.status == AccountStatus.DELETED) {
            throw IllegalStateException("이미 탈퇴한 사용자입니다")
        }

        // TODO: 탈퇴 사유 로깅 기능 추가 고려 - reason: $reason
        user.status = AccountStatus.DELETED
        userRepository.save(user)
    }

    /**
     * 탈퇴한 사용자 복구 (관리자용)
     */
    fun restoreUser(userId: Long): AdminUserResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다: $userId") }

        if (user.status != AccountStatus.DELETED) {
            throw IllegalStateException("탈퇴하지 않은 사용자입니다")
        }

        user.status = AccountStatus.ACTIVE
        val restoredUser = userRepository.save(user)

        val oauthAccounts = oauthAccountRepository.findByUserId(userId)
        val deviceAccounts = deviceAccountRepository.findByUserId(userId)

        return AdminUserResponse.fromEntity(restoredUser, oauthAccounts, deviceAccounts)
    }

    /**
     * 특정 사용자의 OAuth 계정 강제 해제 (관리자용)
     */
    fun forceUnlinkOAuthAccount(userId: Long, provider: OAuthProvider) {
        userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다: $userId") }

        val oauthAccount = oauthAccountRepository.findByUserIdAndProvider(userId, provider)
            ?: throw IllegalArgumentException("연동된 ${provider.name} 계정을 찾을 수 없습니다")

        oauthAccountRepository.delete(oauthAccount)
    }

    /**
     * 특정 사용자의 디바이스 계정 강제 해제 (관리자용)
     */
    fun forceUnlinkDeviceAccount(userId: Long, deviceId: String) {
        userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다: $userId") }

        val deviceAccount = deviceAccountRepository.findByDeviceId(deviceId)
            ?: throw IllegalArgumentException("디바이스 계정을 찾을 수 없습니다: $deviceId")

        if (deviceAccount.user.id != userId) {
            throw IllegalArgumentException("해당 사용자의 디바이스가 아닙니다")
        }

        deviceAccountRepository.delete(deviceAccount)
    }

    /**
     * 사용자 통계 정보 조회 (관리자용)
     */
    @Transactional(readOnly = true)
    fun getUserStatistics(): AdminUserStatisticsResponse {
        val totalUsers = userRepository.count()
        val activeUsers = userRepository.countByStatus(AccountStatus.ACTIVE)
        val inactiveUsers = userRepository.countByStatus(AccountStatus.INACTIVE)
        val deletedUsers = userRepository.countByStatus(AccountStatus.DELETED)

        val totalOAuthAccounts = oauthAccountRepository.count()
        val kakaoAccounts = oauthAccountRepository.countByProvider(OAuthProvider.KAKAO)
        val appleAccounts = oauthAccountRepository.countByProvider(OAuthProvider.APPLE)

        val totalDeviceAccounts = deviceAccountRepository.count()
        val iosDevices = deviceAccountRepository.countByDeviceType(DeviceType.IOS)
        val androidDevices = deviceAccountRepository.countByDeviceType(DeviceType.ANDROID)
        val webDevices = deviceAccountRepository.countByDeviceType(DeviceType.WEB)

        return AdminUserStatisticsResponse(
            totalUsers = totalUsers,
            activeUsers = activeUsers,
            inactiveUsers = inactiveUsers,
            deletedUsers = deletedUsers,
            totalOAuthAccounts = totalOAuthAccounts,
            kakaoAccounts = kakaoAccounts,
            appleAccounts = appleAccounts,
            totalDeviceAccounts = totalDeviceAccounts,
            iosDevices = iosDevices,
            androidDevices = androidDevices,
            webDevices = webDevices
        )
    }

    /**
     * 닉네임으로 사용자 검색 (관리자용)
     */
    @Transactional(readOnly = true)
    fun searchUsersByNickname(nickname: String): List<AdminUserResponse> {
        return userRepository.findByNicknameContainingIgnoreCase(nickname)
            .map { user ->
                val oauthAccounts = oauthAccountRepository.findByUserId(user.id!!)
                val deviceAccounts = deviceAccountRepository.findByUserId(user.id!!)
                AdminUserResponse.fromEntity(user, oauthAccounts, deviceAccounts)
            }
    }

    /**
     * 이메일로 사용자 검색 (관리자용)
     */
    @Transactional(readOnly = true)
    fun searchUsersByEmail(email: String): List<AdminUserResponse> {
        return oauthAccountRepository.findByEmail(email)
            .map { oauthAccount ->
                val user = oauthAccount.user
                val allOAuthAccounts = oauthAccountRepository.findByUserId(user.id!!)
                val deviceAccounts = deviceAccountRepository.findByUserId(user.id!!)
                AdminUserResponse.fromEntity(user, allOAuthAccounts, deviceAccounts)
            }
            .distinctBy { it.userId } // 중복 제거
    }

    /**
     * 특정 기간 내 가입한 사용자 조회 (관리자용)
     */
    @Transactional(readOnly = true)
    fun getUsersRegisteredBetween(
        startDate: java.time.LocalDateTime,
        endDate: java.time.LocalDateTime
    ): List<AdminUserResponse> {
        return userRepository.findByCreatedAtBetween(startDate, endDate)
            .map { user ->
                val oauthAccounts = oauthAccountRepository.findByUserId(user.id!!)
                val deviceAccounts = deviceAccountRepository.findByUserId(user.id!!)
                AdminUserResponse.fromEntity(user, oauthAccounts, deviceAccounts)
            }
    }
}