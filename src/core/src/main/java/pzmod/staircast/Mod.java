package pzmod.staircast;

import zombie.debug.DebugLog;
import zombie.debug.DebugType;

public class Mod {
    public static final boolean DEBUG = false;
    public static Mod instance = new Mod();

    public DebugOptions debugOptions = new DebugOptions();
    public boolean disabled = false;

    public void init() {
        zombie.debug.DebugOptions.instance.addChild(debugOptions.group);
    }

    public boolean isEnabled() {
        return !disabled && debugOptions.enable.getValue();
    }

    public void disable() {
        disabled = true;
    }

    public void trace(String str) {
        if (debugOptions.logCalls.getValue()) {
            DebugLog.log(DebugType.Mod, "[Staircast] @ " + str);
        }
    }
}
