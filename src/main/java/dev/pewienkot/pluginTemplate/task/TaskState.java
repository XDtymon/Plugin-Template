package dev.pewienkot.pluginTemplate.task;

/**
 * Available TaskStates
 */
public enum TaskState {

    /** Task is running perfectly **/
    RUNNING,

    /** Task is disabled, by external force [ex. Player] **/
    DISABLED,

    /** Task failed **/
    FAILED

}
