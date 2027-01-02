package utility.enums;

public enum Screen {
    LOGIN,
    ARTIST_REGISTRATION, //modulo per registrare l'account di un nuovo artista
    ARTIST_DASHBOARD, //home dell'artista
    PARTICIPATE, //schermata di invio di partecipazione alla sfida
    ADMIN_DASHBOARD, //home dell'amministratore
    PUBLISH_CHALLENGE, //modulo usato dall'admin per creare e pubblicare una nuova sfida
    JUDGE_CHALLENGE, //schermata dell'admin per chiudere le partecipazioni e selezionare l'opera vincitrice
    CHALLENGE_SUBMISSIONS, //elenco delle opere in gara nella sfida corrente
    WINNER //schermata che mostra l'opera vincitrice dell'ultima sfida conclusa
}