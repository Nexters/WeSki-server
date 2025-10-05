package nexters.weski.user

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.ForeignKey
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import nexters.weski.common.BaseEntity

@Entity
@Table(name = "device_accounts")
data class DeviceAccount(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = ForeignKey(name = "fk_device_user"))
    val user: User,

    @Column(nullable = false, unique = true, length = 100, name = "device_id")
    val deviceId: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, name = "device_type")
    val deviceType: DeviceType

) : BaseEntity()

enum class DeviceType {
    IOS,
    ANDROID,
    WEB
}
