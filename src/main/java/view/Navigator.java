package view;

import bean.SessionBean;
import controller.LoginController;
import utility.enums.Screen;

public abstract class Navigator {

    private Context context = new Context();
    private Screen currentScreen;

    public SessionBean getSession() {
        return this.context.getSession();
    }

    public void setSession(SessionBean session) {
        this.context.setSession(session);
    }

    protected Screen getCurrentScreen() {
        return this.currentScreen;
    }

    //sceglie la prossima schermata: a disegnarla è la sottoclasse
    public void goTo(Screen screen) {
        this.currentScreen = screen;
        onScreenChanged();
    }

    protected void onScreenChanged() {
        //la CLI non fa nulla (disegna nel suo ciclo), la GUI ridefinirà il metodo
    }

    public void backToDashboard() {
        goTo(getSession().getAdmin() != null ? Screen.ADMIN_DASHBOARD : Screen.ARTIST_DASHBOARD);
    }

    public void logout() {
        endSession();
        goTo(Screen.LOGIN);
    }

    //nessuna schermata corrente: l'applicazione termina
    public void close() {
        endSession();
        this.currentScreen = null;
    }

    private void endSession() {
        if (getSession() != null) {
            new LoginController().logout(getSession());
        }
        this.context = new Context();
    }

    public abstract void startUp();

    public abstract void showError(String message);

    public abstract void showInfo(String message);
}