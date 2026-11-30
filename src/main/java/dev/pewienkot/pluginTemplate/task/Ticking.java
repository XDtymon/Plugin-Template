package dev.pewienkot.pluginTemplate.task;

public abstract class Ticking {

    protected int updateTime;
    protected int time = 0;

    public Ticking(int updateTime) {
        this.updateTime = updateTime;
    }

    public boolean tickTime() {
        if (time++ < updateTime) return false;
        time = 0;
        return true;
    }

}
