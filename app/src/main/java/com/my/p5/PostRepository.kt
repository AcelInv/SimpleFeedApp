package com.my.p5

class PostRepository(private val dao: PostDao) {
    suspend fun insert(post: PostEntity) = dao.insert(post)
    suspend fun update(post: PostEntity) = dao.update(post)
    suspend fun delete(post: PostEntity) = dao.delete(post)
    suspend fun getAllPosts() = dao.getAllPosts()
    suspend fun deleteAll() = dao.deleteAll()
}
