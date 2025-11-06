package com.my.p5

import androidx.room.*

@Dao
interface PostDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(post: PostEntity)

    @Update
    suspend fun update(post: PostEntity)

    @Delete
    suspend fun delete(post: PostEntity)

    @Query("SELECT * FROM post_table ORDER BY id DESC")
    suspend fun getAllPosts(): List<PostEntity>

    @Query("DELETE FROM post_table")
    suspend fun deleteAll()
}
