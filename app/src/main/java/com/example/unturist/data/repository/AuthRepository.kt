package com.example.unturist.data.repository

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import com.example.unturist.data.local.UserDao
import com.example.unturist.data.local.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface AuthRepository {
    suspend fun register(name: String, email: String, password: String): Result<UserEntity>
    suspend fun login(email: String, password: String): Result<UserEntity>
    fun getLoggedUserId(): Long?
    fun logout()
}

class LocalAuthRepository(
    private val userDao: UserDao,
    context: Context
) : AuthRepository {
    private val prefs = context.getSharedPreferences("untourist_session", Context.MODE_PRIVATE)

    override suspend fun register(
        name : String,
        email: String,
        password: String
    ) : Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val normalizedEmail = email.trim().lowercase()
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hash(password, salt)
            val user = UserEntity(
                name = name.trim(),
                email = normalizedEmail,
                passwordHash = hash,
                salt = salt
            )
            val id = userDao.insertUser(user)
            val created = user.copy(id = id)
            saveSession(id)
            Result.success(created)
        } catch (e: SQLiteConstraintException) {
            Result.failure(IllegalStateException("Já existe uma conta registada com este email."))
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Erro ao criar conta. Tenta novamente."))
            }
        }

        override suspend fun login(email: String, password: String): Result<UserEntity> =
            withContext(Dispatchers.IO) {
                val user = userDao.findByEmail(email.trim().lowercase())
                    ?: return@withContext Result.failure(IllegalArgumentException("Credenciais inválidas."))

                if (!PasswordHasher.verify(password, user.salt, user.passwordHash)) {
                    return@withContext Result.failure(IllegalArgumentException("Cerdenciais Inválidas."))
                }

                saveSession(user.id)
                Result.success(user)
            }

        override fun getLoggedUserId(): Long? {
            val id = prefs.getLong("logged_user_id", -1L)
            return if (id > 0L) id else null
        }

        override fun logout() {
            prefs.edit().remove("logged_user_id").apply()
        }

        private fun saveSession(userId: Long) {
            prefs.edit().putLong("logged_user_id", userId).apply()
        }
    }