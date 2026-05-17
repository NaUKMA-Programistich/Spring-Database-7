package com.programistich.spring.service

import com.programistich.spring.entity.User
import com.programistich.spring.repository.AddressRepository
import com.programistich.spring.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Isolation
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronizationManager
import org.springframework.transaction.support.TransactionTemplate

private const val TIME = 1000L

@Service
class UserService(
    private val userRepository: UserRepository,
    private val template: TransactionTemplate
) {

    fun saveUser(user: User): User? {
         return template.execute {
            userRepository.saveAndFlush(user)
        }
    }

    private fun getAllUsers(): List<User> {
        return userRepository.findAll()
    }

    private fun getUserCount(): Long {
        return userRepository.count()
    }

    //  REQUIRED - за замовчування, потрібна нова або існуюча транзакція
    @Transactional(propagation = Propagation.REQUIRED)
    fun propagationREQUIRED(): Boolean {
        getAllUsers()
        return TransactionSynchronizationManager.isActualTransactionActive()
    }


    // SUPPORTS - якщо є транзакція, то виконати в ній, якщо немає, то без
    @Transactional(propagation = Propagation.SUPPORTS)
    fun propagationSUPPORTS(): Boolean {
        getAllUsers()
        return TransactionSynchronizationManager.isActualTransactionActive()
    }

    // MANDATORY - має бути активна транзакція, інакше exception
    @Transactional(propagation = Propagation.MANDATORY)
    fun propagationMANDATORY(): Boolean {
        getAllUsers()
        return TransactionSynchronizationManager.isActualTransactionActive()
    }

    // REQUIRES_NEW - зупиняє існуючу, якщо є і запускає нову
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun propagationREQUIRESNEW(): Boolean {
        getAllUsers()
        return TransactionSynchronizationManager.isActualTransactionActive()
    }

    // NOT_SUPPORTED - зупиняє існуючу і виконує без транзакції
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    fun propagationNOTSUPPORTED(): Boolean {
        getAllUsers()
        return TransactionSynchronizationManager.isActualTransactionActive()
    }

    // NEVER - якщо існує транзакція, то exception
    @Transactional(propagation = Propagation.NEVER)
    fun propagationNEVER(): Boolean {
        getAllUsers()
        return TransactionSynchronizationManager.isActualTransactionActive()
    }

    // NESTED - якщо існує транзакція, то зберігає стан, якщо немає то працює як REQUIRED
    @Transactional(propagation = Propagation.NESTED)
    fun propagationNESTED(): Boolean {
        getAllUsers()
        return TransactionSynchronizationManager.isActualTransactionActive()
    }
    @Transactional(isolation = Isolation.SERIALIZABLE)
    fun isolationSERIALIZABLECount(): Long {
        Thread.sleep(TIME)
        return getUserCount()
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    fun isolationSERIALIZABLEAll(): List<User> {
        Thread.sleep(TIME)
        return getAllUsers()
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    fun isolationREADCOMMITTEDCount(): Long {
        return getUserCount()
    }
}
