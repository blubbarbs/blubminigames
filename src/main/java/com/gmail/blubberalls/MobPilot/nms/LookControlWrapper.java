package com.gmail.blubberalls.MobPilot.nms;

import com.gmail.blubberalls.MobPilot.MobController;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.entity.CraftMob;
import org.jspecify.annotations.Nullable;

public class LookControlWrapper implements LookControl {
    private LookControl wrapped;

    public LookControlWrapper(MobController<?> controller) {
        CraftMob mob = (CraftMob) controller.getEntity();
        wrapped = mob.getHandle().getLookControl();
    }

    public LookControl getWrapped() {
        return wrapped;
    }

    @Override
    public void setLookAt(double v, double v1, double v2) {
        wrapped.setLookAt(v, v1, v2);
    }

    @Override
    public void setLookAt(final double x, final double y, final double z, final float yMaxRotSpeed, final float xMaxRotAngle) {
        wrapped.setLookAt(x, y, z, yMaxRotSpeed, xMaxRotAngle);
    }

    @Override
    public void tick() {}

    @Override
    public boolean isLookingAtTarget() {
        return wrapped.isLookingAtTarget();
    }

    @Override
    public @Nullable Vec3 getWantedPosition() {
        return wrapped.getWantedPosition();
    }
}
