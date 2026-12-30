package com.hangulgo.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabCardDao {
    @Query("SELECT * FROM vocab_cards ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<VocabCardEntity>>

    @Query("SELECT * FROM vocab_cards ORDER BY sortOrder ASC")
    suspend fun getAll(): List<VocabCardEntity>

    @Query("SELECT * FROM vocab_cards WHERE cardId = :cardId LIMIT 1")
    suspend fun getById(cardId: String): VocabCardEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(cards: List<VocabCardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(card: VocabCardEntity)
}

@Dao
interface MasteryMetricDao {
    @Query("SELECT * FROM mastery_metrics ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<MasteryMetricEntity>>

    @Query("SELECT * FROM mastery_metrics ORDER BY sortOrder ASC")
    suspend fun getAll(): List<MasteryMetricEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(metrics: List<MasteryMetricEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(metric: MasteryMetricEntity)
}

@Dao
interface DailyTaskDao {
    @Query("SELECT * FROM daily_tasks ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<DailyTaskEntity>>

    @Query("SELECT * FROM daily_tasks ORDER BY sortOrder ASC")
    suspend fun getAll(): List<DailyTaskEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(tasks: List<DailyTaskEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: DailyTaskEntity)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE profileKey = :profileKey LIMIT 1")
    fun observeProfile(profileKey: String = "default"): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE profileKey = :profileKey LIMIT 1")
    suspend fun getProfile(profileKey: String = "default"): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(profile: UserProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)
}
