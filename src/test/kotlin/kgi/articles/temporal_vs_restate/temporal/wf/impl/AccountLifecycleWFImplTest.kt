package kgi.articles.temporal_vs_restate.temporal.wf.impl

import io.temporal.client.WorkflowClient
import io.temporal.client.WorkflowOptions
import io.temporal.testing.TestWorkflowEnvironment
import kgi.articles.temporal_vs_restate.temporal.wf.AccountActivities
import kgi.articles.temporal_vs_restate.temporal.wf.AccountLifecycleWF
import kgi.articles.temporal_vs_restate.temporal.wf.AccountPaymentActivities
import kgi.articles.temporal_vs_restate.temporal.wf.AccountState
import kgi.articles.temporal_vs_restate.temporal.wf.AccountVerificationStatus
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import java.time.Duration

class AccountLifecycleWFImplTest {

    private lateinit var testEnv: TestWorkflowEnvironment
    private lateinit var accountActivities: AccountActivities
    private lateinit var paymentActivities: AccountPaymentActivities

    @BeforeEach
    fun setUp() {
        testEnv = TestWorkflowEnvironment.newInstance()
        accountActivities = mock(AccountActivities::class.java)
        paymentActivities = mock(AccountPaymentActivities::class.java)

        val worker = testEnv.newWorker("test-task-queue")
        worker.registerWorkflowImplementationTypes(AccountLifecycleWFImpl::class.java)
        worker.registerActivitiesImplementations(accountActivities, paymentActivities)

        testEnv.start()
    }

    @AfterEach
    fun tearDown() {
        testEnv.close()
    }

    @Test
    fun `test successful trial and verification`() {
        val client = testEnv.workflowClient
        val options = WorkflowOptions.newBuilder()
            .setTaskQueue("test-task-queue")
            .build()
        val workflow = client.newWorkflowStub(AccountLifecycleWF::class.java, options)

        // Start workflow asynchronously
        WorkflowClient.start(workflow::maintainAccount, "acc123")

        // Initial state
        assertEquals(AccountState.CreateAccount, workflow.accountState())

        // Signal trial started
        workflow.startTrial()
        assertEquals(AccountState.Trial, workflow.accountState())

        // Advance time to trigger the check and start verification
        testEnv.sleep(Duration.ofDays(7))

        verify(accountActivities).startAccountVerification("acc123")

        // Signal verification success
        workflow.accountVerificationReceived(AccountVerificationStatus.AccountVerified)

        // Advance time to exit the await for verification
        testEnv.sleep(Duration.ofDays(7))

        assertEquals(AccountState.AccountCurrent, workflow.accountState())
    }

    @Test
    fun `test reminder logic when no trial started`() {
        val client = testEnv.workflowClient
        val options = WorkflowOptions.newBuilder()
            .setTaskQueue("test-task-queue")
            .build()
        val workflow = client.newWorkflowStub(AccountLifecycleWF::class.java, options)

        WorkflowClient.start(workflow::maintainAccount, "acc123")

        // Advance MORE than 7 days to ensure the await times out
        testEnv.sleep(Duration.ofHours(7 * 24 + 1))
        verify(accountActivities, timeout(5000)).sendReminder("acc123", "Start Trial")
        assertEquals(AccountState.CreateAccount, workflow.accountState())

        // Advance another 7 days
        testEnv.sleep(Duration.ofHours(7 * 24 + 1))
        verify(accountActivities, timeout(5000)).disableAccount("acc123")
    }
}
