package nexters.weski.user

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime

@Tag(name = "Admin 사용자 관리 API", description = "관리자용 사용자 CRUD 및 관리 작업")
@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin(origins = ["http://localhost:3000", "http://localhost:5173"]) // React 개발 서버용
class AdminUserController(
    private val adminUserService: AdminUserService,
) {
    @Operation(summary = "모든 사용자 목록 조회 (페이징)", description = "관리자가 볼 수 있는 모든 사용자 목록을 페이징으로 조회합니다")
    @GetMapping
    fun getAllUsers(
        @Parameter(description = "페이지 번호 (0부터 시작)", example = "0")
        @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기", example = "20")
        @RequestParam(defaultValue = "20") size: Int,
        @Parameter(description = "정렬 기준", example = "createdAt")
        @RequestParam(defaultValue = "createdAt") sort: String,
        @Parameter(description = "정렬 방향", example = "desc")
        @RequestParam(defaultValue = "desc") direction: String,
    ): ResponseEntity<ApiResponse<Page<AdminUserResponse>>> {
        val sortDirection = if (direction.lowercase() == "desc") Sort.Direction.DESC else Sort.Direction.ASC
        val pageable: Pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort))
        val users = adminUserService.getAllUsers(pageable)
        return ResponseEntity.ok(
            ApiResponse.success("사용자 목록을 성공적으로 조회했습니다", users)
        )
    }

    @Operation(summary = "상태별 사용자 조회", description = "특정 계정 상태의 사용자들을 조회합니다")
    @GetMapping("/status/{status}")
    fun getUsersByStatus(
        @Parameter(description = "계정 상태", example = "ACTIVE")
        @PathVariable status: AccountStatus,
    ): ResponseEntity<ApiResponse<List<AdminUserResponse>>> {
        val users = adminUserService.getUsersByStatus(status)
        return ResponseEntity.ok(
            ApiResponse.success("${status.name} 상태 사용자 목록을 성공적으로 조회했습니다", users)
        )
    }

    @Operation(summary = "특정 사용자 상세 조회", description = "관리자용 상세한 사용자 정보를 조회합니다")
    @GetMapping("/{userId}")
    fun getUserDetail(
        @Parameter(description = "사용자 ID", example = "1")
        @PathVariable userId: Long,
    ): ResponseEntity<ApiResponse<AdminUserDetailResponse>> {
        val userDetail = adminUserService.getUserDetail(userId)
        return ResponseEntity.ok(
            ApiResponse.success("사용자 상세 정보를 성공적으로 조회했습니다", userDetail)
        )
    }

    @Operation(summary = "사용자 상태 변경", description = "사용자의 계정 상태를 변경합니다")
    @PutMapping("/{userId}/status")
    fun updateUserStatus(
        @Parameter(description = "사용자 ID", example = "1")
        @PathVariable userId: Long,
        @Valid @RequestBody request: UpdateUserStatusRequest,
    ): ResponseEntity<ApiResponse<AdminUserResponse>> {
        val updatedUser = adminUserService.updateUserStatus(userId, request.status)
        return ResponseEntity.ok(
            ApiResponse.success("사용자 상태가 성공적으로 변경되었습니다", updatedUser)
        )
    }

    @Operation(summary = "사용자 강제 탈퇴", description = "관리자가 사용자를 강제로 탈퇴시킵니다")
    @DeleteMapping("/{userId}/force")
    fun forceDeleteUser(
        @Parameter(description = "사용자 ID", example = "1")
        @PathVariable userId: Long,
        @RequestBody(required = false) request: ForceDeleteUserRequest?,
    ): ResponseEntity<ApiResponse<Unit>> {
        adminUserService.forceDeleteUser(userId, request?.reason ?: "관리자에 의한 강제 탈퇴")
        return ResponseEntity.ok(
            ApiResponse.success<Unit>("사용자가 성공적으로 강제 탈퇴 처리되었습니다")
        )
    }

    @Operation(summary = "탈퇴 사용자 복구", description = "탈퇴한 사용자를 활성 상태로 복구합니다")
    @PostMapping("/{userId}/restore")
    fun restoreUser(
        @Parameter(description = "사용자 ID", example = "1")
        @PathVariable userId: Long,
    ): ResponseEntity<ApiResponse<AdminUserResponse>> {
        val restoredUser = adminUserService.restoreUser(userId)
        return ResponseEntity.ok(
            ApiResponse.success("사용자가 성공적으로 복구되었습니다", restoredUser)
        )
    }

    @Operation(summary = "OAuth 계정 강제 해제", description = "사용자의 특정 OAuth 계정을 강제로 해제합니다")
    @DeleteMapping("/{userId}/oauth/{provider}")
    fun forceUnlinkOAuthAccount(
        @Parameter(description = "사용자 ID", example = "1")
        @PathVariable userId: Long,
        @Parameter(description = "OAuth 제공자", example = "KAKAO")
        @PathVariable provider: OAuthProvider,
    ): ResponseEntity<ApiResponse<Unit>> {
        adminUserService.forceUnlinkOAuthAccount(userId, provider)
        return ResponseEntity.ok(
            ApiResponse.success<Unit>("${provider.name} 계정이 성공적으로 해제되었습니다")
        )
    }

    @Operation(summary = "디바이스 계정 강제 해제", description = "사용자의 특정 디바이스 계정을 강제로 해제합니다")
    @DeleteMapping("/{userId}/device/{deviceId}")
    fun forceUnlinkDeviceAccount(
        @Parameter(description = "사용자 ID", example = "1")
        @PathVariable userId: Long,
        @Parameter(description = "디바이스 ID", example = "device_12345")
        @PathVariable deviceId: String,
    ): ResponseEntity<ApiResponse<Unit>> {
        adminUserService.forceUnlinkDeviceAccount(userId, deviceId)
        return ResponseEntity.ok(
            ApiResponse.success<Unit>("디바이스 계정이 성공적으로 해제되었습니다")
        )
    }

    @Operation(summary = "사용자 통계 조회", description = "전체 사용자에 대한 통계 정보를 조회합니다")
    @GetMapping("/statistics")
    fun getUserStatistics(): ResponseEntity<ApiResponse<AdminUserStatisticsResponse>> {
        val statistics = adminUserService.getUserStatistics()
        return ResponseEntity.ok(
            ApiResponse.success("사용자 통계 정보를 성공적으로 조회했습니다", statistics)
        )
    }

    @Operation(summary = "닉네임으로 사용자 검색", description = "닉네임으로 사용자를 검색합니다")
    @GetMapping("/search/nickname")
    fun searchUsersByNickname(
        @Parameter(description = "검색할 닉네임", example = "스키")
        @RequestParam nickname: String,
    ): ResponseEntity<ApiResponse<List<AdminUserResponse>>> {
        val users = adminUserService.searchUsersByNickname(nickname)
        return ResponseEntity.ok(
            ApiResponse.success("닉네임 검색 결과를 성공적으로 조회했습니다", users)
        )
    }

    @Operation(summary = "이메일로 사용자 검색", description = "이메일로 사용자를 검색합니다")
    @GetMapping("/search/email")
    fun searchUsersByEmail(
        @Parameter(description = "검색할 이메일", example = "user@example.com")
        @RequestParam email: String,
    ): ResponseEntity<ApiResponse<List<AdminUserResponse>>> {
        val users = adminUserService.searchUsersByEmail(email)
        return ResponseEntity.ok(
            ApiResponse.success("이메일 검색 결과를 성공적으로 조회했습니다", users)
        )
    }

    @Operation(summary = "기간별 가입자 조회", description = "특정 기간 내에 가입한 사용자들을 조회합니다")
    @GetMapping("/search/period")
    fun getUsersRegisteredBetween(
        @Parameter(description = "시작 날짜 (ISO 형식)", example = "2024-01-01T00:00:00")
        @RequestParam startDate: String,
        @Parameter(description = "종료 날짜 (ISO 형식)", example = "2024-12-31T23:59:59")
        @RequestParam endDate: String,
    ): ResponseEntity<ApiResponse<List<AdminUserResponse>>> {
        val startDateTime = LocalDateTime.parse(startDate)
        val endDateTime = LocalDateTime.parse(endDate)
        val users = adminUserService.getUsersRegisteredBetween(startDateTime, endDateTime)
        return ResponseEntity.ok(
            ApiResponse.success("기간별 가입자 조회 결과를 성공적으로 조회했습니다", users)
        )
    }
}