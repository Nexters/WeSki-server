package nexters.weski.user

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "사용자 API", description = "사용자 인증, 프로필 관리 및 계정 연동 API")
@RestController
@RequestMapping("/api/users")
class UserController(
    private val userService: UserService,
) {
    @Operation(summary = "소셜 로그인/회원가입", description = "OAuth 제공자를 통한 로그인 또는 회원가입을 수행합니다")
    @PostMapping("/auth/social")
    fun socialLogin(
        @Valid @RequestBody request: SocialLoginRequest,
    ): ResponseEntity<ApiResponse<UserLoginResponse>> {
        val response = userService.loginOrSignup(
            provider = request.provider,
            providerId = request.providerId,
            email = request.email,
            nickname = request.nickname,
            profileImageUrl = request.profileImageUrl,
            deviceId = request.deviceId,
            deviceType = request.deviceType,
            appleAuthCode = request.appleAuthCode
        )
        return ResponseEntity.ok(
            ApiResponse.success("로그인이 성공적으로 처리되었습니다", response)
        )
    }

    @Operation(summary = "디바이스 로그인", description = "디바이스 기반 로그인 또는 회원가입을 수행합니다")
    @PostMapping("/auth/device")
    fun deviceLogin(
        @Valid @RequestBody request: DeviceLoginRequest,
    ): ResponseEntity<ApiResponse<UserLoginResponse>> {
        val response = userService.deviceLogin(
            deviceId = request.deviceId,
            deviceType = request.deviceType,
            nickname = request.nickname
        )
        return ResponseEntity.ok(
            ApiResponse.success("디바이스 로그인이 성공적으로 처리되었습니다", response)
        )
    }

    @Operation(summary = "사용자 프로필 조회", description = "현재 사용자의 프로필 정보를 조회합니다")
    @GetMapping("/{userId}/profile")
    fun getUserProfile(
        @Parameter(description = "사용자 ID", example = "1")
        @PathVariable userId: Long,
    ): ResponseEntity<ApiResponse<UserProfileResponse>> {
        val profile = userService.getUserProfile(userId)
        return ResponseEntity.ok(
            ApiResponse.success("프로필 정보를 성공적으로 조회했습니다", profile)
        )
    }

    @Operation(summary = "사용자 프로필 수정", description = "사용자의 프로필 정보를 수정합니다")
    @PutMapping("/{userId}/profile")
    fun updateUserProfile(
        @Parameter(description = "사용자 ID", example = "1")
        @PathVariable userId: Long,
        @Valid @RequestBody request: UpdateProfileRequest,
    ): ResponseEntity<ApiResponse<UserProfileResponse>> {
        val updatedProfile = userService.updateUserProfile(
            userId = userId,
            nickname = request.nickname,
            profileImageUrl = request.profileImageUrl
        )
        return ResponseEntity.ok(
            ApiResponse.success("프로필이 성공적으로 수정되었습니다", updatedProfile)
        )
    }

    @Operation(summary = "소셜 계정 연동", description = "기존 계정에 새로운 소셜 계정을 연동합니다")
    @PostMapping("/{userId}/oauth/link")
    fun linkOAuthAccount(
        @Parameter(description = "사용자 ID", example = "1")
        @PathVariable userId: Long,
        @Valid @RequestBody request: LinkOAuthRequest,
    ): ResponseEntity<ApiResponse<Unit>> {
        userService.linkOAuthAccount(
            userId = userId,
            provider = request.provider,
            providerId = request.providerId,
            email = request.email,
            appleAuthCode = request.appleAuthCode
        )
        return ResponseEntity.ok(
            ApiResponse.success<Unit>("${request.provider.name} 계정이 성공적으로 연동되었습니다")
        )
    }

    @Operation(summary = "소셜 계정 연동 해제", description = "연동된 소셜 계정을 해제합니다")
    @DeleteMapping("/{userId}/oauth/{provider}")
    fun unlinkOAuthAccount(
        @Parameter(description = "사용자 ID", example = "1")
        @PathVariable userId: Long,
        @Parameter(description = "OAuth 제공자", example = "KAKAO")
        @PathVariable provider: OAuthProvider,
    ): ResponseEntity<ApiResponse<Unit>> {
        userService.unlinkOAuthAccount(userId, provider)
        return ResponseEntity.ok(
            ApiResponse.success<Unit>("${provider.name} 계정 연동이 성공적으로 해제되었습니다")
        )
    }

    @Operation(summary = "회원 탈퇴", description = "사용자 계정을 탈퇴 처리합니다")
    @DeleteMapping("/{userId}")
    fun withdrawUser(
        @Parameter(description = "사용자 ID", example = "1")
        @PathVariable userId: Long,
    ): ResponseEntity<ApiResponse<Unit>> {
        userService.withdrawUser(userId)
        return ResponseEntity.ok(
            ApiResponse.success<Unit>("회원 탈퇴가 성공적으로 처리되었습니다")
        )
    }
}