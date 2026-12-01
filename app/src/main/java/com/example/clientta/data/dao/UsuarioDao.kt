// Fronteira (Parte 2 - Duda): DAO para operações de persistência e consulta de usuários no Room.
// Motivo: Fornece acesso estruturado à tabela "usuarios" para autenticação e gestão de perfis.
// Se sumir: O acesso ao banco local para dados de usuários deixa de funcionar.

package com.example.clientta.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.clientta.data.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE uid = :uid LIMIT 1")
    suspend fun getByUid(uid: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios")
    fun getAllUsuarios(): Flow<List<UsuarioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(usuario: UsuarioEntity)

    @Update
    suspend fun update(usuario: UsuarioEntity)

    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun getCount(): Int
}
