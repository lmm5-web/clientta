// Fronteira (Parte 2/4): DAO de Clientes com estratégia REPLACE para evitar conflitos em inserções iniciais.
// Motivo: Garante idempotência no preenchimento de dados iniciais e cadastros.
// Se sumir: Inserções duplicadas de clientes ou sementes iniciais podem causar exceções de chave única.

package com.example.clientta.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.clientta.data.entity.Cliente
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cliente: Cliente): Long

    @Update
    suspend fun update(cliente: Cliente)

    @Delete
    suspend fun delete(cliente: Cliente)

    @Query("SELECT * FROM clientes ORDER BY nome ASC")
    fun getAll(): Flow<List<Cliente>>

    @Query("SELECT * FROM clientes WHERE id = :id LIMIT 1")
    fun getById(id: Long): Flow<Cliente?>

    @Query("SELECT * FROM clientes WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): Cliente?

    @Query("SELECT * FROM clientes WHERE cpf = :cpf LIMIT 1")
    suspend fun getByCpf(cpf: String): Cliente?

    @Query("SELECT * FROM clientes WHERE email = :email AND senha = :senha LIMIT 1")
    suspend fun login(email: String, senha: String): Cliente?

    @Query("SELECT * FROM clientes WHERE cep = :cep")
    fun getByCep(cep: String): Flow<List<Cliente>>

    @Query("SELECT * FROM clientes WHERE nome LIKE '%' || :query || '%' OR cpf LIKE '%' || :query || '%' OR email LIKE '%' || :query || '%' ORDER BY nome ASC")
    fun buscarClientes(query: String): Flow<List<Cliente>>
}
