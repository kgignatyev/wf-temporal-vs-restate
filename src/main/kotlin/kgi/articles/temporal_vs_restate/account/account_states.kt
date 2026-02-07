package kgi.articles.temporal_vs_restate.account

enum class AccountState {
    CreateAccount, Trial, AccountCurrent, AccountDisabled, AccountDecommissioned
}

enum class AccountVerificationStatus {
    AccountVerified, AccountNotVerified
}
