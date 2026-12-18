package com.example.unturist.data.repository

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import com.example.unturist.data.local.UserDao
import com.example.unturist.data.local.UserEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

interface AuthRepository {
    suspend fun register(name: String, email: String, password: String): Result<UserEntity>
    suspend fun login(email: String, password: String): Result<UserEntity>
    suspend fun loginWithGoogle(idToken: String): Result<UserEntity>
    suspend fun resetPassword(email: String, newPassword: String): Result<Unit>
    suspend fun getCurrentUser(): UserEntity?
    fun getLoggedUserId(): Long?
    fun logout()
}

class LocalAuthRepository(
    private val userDao: UserDao,
    context: Context
) : AuthRepository {
    private val prefs = context.getSharedPreferences("untourist_session", Context.MODE_PRIVATE)
    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override suspend fun register(
        name: String,
        email: String,
        password: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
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
        } catch (_: SQLiteConstraintException) {
            Result.failure(IllegalStateException("Já existe uma conta registada com este email."))
        } catch (_: Exception) {
            Result.failure(IllegalStateException("Erro ao criar conta. Tenta novamente."))
        }
    }

    override suspend fun login(email: String, password: String): Result<UserEntity> =
        withContext(Dispatchers.IO) {
            val user = userDao.findByEmail(email.trim().lowercase())
                ?: return@withContext Result.failure(IllegalArgumentException("Credenciais inválidas."))

            if (!PasswordHasher.verify(password, user.salt, user.passwordHash)) {
                return@withContext Result.failure(IllegalArgumentException("Credenciais inválidas."))
            }

            saveSession(user.id)
            Result.success(user)
        }

    override suspend fun resetPassword(email: String, newPassword: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val normalizedEmail = email.trim().lowercase()
            userDao.findByEmail(normalizedEmail)
                ?: return@withContext Result.failure(
                    IllegalArgumentException("Não existe nenhuma conta com este email.")
                )

            val newSalt = PasswordHasher.generateSalt()
            val newHash = PasswordHasher.hash(newPassword, newSalt)
            userDao.updatePasswordByEmail(normalizedEmail, newHash, newSalt)
            Result.success(Unit)
        }

    override suspend fun loginWithGoogle(idToken: String): Result<UserEntity> =
        withContext(Dispatchers.IO) {
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = firebaseAuth.signInWithCredential(credential).await()
                val firebaseUser = authResult.user
                    ?: return@withContext Result.failure(
                        IllegalStateException("Não foi possível obter os dados da conta Google.")
                    )

                val email = firebaseUser.email?.trim()?.lowercase()
                    ?: "${firebaseUser.uid}@google.untourist.local"
                val displayName = firebaseUser.displayName?.trim()
                    .takeUnless { it.isNullOrBlank() }
                    ?: email.substringBefore("@")

                val localUser = userDao.findByEmail(email) ?: run {
                    val newUser = UserEntity(
                        name = displayName,
                        email = email,
                        passwordHash = "",
                        salt = ""
                    )
                    val newId = userDao.insertUser(newUser)
                    newUser.copy(id = newId)
                }

                saveSession(localUser.id)
                Result.success(localUser)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Result.failure(
                    IllegalStateException("Falha na autenticação Google com o Firebase.")
                )
            }
        }

    override suspend fun getCurrentUser(): UserEntity? =
        withContext(Dispatchers.IO) {
            val id = getLoggedUserId() ?: return@withContext null
            userDao.findById(id)
        }

    override fun getLoggedUserId(): Long? {
        val id = prefs.getLong("logged_user_id", -1L)
        return if (id > 0L) id else null
    }

    override fun logout() {
        prefs.edit().remove("logged_user_id").apply()
        runCatching { firebaseAuth.signOut() }
    }

    private fun saveSession(userId: Long) {
        prefs.edit().putLong("logged_user_id", userId).apply()
    }
}