package rommmmaha.learning_platform_client.domain.auth

import kotlin.test.Test
import kotlin.test.assertEquals
import rommmmaha.learning_platform_client.data.auth.AuthSession

class AuthMapperTest {

  @Test
  fun sessionToUser_mapsUserFields() {
    val session = AuthSession(
      accessToken = "access",
      refreshToken = "refresh",
      expiresAtEpochMs = 123456,
      userId = "user-7",
      email = "student@example.com",
      displayName = "Student",
    )

    val user = session.toUser()

    assertEquals("user-7", user.id)
    assertEquals("student@example.com", user.email)
    assertEquals("Student", user.displayName)
  }
}
