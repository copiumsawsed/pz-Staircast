package pzmod.staircast;

import me.zed_0xff.zombie_buddy.Patch;
import net.bytebuddy.asm.Advice;
import zombie.iso.IsoCamera;
import zombie.iso.IsoGridSquare;
import zombie.iso.IsoObject;
import zombie.iso.Vector3;
import zombie.iso.fboRenderChunk.FBORenderCell;

public class Patch_FBORenderCell {
    @Patch(className = "zombie.iso.fboRenderChunk.FBORenderCell", methodName = "renderInternal")
    public static class Patch_renderInternal {
        @Patch.OnEnter
        public static void enter(@Patch.This FBORenderCell self) {
            if (Mod.instance.disabled) {
                return;
            }
            try {
                if (Mod.DEBUG) Mod.instance.trace("FBORenderCell::renderInternal");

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

    @Patch(className = "zombie.iso.fboRenderChunk.FBORenderCell", methodName = "renderTilesInternal")
    public static class Patch_renderTilesInternal {
        @Patch.OnExit(onThrowable = Throwable.class)
        public static void exit() {
            if (Mod.instance.disabled) {
                return;
            }
            try {
                if (Mod.DEBUG) Mod.instance.trace("FBORenderCell::renderTilesInternal exit");

                var ffs = FakeFrameState.getActive(IsoCamera.frameState.playerIndex);
                if (ffs != null) {
                    ffs.renderEnd();
                }
            } catch (Throwable t) {
                FakeFrameState.recoverFromError(t);
            }
        }
    }

    @Patch(className = "zombie.iso.fboRenderChunk.FBORenderCell", methodName = "renderPlayers")
    public static class Patch_renderPlayers {
        @Patch.OnEnter
        public static void enter(
                @Patch.Local("backupPos") Vector3 backupPos,
                @Patch.Local("backupSquare") IsoGridSquare backupSquare,
                @Patch.Argument(0) int playerIndex)
        {
            if (Mod.instance.disabled) {
                return;
            }
            try {
                if (Mod.DEBUG) Mod.instance.trace("FBORenderCell::renderPlayers");

                if (!Mod.instance.debugOptions.renderPlayer.getValue()) {
                    return;
                }

                var ffs = FakeFrameState.getActive(playerIndex);
                if (ffs != null) {
                    var camChar = Game.getCamChar(IsoCamera.frameState);
                    backupPos = camChar.getPosition(new Vector3());
                    backupSquare = camChar.getCurrentSquare();
                    FakeFrameState.applyPosAndSquare(camChar, ffs.realPos, ffs.realSquare);
                }
            } catch (Throwable t) {
                FakeFrameState.recoverFromError(t);
            }
        }

        @Patch.OnExit(onThrowable = Throwable.class)
        public static void exit(@Patch.Local("backupPos") Vector3 backupPos, @Patch.Local("backupSquare") IsoGridSquare backupSquare) {
            if (Mod.instance.disabled) {
                return;
            }
            if (backupPos != null) {
                try {
                    var camChar = IsoCamera.frameState.camCharacter;
                    FakeFrameState.applyPosAndSquare(camChar, backupPos, backupSquare);
                } catch (Throwable t) {
                    FakeFrameState.recoverFromError(t);
                }
            }
        }
    }

    @Patch(className = "zombie.iso.fboRenderChunk.FBORenderCell", methodName = "isPotentiallyObscuringObject")
    public static class Patch_isPotentiallyObscuringObject {
        @Patch.OnEnter(skipOn = true)
        public static boolean enter(@Patch.Argument(0) IsoObject object) {
            if (Mod.instance.disabled) {
                return false;
            }
            try {
                if (Mod.DEBUG) Mod.instance.trace("FBORenderCell::isPotentiallyObscuringObject");

                if (object != null && object.getSprite() != null) {
                    var ffs = FakeFrameState.getActive(IsoCamera.frameState.playerIndex);
                    return ffs != null && ffs.fakeSquare.z == object.square.z;
                }
                return false;
            } catch (Throwable t) {
                FakeFrameState.recoverFromError(t);
                return false;
            }
        }

        @Patch.OnExit
        public static void exit(@Advice.Enter boolean skipped, @Patch.Return(readOnly = false) boolean ret) {
            if (skipped) {
                ret = true;
            }
        }
    }
}
