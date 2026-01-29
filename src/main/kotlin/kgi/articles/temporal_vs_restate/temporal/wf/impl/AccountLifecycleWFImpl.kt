package kgi.articles.temporal_vs_restate.temporal.wf.impl

import io.temporal.activity.ActivityOptions
import io.temporal.spring.boot.WorkflowImpl
import io.temporal.workflow.Workflow
import kgi.articles.temporal_vs_restate.finance.PaymentDetails
import kgi.articles.temporal_vs_restate.temporal.wf.AccountActivities
import kgi.articles.temporal_vs_restate.temporal.wf.AccountLifecycleWF
import kgi.articles.temporal_vs_restate.temporal.wf.AccountPaymentActivities
import kgi.articles.temporal_vs_restate.temporal.wf.AccountState
import kgi.articles.temporal_vs_restate.temporal.wf.AccountVerificationStatus
import java.time.Duration

@WorkflowImpl
class AccountLifecycleWFImpl : AccountLifecycleWF {

    private var accountActivities: AccountActivities = Workflow.newActivityStub(
        AccountActivities::class.java,
        ActivityOptions.newBuilder().setStartToCloseTimeout(Duration.ofSeconds(10)).build()
    )

    private var accountPaymentActivities: AccountPaymentActivities = Workflow.newActivityStub(
        AccountPaymentActivities::class.java,
        ActivityOptions.newBuilder().setStartToCloseTimeout(Duration.ofSeconds(10)).build()
    )


    private var currentState: AccountState = AccountState.CreateAccount
    private var verificationResult: AccountVerificationStatus? = null


    override fun maintainAccount(accountId: String) {

        Workflow.await(Duration.ofDays(7)) { currentState != AccountState.CreateAccount }
        if (currentState == AccountState.CreateAccount) {
            //let's send a reminder
            accountActivities.sendReminder(accountId, "Start Trial")
            Workflow.await(Duration.ofDays(7)) { currentState != AccountState.CreateAccount }
        }

        if (currentState == AccountState.CreateAccount) {
            accountActivities.disableAccount(accountId)
            currentState = AccountState.CreateAccount
        } else {
            accountActivities.startAccountVerification(accountId)
            //trial period can be parametrized of course
            Workflow.await(Duration.ofDays(7)) { verificationResult != null }
            if( verificationResult == null || verificationResult == AccountVerificationStatus.AccountNotVerified) {
                currentState = AccountState.AccountDisabled
            }else{
                currentState = AccountState.AccountCurrent
            }
        }




    }

    override fun accountState(): AccountState {
        return currentState
    }

    override fun startTrial() {
        currentState = AccountState.Trial
    }

    override fun accountVerificationReceived(status: AccountVerificationStatus ){
        verificationResult = status
    }

    override fun paymentSuccess(paymentDetails: PaymentDetails) {

    }
}
