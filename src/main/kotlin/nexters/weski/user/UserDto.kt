package nexters.weski.user

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime

/**
 * 소셜 로그인/회원가입 요청 DTO
 */
@Schema(description = "소셜 로그인/회원가입 요청 DTO")
data class SocialLoginRequest(
    @field:NotNull(message = "OAuth 제공자는 필수입니다")
    @Schema(description = "OAuth 제공자", example = "KAKAO")
    val provider: OAuthProvider,

    @field:NotBlank(message = "제공자 ID는 필수입니다")
    @Schema(description = "OAuth 제공자의 사용자 ID", example = "kakao_123456789")
    val providerId: String,

    @Schema(description = "이메일", example = "user@example.com")
    val email: String? = null,

    @field:NotBlank(message = "닉네임은 필수입니다")
    @Schema(description = "사용자 닉네임", example = "스키러버")
    val nickname: String,

    @Schema(description = "프로필 이미지 URL", example = "https://example.com/profile.jpg")
    val profileImageUrl: String? = null,

    @field:NotBlank(message = "디바이스 ID는 필수입니다")
    @Schema(description = "디바이스 ID", example = "device_12345")
    val deviceId: String,

    @field:NotNull(message = "디바이스 타입은 필수입니다")
    @Schema(description = "디바이스 타입", example = "IOS")
    val deviceType: DeviceType,

    @Schema(description = "Apple AuthCode (Apple 로그인 시만)", example = "apple_auth_code_12345")
    val appleAuthCode: String? = null,
)

/**
 * 디바이스 로그인 요청 DTO
 */
@Schema(description = "디바이스 로그인 요청 DTO")
data class DeviceLoginRequest(
    @field:NotBlank(message = "디바이스 ID는 필수입니다")
    @Schema(description = "디바이스 ID", example = "device_12345")
    val deviceId: String,

    @field:NotNull(message = "디바이스 타입은 필수입니다")
    @Schema(description = "디바이스 타입", example = "ANDROID")
    val deviceType: DeviceType,

    @Schema(description = "사용자 닉네임", example = "익명사용자")
    val nickname: String? = null,
)

/**
 * 프로필 수정 요청 DTO
 */
@Schema(description = "프로필 수정 요청 DTO")
data class UpdateProfileRequest(
    @Schema(description = "닉네임", example = "새로운닉네임")
    val nickname: String? = null,

    @Schema(description = "프로필 이미지 URL", example = "https://example.com/new_profile.jpg")
    val profileImageUrl: String? = null,
)

/**
 * 소셜 계정 연동 요청 DTO
 */
@Schema(description = "소셜 계정 연동 요청 DTO")
data class LinkOAuthRequest(
    @field:NotNull(message = "OAuth 제공자는 필수입니다")
    @Schema(description = "OAuth 제공자", example = "APPLE")
    val provider: OAuthProvider,

    @field:NotBlank(message = "제공자 ID는 필수입니다")
    @Schema(description = "OAuth 제공자의 사용자 ID", example = "apple_123456789")
    val providerId: String,

    @Schema(description = "이메일", example = "user@apple.com")
    val email: String? = null,

    @Schema(description = "Apple AuthCode (Apple 로그인 시만)", example = "apple_auth_code_12345")
    val appleAuthCode: String? = null,
)

/**
 * 로그인/회원가입 응답 DTO
 */
@Schema(description = "로그인/회원가입 응답 DTO")
data class UserLoginResponse(
    @Schema(description = "사용자 ID", example = "1")
    val userId: Long,

    @Schema(description = "닉네임", example = "스키러버")
    val nickname: String,

    @Schema(description = "프로필 이미지 URL", example = "https://example.com/profile.jpg")
    val profileImageUrl: String?,

    @Schema(description = "계정 상태", example = "ACTIVE")
    val status: String,

    @Schema(description = "신규 가입 여부", example = "false")
    val isNewUser: Boolean,

    @Schema(description = "생성일시", example = "2024-01-01T10:00:00")
    val createdAt: String,

    @Schema(description = "액세스 토큰", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    val accessToken: String,

    @Schema(description = "리프레시 토큰", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    val refreshToken: String
) {
    companion object {
        fun fromExistingUser(
            user: User,
            isNewUser: Boolean,
            accessToken: String,
            refreshToken: String
        ): UserLoginResponse =
            UserLoginResponse(
                userId = user.id!!,
                nickname = user.nickname,
                profileImageUrl = user.profileImageUrl,
                status = user.status.name,
                isNewUser = isNewUser,
                createdAt = user.createdAt.toString(),
                accessToken = accessToken,
                refreshToken = refreshToken
            )
    }
}

/**
 * 사용자 프로필 응답 DTO
 */
@Schema(description = "사용자 프로필 응답 DTO")
data class UserProfileResponse(
    @Schema(description = "사용자 ID", example = "1")
    val userId: Long,

    @Schema(description = "닉네임", example = "스키러버")
    val nickname: String,

    @Schema(description = "프로필 이미지 URL", example = "https://example.com/profile.jpg")
    val profileImageUrl: String?,

    @Schema(description = "계정 상태", example = "ACTIVE")
    val status: String,

    @Schema(description = "연동된 OAuth 계정 목록")
    val oauthAccounts: List<OAuthAccountDto>,

    @Schema(description = "등록된 디바이스 목록")
    val deviceAccounts: List<DeviceAccountDto>,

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
        ): UserProfileResponse =
            UserProfileResponse(
                userId = user.id!!,
                nickname = user.nickname,
                profileImageUrl = user.profileImageUrl,
                status = user.status.name,
                oauthAccounts = oauthAccounts.map { OAuthAccountDto.fromEntity(it) },
                deviceAccounts = deviceAccounts.map { DeviceAccountDto.fromEntity(it) },
                createdAt = user.createdAt.toString(),
                updatedAt = user.updatedAt.toString()
            )
    }
}

/**
 * OAuth 계정 정보 DTO
 */
@Schema(description = "OAuth 계정 정보 DTO")
data class OAuthAccountDto(
    @Schema(description = "OAuth 제공자", example = "KAKAO")
    val provider: String,

    @Schema(description = "이메일", example = "user@example.com")
    val email: String?,

    @Schema(description = "연동일시", example = "2024-01-01T10:00:00")
    val createdAt: String,
) {
    companion object {
        fun fromEntity(oauthAccount: OAuthAccount): OAuthAccountDto =
            OAuthAccountDto(
                provider = oauthAccount.provider.name,
                email = oauthAccount.email,
                createdAt = oauthAccount.createdAt.toString()
            )
    }
}

/**
 * 디바이스 계정 정보 DTO
 */
@Schema(description = "디바이스 계정 정보 DTO")
data class DeviceAccountDto(
    @Schema(description = "디바이스 ID", example = "device_12345")
    val deviceId: String,

    @Schema(description = "디바이스 타입", example = "IOS")
    val deviceType: String,

    @Schema(description = "등록일시", example = "2024-01-01T10:00:00")
    val createdAt: String,
) {
    companion object {
        fun fromEntity(deviceAccount: DeviceAccount): DeviceAccountDto =
            DeviceAccountDto(
                deviceId = deviceAccount.deviceId,
                deviceType = deviceAccount.deviceType.name,
                createdAt = deviceAccount.createdAt.toString()
            )
    }
}

/**
 * 공통 API 응답 DTO (재사용)
 */
@Schema(description = "API 응답 DTO")
data class ApiResponse<T>(
    @Schema(description = "성공 여부", example = "true")
    val success: Boolean,
    @Schema(description = "응답 메시지", example = "성공적으로 처리되었습니다")
    val message: String,
    @Schema(description = "응답 데이터")
    val data: T? = null,
) {
    companion object {
        fun <T> success(
            message: String,
            data: T? = null,
        ): ApiResponse<T> = ApiResponse(true, message, data)

        fun <T> error(message: String): ApiResponse<T> = ApiResponse(false, message)
    }
}