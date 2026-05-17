package com.programistich.spring

import com.programistich.spring.entity.User
import com.programistich.spring.service.UserService
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.IllegalTransactionStateException
import org.springframework.transaction.support.TransactionSynchronizationManager
import java.util.concurrent.Callable
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.BeforeTest
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private const val TIME = 1000L

@SpringBootTest
class UserServiceTest {

    @Autowired
    private lateinit var userService: UserService
    private val executorService = Executors.newCachedThreadPool()

    @BeforeTest
    fun setup() {
        val users = listOf(
            User(name = "John Doe"),
            User(name = "Jane Doe"),
            User(name = "John Smith"),
        )
        users.forEach {
            userService.saveUser(it)
        }
    }

    @Test
    fun `test saveUser with imperative transaction`() {
        val user = User(name = "John Doe")
        val savedUser = userService.saveUser(user)
        assertNotNull(savedUser)
        assertEquals(user.name, savedUser.name)
    }

    @Test fun `test propagation REQUIRED`() {
        assertEquals(userService.propagationREQUIRED(), true)
    }

    @Test fun `test propagation SUPPORTS`() {
        assertEquals(userService.propagationSUPPORTS(), false)
    }

    @Test fun `test propagation MANDATORY`() {
        assertThrows<IllegalTransactionStateException> {
            userService.propagationMANDATORY()
        }
    }

    @Test fun `test propagation REQUIRES_NEW`() {
        assertEquals(userService.propagationREQUIRESNEW(), true)
    }

    @Test fun `test propagation NOT_SUPPORTED`() {
        assertEquals(userService.propagationNOTSUPPORTED(), false)
    }

    @Test fun `test propagation NEVER`() {
        assertEquals(userService.propagationNEVER(), false)
    }

    @Test fun `test propagation NESTED`() {
        assertEquals(userService.propagationNESTED(), true)
    }


    @Test fun `test isolation SERIALIZABLE`() {
        val futureUsers = executorService.submit<List<User>> {
            userService.isolationSERIALIZABLEAll()
        }
        Thread.sleep(TIME)
        val futureCount = executorService.submit<Long> {
            userService.isolationSERIALIZABLECount()
        }
        executorService.awaitTermination(TIME * 2, TimeUnit.MILLISECONDS)
        Assertions.assertEquals(futureUsers.get().size.toLong(), futureCount.get())
    }
}
