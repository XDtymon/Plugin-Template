package dev.pewienkot.pluginTemplate.task;

/** Defines a TickableTask */
public abstract class Task extends Tickable {

    // -------- FIELDS
    protected String ID;
    protected TaskState taskState = TaskState.RUNNING;


    // -------- REGISTRY

    public Task(
            int updateTime,
            String ID
    ) {
        super(updateTime);
        this.ID = ID;
    }

    // -------- FUNCTION

    /** Called when time++ > updateTime, so when time counts to the updateTime*/
    protected abstract void onTick() throws TickException;

    /** Force-Disables a task, call on error **/
    public void killTask() {
        taskState = TaskState.FAILED;
    }

    /** Toggles a task between {@link TaskState#RUNNING} and {@link TaskState#DISABLED} **/
    public TaskState toggleTask() {
        if (taskState == TaskState.RUNNING) {
            taskState = TaskState.DISABLED;
        } else {
            taskState = TaskState.RUNNING;
        }

        return taskState;
    }

    /** @return True, if task is {@link TaskState#RUNNING} **/
    public boolean canTick() {
        return taskState == TaskState.RUNNING;
    }

    /** @return Task's ID */
    public String getID() {
        return ID;
    }

}
