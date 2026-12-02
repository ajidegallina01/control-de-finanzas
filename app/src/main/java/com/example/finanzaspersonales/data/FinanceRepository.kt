package com.example.finanzaspersonales.data

class FinanceRepository(private val dao: MovementDao) {
    val movements = dao.observe()

    suspend fun save(movement: Movement) {
        if (movement.id == 0L) dao.insert(movement)
        else check(dao.update(movement) == 1)
    }

    suspend fun delete(movement: Movement) { dao.delete(movement) }
}
