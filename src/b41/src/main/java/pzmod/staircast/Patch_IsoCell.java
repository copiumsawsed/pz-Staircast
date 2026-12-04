package pzmod.staircast;

import me.zed_0xff.zombie_buddy.Patch;
import zombie.iso.IsoCamera;
import zombie.iso.IsoCell;

public class Patch_IsoCell {
    @Patch(className = "zombie.iso.IsoCell", methodName = "renderInternal")
    public static class Patch_renderInternal {
        @Patch.OnEnter
        public static void enter(@Patch.This IsoCell self) {
            if (Mod.instance.disabled) {
                return;
            }
            try {
                if (Mod.DEBUG) Mod.instance.trace("IsoCell::renderInternal");

                var ffs = FakeFrameState.getActive(IsoCamera.frameState.playerIndex);
                if (ffs != null) {
                    ffs.renderBegin();
                }
            } catch (Throwable t) {
                FakeFrameState.recoverFromError(t);
            }
        }

        // In case renderTilesInternal hasn't been called.
        @Patch.OnExit(onThrowable = Throwable.class)
        public static void exit() {
            if (Mod.instance.disabled) {
                return;
            }
            try {
                var ffs = FakeFrameState.getActive(IsoCamera.frameState.playerIndex);
                if (ffs != null) {
                    ffs.renderEnd();
                }
            } catch (Throwable t) {
                FakeFrameState.recoverFromError(t);
            }
        }
    }

    @Patch(className = "zombie.iso.IsoCell", methodName = "renderTilesInternal")
    public static class Patch_renderTilesInternal {
        @Patch.OnExit(onThrowable = Throwable.class)
        public static void exit() {
            if (Mod.instance.disabled) {
                return;
            }
            try {
                if (Mod.DEBUG) Mod.instance.trace("IsoCell::renderTilesInternal exit");

                var ffs = FakeFrameState.getActive(IsoCamera.frameState.playerIndex);
                if (ffs != null) {
                    ffs.renderEnd();
                }
            } catch (Throwable t) {
                FakeFrameState.recoverFromError(t);
            }
        }
    }
}
