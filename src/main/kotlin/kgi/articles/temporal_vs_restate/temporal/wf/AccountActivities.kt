package kgi.articles.temporal_vs_restate.temporal.wf


import io.temporal.activity.ActivityInterface


@ActivityInterface
interface AccountActivities {

    fun sendReminder(accountId: String, reminderType: String)
    fun disableAccount(accountId: String)
    fun startAccountVerification(accountId: String)


}
