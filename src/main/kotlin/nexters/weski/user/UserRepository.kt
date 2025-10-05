package nexters.weski.user

import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<User, Long> {

    // 특정 상태의 사용자들 조회 (관리자 기능)
    fun findByStatus(status: AccountStatus): List<User>

    // 사용자 ID와 상태로 존재 여부 확인 (활성 사용자 검증)
    fun existsByIdAndStatus(id: Long, status: AccountStatus): Boolean

    // 닉네임으로 사용자 검색 (부분 일치, 대소문자 무시)
    fun findByNicknameContainingIgnoreCase(nickname: String): List<User>

    // 특정 기간 내 생성된 사용자 조회
    fun findByCreatedAtBetween(startDate: java.time.LocalDateTime, endDate: java.time.LocalDateTime): List<User>

    // 사용자 수 통계 (상태별)
    fun countByStatus(status: AccountStatus): Long
}
