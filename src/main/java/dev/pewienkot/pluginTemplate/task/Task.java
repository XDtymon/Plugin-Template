package dev.pewienkot.pluginTemplate.task;

public abstract class Task extends Ticking {

    protected String ID;

    public Task(String ID) {
        this.ID = ID;
    }

    public String getID() {
        return ID;
    }

}
