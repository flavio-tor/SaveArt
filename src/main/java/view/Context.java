package view;

import bean.SessionBean;

//dati condivisi tra le schermate
public class Context {

    private SessionBean session;

    public SessionBean getSession() {
        return this.session;
    }

    public void setSession(SessionBean session) {
        this.session = session;
    }
}