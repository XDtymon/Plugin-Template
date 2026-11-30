package dev.pewienkot.pluginTemplate.task;

public abstract class Tickable {

    protected int updateTime;
    protected int time;

    public Tickable(int updateTime) {
        this.updateTime = updateTime;
    }

    public boolean ifTick() {
        return time++ > updateTime;
    }

}
