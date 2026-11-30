package dev.pewienkot.pluginTemplate.task;

/**
 * Possible task states
 */
public enum TaskState {

    /** Running, without problems **/
    RUNNING,

    /** Disabled, Failed to tick **/
    FAILED,

    /** Disabled, by external force **/
    DISABLED

}
