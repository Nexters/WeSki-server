package nexters.weski.user

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull

/**
 * Admin용 사용자 상태 변경 요청 DTO
 */
@Schema(description = "사용자 상태 변경 요청 DTO")
data class UpdateUserStatusRequest(
    @field:NotNull(message = "계정 상태는 필수입니다")
    @Schema(description = "변경할 계정 상태", example = "INACTIVE")
    val status: AccountStatus,
)

/**
 * Admin용 사용자 강제 탈퇴 요청 DTO
 */
@Schema(description = "사용자 강제 탈퇴 요청 DTO")
data class ForceDeleteUserRequest(
    @Schema(description = "탈퇴 사유", example = "약관 위반")
    val reason: String? = null,
)

/**
 * Admin용 사용자 목록 응답 DTO
 */
@Schema(description = "Admin용 사용자 목록 응답 DTO")
data class AdminUserResponse(
    @Schema(description = "사용자 ID", example = "1")
    val userId: Long,

    @Schema(description = "닉네임", example = "스키러버")
    val nickname: String,

    @Schema(description = "프로필 이미지 URL", example = "https://example.com/profile.jpg")
    val profileImageUrl: String?,

    @Schema(description = "계정 상태", example = "ACTIVE")
    val status: String,

    @Schema(description = "연동된 OAuth 계정 수", example = "2")
    val oauthAccountCount: Int,

    @Schema(description = "등록된 디바이스 수", example = "3")
    val deviceAccountCount: Int,

    @Schema(description = "생성일시", example = "2024-01-01T10:00:00")
    val createdAt: String,

    @Schema(description = "수정일시", example = "2024-01-01T10:00:00")
    val updatedAt: String,
) {
    companion object {
        fun fromEntity(
            user: User,
            oauthAccounts: List<OAuthAccount>,
            deviceAccounts: List<DeviceAccount>,
        ): AdminUserResponse =
            AdminUserResponse(
                userId = user.id!!,
                nickname = user.nickname,
                profileImageUrl = user.profileImageUrl,
                status = user.status.name,
                oauthAccountCount = oauthAccounts.size,
                deviceAccountCount = deviceAccounts.size,
                createdAt = user.createdAt.toString(),
                updatedAt = user.updatedAt.toString()
            )
    }
}

/**
 * Admin용 사용자 상세 응답 DTO
 */
@Schema(description = "Admin용 사용자 상세 응답 DTO")
data class AdminUserDetailResponse(
    @Schema(description = "사용자 ID", example = "1")
    val userId: Long,

    @Schema(description = "닉네임", example = "스키러버")
    val nickname: String,

    @Schema(description = "프로필 이미지 URL", example = "https://example.com/profile.jpg")
    val profileImageUrl: String?,

    @Schema(description = "계정 상태", example = "ACTIVE")
    val status: String,

    @Schema(description = "연동된 OAuth 계정 목록")
    val oauthAccounts: List<AdminOAuthAccountDto>,

    @Schema(description = "등록된 디바이스 목록")
    val deviceAccounts: List<AdminDeviceAccountDto>,

    @Schema(description = "생성일시", example = "2024-01-01T10:00:00")
    val createdAt: String,

    @Schema(description = "수정일시", example = "2024-01-01T10:00:00")
    val updatedAt: String,
) {
    companion object {
        fun fromEntity(
            user: User,
            oauthAccounts: List<OAuthAccount>,
            deviceAccounts: List<DeviceAccount>,
        ): AdminUserDetailResponse =
            AdminUserDetailResponse(
                userId = user.id!!,
                nickname = user.nickname,
                profileImageUrl = user.profileImageUrl,
                status = user.status.name,
                oauthAccounts = oauthAccounts.map { AdminOAuthAccountDto.fromEntity(it) },
                deviceAccounts = deviceAccounts.map { AdminDeviceAccountDto.fromEntity(it) },
                createdAt = user.createdAt.toString(),
                updatedAt = user.updatedAt.toString()
            )
    }
}

/**
 * Admin용 OAuth 계정 정보 DTO (더 상세한 정보 포함)
 */
@Schema(description = "Admin용 OAuth 계정 정보 DTO")
data class AdminOAuthAccountDto(
    @Schema(description = "OAuth 계정 ID", example = "1")
    val id: Long,

    @Schema(description = "OAuth 제공자", example = "KAKAO")
    val provider: String,

    @Schema(description = "제공자 사용자 ID", example = "kakao_123456789")
    val providerId: String,

    @Schema(description = "이메일", example = "user@example.com")
    val email: String?,

    @Schema(description = "Apple AuthCode 보유 여부", example = "true")
    val hasAppleAuthCode: Boolean,

    @Schema(description = "연동일시", example = "2024-01-01T10:00:00")
    val createdAt: String,

    @Schema(description = "수정일시", example = "2024-01-01T10:00:00")
    val updatedAt: String,
) {
    companion object {
        fun fromEntity(oauthAccount: OAuthAccount): AdminOAuthAccountDto =
            AdminOAuthAccountDto(
                id = oauthAccount.id!!,
                provider = oauthAccount.provider.name,
                providerId = oauthAccount.providerId,
                email = oauthAccount.email,
                hasAppleAuthCode = !oauthAccount.appleAuthCode.isNullOrBlank(),
                createdAt = oauthAccount.createdAt.toString(),
                updatedAt = oauthAccount.updatedAt.toString()
            )
    }
}

/**
 * Admin용 디바이스 계정 정보 DTO
 */
@Schema(description = "Admin용 디바이스 계정 정보 DTO")
data class AdminDeviceAccountDto(
    @Schema(description = "디바이스 계정 ID", example = "1")
    val id: Long,

    @Schema(description = "디바이스 ID", example = "device_12345")
    val deviceId: String,

    @Schema(description = "디바이스 타입", example = "IOS")
    val deviceType: String,

    @Schema(description = "등록일시", example = "2024-01-01T10:00:00")
    val createdAt: String,

    @Schema(description = "수정일시", example = "2024-01-01T10:00:00")
    val updatedAt: String,
) {
    companion object {
        fun fromEntity(deviceAccount: DeviceAccount): AdminDeviceAccountDto =
            AdminDeviceAccountDto(
                id = deviceAccount.id!!,
                deviceId = deviceAccount.deviceId,
                deviceType = deviceAccount.deviceType.name,
                createdAt = deviceAccount.createdAt.toString(),
                updatedAt = deviceAccount.updatedAt.toString()
            )
    }
}

/**
 * Admin용 사용자 통계 응답 DTO
 */
@Schema(description = "사용자 통계 정보 DTO")
data class AdminUserStatisticsResponse(
    @Schema(description = "전체 사용자 수", example = "1000")
    val totalUsers: Long,

    @Schema(description = "활성 사용자 수", example = "800")
    val activeUsers: Long,

    @Schema(description = "비활성 사용자 수", example = "150")
    val inactiveUsers: Long,

    @Schema(description = "탈퇴 사용자 수", example = "50")
    val deletedUsers: Long,

    @Schema(description = "전체 OAuth 계정 수", example = "1200")
    val totalOAuthAccounts: Long,

    @Schema(description = "카카오 계정 수", example = "700")
    val kakaoAccounts: Long,

    @Schema(description = "애플 계정 수", example = "500")
    val appleAccounts: Long,

    @Schema(description = "전체 디바이스 계정 수", example = "1500")
    val totalDeviceAccounts: Long,

    @Schema(description = "iOS 디바이스 수", example = "600")
    val iosDevices: Long,

    @Schema(description = "Android 디바이스 수", example = "800")
    val androidDevices: Long,

    @Schema(description = "Web 디바이스 수", example = "100")
    val webDevices: Long,
)

/**
 * Admin용 사용자 검색 조건 DTO
 */
@Schema(description = "사용자 검색 조건 DTO")
data class UserSearchRequest(
    @Schema(description = "닉네임 검색어", example = "스키")
    val nickname: String? = null,

    @Schema(description = "이메일 검색어", example = "user@example.com")
    val email: String? = null,

    @Schema(description = "계정 상태 필터", example = "ACTIVE")
    val status: AccountStatus? = null,

    @Schema(description = "OAuth 제공자 필터", example = "KAKAO")
    val oauthProvider: OAuthProvider? = null,

    @Schema(description = "디바이스 타입 필터", example = "IOS")
    val deviceType: DeviceType? = null,

    @Schema(description = "검색 시작일", example = "2024-01-01T00:00:00")
    val startDate: String? = null,

    @Schema(description = "검색 종료일", example = "2024-12-31T23:59:59")
    val endDate: String? = null,
)