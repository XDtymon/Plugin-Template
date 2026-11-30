package dev.pewienkot.pluginTemplate.task;

/**
 * Defines a Ticking Object
 * UpdateTime is the amount of ticks beetween each {@link ifTick} returns True
 */
public abstract class Tickable {

    // -------- FIELDS

    protected int updateTime;
    protected int time;

    // -------- REGISTRY

    public Tickable(int updateTime) {
        this.updateTime = updateTime;
    }

    // -------- FEATURE

    /**
     * @return True, if time surpasses the updateTime
     */
    public boolean ifTick() {
        return time++ > updateTime;
    }

    public void reset() {
        time = 0;
    }

    protected final void tick() throws TickException {
        if (!ifTick()) return;
        onTick();
        reset();
    }

    protected abstract void onTick() throws TickException;

}
