package nexters.weski.user

import org.springframework.data.jpa.repository.JpaRepository


interface DeviceAccountRepository : JpaRepository<DeviceAccount, Long> {

    // deviceId로 기존 사용자 찾기 (계정 통합 로직)
    fun findByDeviceId(deviceId: String): DeviceAccount?

    // 사용자의 모든 디바이스 조회
    fun findByUserId(userId: Long): List<DeviceAccount>

    // 특정 사용자의 특정 디바이스 확인
    fun existsByUserIdAndDeviceId(userId: Long, deviceId: String): Boolean

    // 디바이스가 이미 등록되어 있는지 확인
    fun existsByDeviceId(deviceId: String): Boolean

    // 디바이스 ID로 삭제 (로그아웃 시)
    fun deleteByDeviceId(deviceId: String): Long

    // 사용자의 특정 타입 디바이스들 조회
    fun findByUserIdAndDeviceType(userId: Long, deviceType: DeviceType): List<DeviceAccount>

    // 디바이스 타입별 수 통계
    fun countByDeviceType(deviceType: DeviceType): Long

    // 특정 사용자의 모든 디바이스 삭제
    fun deleteByUserId(userId: Long)

    // 특정 디바이스 타입의 모든 계정 조회 (관리자용)
    fun findByDeviceType(deviceType: DeviceType): List<DeviceAccount>
}
