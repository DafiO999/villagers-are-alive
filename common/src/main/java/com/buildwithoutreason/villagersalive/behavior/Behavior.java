package com.buildwithoutreason.villagersalive.behavior;

/** One stage of a scheduled decision. Returns true when it started something, which ends the decision. */
@FunctionalInterface
interface Behavior {
    boolean run(Context context);
}
