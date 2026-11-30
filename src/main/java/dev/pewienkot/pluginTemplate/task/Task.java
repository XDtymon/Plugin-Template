package dev.pewienkot.pluginTemplate.task;

/**
 * Task Template
 */
public abstract class Task extends Tickable {

    protected TaskState taskState = TaskState.RUNNING;

    public Task(int updateTime) {
        super(updateTime);

    }

    public void tick() throws TickException {
        if (!ifTick()) return;

    }


}
