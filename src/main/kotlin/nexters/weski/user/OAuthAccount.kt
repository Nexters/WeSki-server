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
@Table(name = "oauth_accounts")
data class OAuthAccount(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = ForeignKey(name = "fk_oauth_user"))
    val user: User,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    val provider: OAuthProvider,

    @Column(nullable = false, length = 100, name = "provider_id")
    val providerId: String,

    @Column(nullable = true, length = 100)
    var email: String? = null,

    @Column(nullable = true, length = 500, name = "apple_auth_code")
    var appleAuthCode: String? = null

) : BaseEntity()

enum class OAuthProvider {
    KAKAO,
    APPLE
}
