package model;

public enum ChallengeStatus {
    SUBMISSIONS_OPEN, //sfida aperta e partecipazioni aperte
    SUBMISSIONS_CLOSED, //partecipazioni chiuse -> solo ora l'admin può scegliere il vincitore
    CONCLUDED //sfida chiusa
}
