package com.barl_inc.opposing_force.entity.ai.goal;

import com.barl_inc.opposing_force.entity.post_end.Kirin;
import com.platypushasnohat.sinew.entity.ai.goal.AttackGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class KirinAttackGoal extends AttackGoal {

    private final Kirin kirin;
    private int teleportCooldown;
    private int lightningCallCooldown;
    private int dashCooldown;
    private int leapCooldown;
    private double leapStartY;
    private int airAttack;
    private int airAttackTimer;
    private boolean airAttackUsed;
    private int airCircleSide;
    private boolean dashQueued;
    private boolean leapQueued;
    private boolean slamQueued;
    private boolean lightningCallQueued;
    private boolean retreatQueued;
    private boolean walkQueued;
    private int slamCooldown;
    private int movesSinceSlam;
    private double slamStartY;
    private float slamFallSpeed;
    private Vec3 slamOrigin = Vec3.ZERO;
    private Vec3 slamFirstGoal = Vec3.ZERO;
    private Vec3 slamSecondStart = Vec3.ZERO;
    private int slamSecondSide;
    private int blinks;
    private Vec3 dashGoal = Vec3.ZERO;
    private Vec3 dashDirection = Vec3.ZERO;
    private boolean dashStunned;
    private boolean dashLanded;
    private float punishHealth;
    private final Set<LivingEntity> dashHitPlayers = new HashSet<>();
    private final List<LivingEntity> trackedPlayers = new ArrayList<>();
    private final List<Vec3> strikes = new ArrayList<>();

    public KirinAttackGoal(Kirin kirin) {
        super(kirin);
        this.kirin = kirin;
    }

    @Override
    public boolean canUse() {
        return super.canUse() && !this.kirin.isSitState();
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && !this.kirin.isSitState();
    }

    private int cooldown(int ticks) {
        return this.kirin.isInTameTrial() ? ticks / 4 : ticks;
    }

    @Override
    public void start() {
        super.start();
        this.teleportCooldown = this.cooldown(20);
        this.lightningCallCooldown = this.cooldown(40);
        this.dashCooldown = this.cooldown(30);
        this.leapCooldown = this.cooldown(120);
        this.dashQueued = false;
        this.leapQueued = false;
        this.slamQueued = false;
        this.lightningCallQueued = false;
        this.retreatQueued = false;
        this.walkQueued = false;
        this.slamCooldown = this.cooldown(40);
        this.setState(0);
    }

    @Override
    public void stop() {
        super.stop();
        this.clearStrikes();
        this.dashHitPlayers.clear();
        this.dashQueued = false;
        this.leapQueued = false;
        this.slamQueued = false;
        this.lightningCallQueued = false;
        this.retreatQueued = false;
        this.walkQueued = false;
        this.kirin.setNoGravity(false);
        if (this.kirin.getAnimationState() >= Kirin.TELEPORT_ANIMATION) {
            this.kirin.setAnimationState(0);
        }
    }

    @Override
    public void tick() {
        LivingEntity target = this.kirin.getTarget();
        if (this.teleportCooldown > 0) {
            this.teleportCooldown--;
        }
        if (this.lightningCallCooldown > 0) {
            this.lightningCallCooldown--;
        }
        if (this.dashCooldown > 0) {
            this.dashCooldown--;
        }
        if (this.leapCooldown > 0) {
            this.leapCooldown--;
        }
        if (this.slamCooldown > 0) {
            this.slamCooldown--;
        }
        if (target != null) {
            switch (this.attackState) {
                case 1 -> this.tickTeleport(target);
                case 2 -> this.tickLightningCall(target);
                case 3 -> this.tickDash(target);
                case 4 -> this.tickLeap(target);
                case 5 -> this.tickAirWalk(target);
                case 6 -> this.tickSlam(target);
                case 7 -> this.tickSlamEnd();
                case 8 -> this.tickStun();
                case 9 -> this.tickWalk(target);
                default -> this.tickChase(target);
            }
        }
    }

    private void tickChase(LivingEntity target) {
        this.lookAtTarget(target, 30.0F, 30.0F);
        double distance = this.kirin.distanceToSqr(target);
        boolean grounded = this.kirin.onGround();
        if (grounded && this.kirin.isInTameTrial() && this.movesSinceSlam >= 5) {
            this.slamQueued = true;
            this.setState(1);
        } else if (grounded && !this.readyAttacks().isEmpty()) { //do note that a teleport is used to start all attacks
            List<Integer> attacks = this.readyAttacks();
            int attack = this.kirin.getRandom().nextInt(5) == 0 ? 9 : attacks.get(this.kirin.getRandom().nextInt(attacks.size()));
            this.walkQueued = attack == 9;
            this.lightningCallQueued = attack == 2;
            this.dashQueued = attack == 3;
            this.leapQueued = attack == 4;
            this.slamQueued = attack == 6;
            this.setState(1);
        } else if (grounded && this.teleportCooldown <= 0 && distance < 1024.0D) {
            this.setState(1);
        } else if (distance > 12.25D) {
            if (this.kirin.getNavigation().isDone() || this.kirin.tickCount % 10 == 0) {
                this.kirin.getNavigation().moveTo(target, 0.8D);
            }
        } else {
            this.kirin.getNavigation().stop();
        }
        if (this.slamQueued) {
            this.movesSinceSlam = 0;
        } else if (this.attackState != 0) {
            this.movesSinceSlam++;
        }
    }

    private List<Integer> readyAttacks() {
        List<Integer> attacks = new ArrayList<>();
        if (this.lightningCallCooldown <= 0 && !this.kirin.getLightningCallTargets().isEmpty()) {
            attacks.add(2);
        }
        if (this.dashCooldown <= 0) {
            attacks.add(3);
        }
        if (this.kirin.isInTameTrial() && this.leapCooldown <= 0) {
            attacks.add(4);
        }
        if (this.slamCooldown <= 0) {
            attacks.add(6);
        }
        return attacks;
    }

    private boolean wasPunished() {
        return this.kirin.getHealth() < this.punishHealth;
    }

    private void retreat() {
        this.kirin.setAnimationState(0);
        this.retreatQueued = true;
        this.setState(1);
    }

    private void tickTeleport(LivingEntity target) {
        this.timer++;
        this.kirin.getNavigation().stop();
        this.kirin.setDeltaMovement(0.0D, this.kirin.getDeltaMovement().y, 0.0D);
        if (this.timer == 1) {
            this.kirin.setAnimationState(Kirin.TELEPORT_ANIMATION);
        }
        if (this.timer == 2) {
            this.kirin.teleportBurst();
        }
        if (this.timer == 4) { //now it checks which was queued before the teleport as these have different distances
            Vec3 from = this.kirin.position();
            if (this.retreatQueued) {
                this.teleportFar(target, 14.0D, 10.0D);
            } else if (this.walkQueued) {
                this.teleportFar(target, 12.0D, 9.0D);
            } else if (this.lightningCallQueued) {
                this.teleportFar(target, 14.0D, 11.0D);
            } else if (this.dashQueued) {
                this.teleportFar(target, 20.0D, 16.0D);
            } else if (this.leapQueued) {
                this.teleportFar(target, 16.0D, 11.0D);
            } else if (this.slamQueued) {
                this.teleportFar(target, 25.0D, 19.0D);
            } else {
                this.teleportNear(target);
            }
            this.kirin.teleportTrail(from);
        }
        if (this.timer == 7) {
            this.kirin.teleportBurst();
        }
        if (this.timer >= 10) {
            this.kirin.setAnimationState(0);
            this.teleportCooldown = this.cooldown(30);
            if (this.retreatQueued) {
                this.retreatQueued = false;
                this.teleportCooldown = 0;
                this.setState(0);
            } else if (this.walkQueued) {
                this.walkQueued = false;
                this.setState(9);
            } else if (this.lightningCallQueued) {
                this.lightningCallQueued = false;
                this.setState(2);
            } else if (this.dashQueued) {
                this.dashQueued = false;
                this.setState(3);
            } else if (this.leapQueued) {
                this.leapQueued = false;
                this.setState(4);
            } else if (this.slamQueued) {
                this.slamQueued = false;
                this.setState(6);
            } else {
                this.setState(0);
            }
        }
    }

    private void tickDash(LivingEntity target) {
        this.timer++;
        this.kirin.getNavigation().stop();
        this.kirin.setDeltaMovement(0.0D, this.kirin.getDeltaMovement().y, 0.0D);
        if (this.timer == 1) {
            this.blinks = 0;
            this.dashStunned = false;
            this.dashLanded = false;
            this.dashHitPlayers.clear();
            this.kirin.dashWarnSound();
            this.kirin.setAnimationState(Kirin.DASH_ANIMATION);
        }
        if (this.timer < 10) {
            this.lookAtTarget(target, 30.0F, 30.0F);
            this.faceTowards(target.position());
        }
        if (this.timer < 16) {
            this.kirin.dashChargeParticles();
        }
        if (this.timer == 10) {
            this.dashGoal = target.position();
            Vec3 toGoal = this.dashGoal.subtract(this.kirin.position()).multiply(1.0D, 0.0D, 1.0D);
            this.dashDirection = toGoal.lengthSqr() > 1.0E-4D ? toGoal.normalize() : Vec3.directionFromRotation(0.0F, this.kirin.getYRot());
        }
        if (this.timer == 18 || this.timer == 21 || this.timer == 26 || this.timer == 31) {
            this.blink(target);
        }
        if (this.timer > 31 && this.timer <= 51) {
            this.kirin.dashSkidParticles(this.timer - 31);
        }
        if (this.dashStunned && this.timer > 31 && this.wasPunished()) {
            this.dashCooldown = this.cooldown(80);
            this.dashHitPlayers.clear();
            this.retreat();
        } else if (this.timer >= 51 || (this.timer >= 33 && !this.dashStunned)) { //timer is skipped to here in the case of early dash end
            this.kirin.setAnimationState(0);
            this.dashCooldown = this.cooldown(80);
            this.dashHitPlayers.clear();
            if (this.dashStunned) {
                this.setState(8);
            } else {
                this.retreatQueued = true;
                this.setState(1);
            }
        }
    }

    private void blink(LivingEntity target) {
        Vec3 start = this.kirin.position();
        this.dashGoal = this.dashGoal.lerp(target.position(), 0.35D);
        Vec3 toGoal = this.dashGoal.subtract(start).multiply(1.0D, 0.0D, 1.0D);
        if (toGoal.lengthSqr() > 1.0E-4D && toGoal.normalize().dot(this.dashDirection) > 0.0D) {
            this.dashDirection = this.dashDirection.lerp(toGoal.normalize(), 0.35D).normalize();
        }
        double remaining = this.dashGoal.subtract(start).multiply(1.0D, 0.0D, 1.0D).dot(this.dashDirection);
        double step = this.blinks == 0 ? 7.0D : 6.5D; //first dash longer, might remove this
        boolean reaches = remaining <= step + 2.0D || (this.blinks == 3 && remaining <= 12.0D);
        if (reaches) {
            step = Math.max(remaining, 0.0D) + 3.0D;
        }
        List<Vec3> path = this.sweep(start, this.dashDirection, step);
        Vec3 end = path.get(path.size() - 1);
        boolean walled = end.subtract(start).horizontalDistance() < step - 0.3D;
        boolean shielded = false;
        for (int i = 0; i < path.size() && !shielded; i++) {
            Vec3 point = path.get(i);
            AABB box = this.kirin.getBoundingBox().move(point.subtract(start)).inflate(0.5D, 0.0D, 0.5D);
            for (LivingEntity player : this.kirin.level().getEntitiesOfClass(LivingEntity.class, box, this.kirin::isValidVictim)) {
                if (this.dashHitPlayers.add(player)) {
                    if (this.kirin.dashHit(player, this.dashDirection)) {
                        shielded = true;
                        end = point;
                    } else {
                        this.dashLanded = true;
                    }
                }
            }
        }
        this.kirin.teleportTo(end.x, end.y, end.z);
        this.faceTowards(end.add(this.dashDirection));
        this.kirin.dashBlinkSound(start);
        this.blinks++;
        if (shielded || (walled && !this.dashLanded)) {
            this.dashStunned = true;
            this.punishHealth = this.kirin.getHealth();
        }
        if ((reaches || walled || shielded) && this.timer < 31) {
            this.kirin.level().broadcastEntityEvent(this.kirin, Kirin.DASH_SKIP_EVENT);
            this.timer = 31;
        }
    }

    private void tickWalk(LivingEntity target) {
        this.timer++;
        this.lookAtTarget(target, 30.0F, 30.0F);
        if (this.timer == 1 || this.timer % 10 == 0) {
            this.kirin.getNavigation().moveTo(target, 0.8D);
        }
        if (this.timer >= 20) {
            this.kirin.getNavigation().stop();
            this.teleportCooldown = 0;
            this.setState(0);
        }
    }

    private void tickStun() {
        this.timer++;
        this.kirin.getNavigation().stop();
        this.kirin.setDeltaMovement(0.0D, this.kirin.getDeltaMovement().y, 0.0D);
        if (this.wasPunished()) {
            this.retreat();
        } else if (this.timer >= (this.kirin.isInTameTrial() ? 1 : 10)) {
            this.teleportCooldown = 0;
            this.setState(0);
        }
    }

    private List<Vec3> sweep(Vec3 start, Vec3 direction, double step) {
        List<Vec3> path = new ArrayList<>();
        path.add(start);
        Vec3 current = start;
        boolean stopped = false;
        int samples = Mth.ceil(step / 0.25D);
        for (int i = 1; i <= samples && !stopped; i++) {
            Vec3 next = start.add(direction.scale(step * i / samples));
            Vec3 fitted = this.fit(new Vec3(next.x, current.y, next.z), start);
            if (fitted == null) {
                stopped = true;
            } else {
                current = fitted;
                path.add(current);
            }
        }
        return path;
    }

    private Vec3 fit(Vec3 position, Vec3 start) {
        double[] rises = {0.0D, 0.5D, 1.0D, 1.2D}; //step heights
        Vec3 fitted = null;
        for (int i = 0; i < rises.length && fitted == null; i++) {
            Vec3 raised = position.add(0.0D, rises[i], 0.0D);
            if (this.kirin.level().noCollision(this.kirin, this.kirin.getBoundingBox().move(raised.subtract(start)))) {
                fitted = raised;
            }
        }
        return fitted;
    }

    private void faceTowards(Vec3 position) {
        float yaw = (float) (Mth.atan2(position.z - this.kirin.getZ(), position.x - this.kirin.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        this.kirin.setYRot(yaw);
        this.kirin.setYBodyRot(yaw);
        this.kirin.setYHeadRot(yaw);
    }

    private void teleportFar(LivingEntity target, double maxDistance, double minDistance) {
        Vec3 spot = null;
        for (int pass = 0; pass < 2 && spot == null; pass++) { //quite inefficient
            for (int i = 0; i < 12 && spot == null; i++) {
                float angle = this.kirin.getRandom().nextFloat() * Mth.TWO_PI;
                double distance = maxDistance - (i / 4) * (maxDistance - minDistance) / 2.0D;
                Vec3 ground = this.findGround(target.position().add(Mth.cos(angle) * distance, 0.0D, Mth.sin(angle) * distance));
                if (ground != null && (pass == 1 || this.canSee(ground, target))) {
                    spot = ground;
                }
            }
        }
        if (spot != null) {
            this.kirin.teleportTo(spot.x, spot.y, spot.z);
            this.faceTowards(target.position());
        }
    }

    private boolean canSee(Vec3 spot, LivingEntity target) {
        Vec3 eye = spot.add(0.0D, this.kirin.getEyeHeight(), 0.0D);
        return this.kirin.level().clip(new ClipContext(eye, target.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.kirin)).getType() == HitResult.Type.MISS;
    }

    private void tickLightningCall(LivingEntity target) {
        this.timer++;
        this.lookAtTarget(target, 30.0F, 30.0F);
        this.kirin.getNavigation().stop();
        if (this.timer == 1) {
            this.kirin.setAnimationState(Kirin.LIGHTNING_CALL_ANIMATION);
        }
        this.tickStrikes(this.timer);
        if (this.timer >= 30) {
            this.kirin.setAnimationState(0);
            this.lightningCallCooldown = this.cooldown(120);
            this.teleportCooldown = 0;
            this.setState(0);
        }
    }

    private void tickStrikes(int time) {
        if (time == 1) {
            for (LivingEntity player : this.kirin.getLightningCallTargets()) {
                this.trackedPlayers.add(player);
                this.strikes.add(player.position());
            }
        }
        if (time > 1 && time <= 15) {
            for (int i = 0; i < this.strikes.size(); i++) {
                Vec3 strike = this.strikes.get(i);
                Vec3 toPlayer = this.trackedPlayers.get(i).position().subtract(strike);
                double trackSpeed = this.kirin.isInTameTrial() ? 0.5D : 0.24D; //it barely hits you anyways
                if (toPlayer.length() > trackSpeed) {
                    toPlayer = toPlayer.normalize().scale(trackSpeed);
                }
                this.strikes.set(i, strike.add(toPlayer));
            }
        }
        if (time == 15) {
            for (Vec3 strike : this.strikes) {
                this.kirin.lightningCall(strike);
            }
        }
        if (time == 18) {
            for (Vec3 strike : this.strikes) {
                this.kirin.lightningCallImpact(strike);
            }
            this.clearStrikes();
        }
    }

    private void tickLeap(LivingEntity target) {
        this.timer++;
        this.kirin.getNavigation().stop();
        this.lookAtTarget(target, 30.0F, 30.0F);
        if (this.timer == 1) {
            this.kirin.setAnimationState(Kirin.JUMP_START_ANIMATION);
            this.kirin.setNoGravity(true);
            this.leapStartY = this.kirin.getY();
            this.faceTowards(target.position());
        }
        if (this.timer == 11) {
            this.kirin.setAnimationState(Kirin.JUMP_FALL_ANIMATION);
        }
        double height = 0.0D;
        double forwardSpeed = 0.0D;
        if (this.timer > 5 && this.timer <= 17) {
            forwardSpeed = 0.25D;
            float rise = (this.timer - 5) / 12.0F;
            height = 9.5D * (1.0D - (1.0D - rise) * (1.0D - rise));
        } else if (this.timer > 17) {
            forwardSpeed = 0.1D;
            float fall = Math.min((this.timer - 17) / 14.0F, 1.0F);
            height = 9.5D - 3.5D * fall * fall;
        }
        Vec3 forward = Vec3.directionFromRotation(0.0F, this.kirin.getYRot()).scale(forwardSpeed);
        this.kirin.setDeltaMovement(forward.x, this.leapStartY + height - this.kirin.getY(), forward.z);
        if (this.timer >= 31) {
            this.kirin.setAnimationState(Kirin.AIR_WALK_ANIMATION);
            this.airAttack = 0;
            this.airAttackTimer = 0;
            this.airAttackUsed = false;
            this.airCircleSide = this.kirin.getRandom().nextBoolean() ? 1 : -1;
            this.setState(5);
        }
    }

    private void tickAirWalk(LivingEntity target) {
        this.timer++;
        this.kirin.getNavigation().stop();
        Vec3 fromTarget = this.kirin.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
        Vec3 outward = fromTarget.normalize();
        Vec3 around = new Vec3(-outward.z, 0.0D, outward.x).scale(this.airCircleSide);
        double distance = fromTarget.length();
        double correction = Mth.clamp((6.5D - distance) * 1.5D, -1.0D, 1.0D); //circling bullshit
        Vec3 move = around.add(outward.scale(correction)).normalize().scale(0.3D);
        if (distance < 5.0D) {
            move = outward.scale(0.4D);
        }
        if (move.lengthSqr() > 1.0E-4D) {
            float yaw = Mth.approachDegrees(this.kirin.getYRot(), (float) (Mth.atan2(move.z, move.x) * Mth.RAD_TO_DEG) - 90.0F, 20.0F);
            this.kirin.setYRot(yaw);
            this.kirin.setYBodyRot(yaw);
        }
        this.kirin.getLookControl().setLookAt(target, 30.0F, 30.0F);
        this.kirin.setDeltaMovement(move.x, -0.15D, move.z);
        if (this.timer == 10 && !this.airAttackUsed) {
            this.airAttackUsed = true;
            this.airAttackTimer = 0;
            this.airAttack = 1;
            this.kirin.setAnimationState(this.kirin.getRandom().nextBoolean() ? Kirin.LIGHTNING_BALL_ONE_ANIMATION : Kirin.LIGHTNING_BALL_TWO_ANIMATION);
        }
        if (this.airAttack != 0) {
            this.airAttackTimer++;
            int[] fireTimes = {11, 16, 21};
            for (int i = 0; i < fireTimes.length; i++) {
                if (this.airAttackTimer == fireTimes[i]) {
                    this.kirin.lightningBall(target, i);
                }
            }
            if (this.airAttackTimer >= 30) {
                this.airAttack = 0;
                this.kirin.setAnimationState(Kirin.AIR_WALK_ANIMATION);
            }
        }
        if ((this.kirin.onGround() && this.timer > 2) || this.timer >= 200) {
            this.kirin.setNoGravity(false);
            this.kirin.setAnimationState(0);
            this.airAttack = 0;
            this.leapCooldown = this.cooldown(200);
            this.teleportCooldown = Math.max(this.teleportCooldown, this.cooldown(20)); //so it doesnt weirdly teleport while lerping onto the ground
            this.setState(0);
        }
    }

    private void tickSlam(LivingEntity target) {
        this.timer++;
        this.kirin.getNavigation().stop();
        Vec3 toTarget = target.position().subtract(this.kirin.position()).multiply(1.0D, 0.0D, 1.0D);
        Vec3 forward = toTarget.lengthSqr() > 1.0E-4D ? toTarget.normalize() : Vec3.directionFromRotation(0.0F, this.kirin.getYRot());
        Vec3 left = new Vec3(forward.z, 0.0D, -forward.x);
        if (this.timer == 1) {
            this.kirin.setAnimationState(Kirin.FAST_JUMP_START_ANIMATION);
            this.kirin.setNoGravity(true);
            this.slamStartY = this.kirin.getY();
            this.slamFallSpeed = 0.0F;
            this.slamOrigin = this.kirin.position();
            this.slamSecondSide = this.kirin.getRandom().nextBoolean() ? 1 : -1;
            this.slamFirstGoal = this.slamOrigin.add(forward.scale(toTarget.length() * 0.5D)).add(left.scale(this.slamSecondSide * -6.0D));
        }
        if (this.timer == 2) {
            this.kirin.level().broadcastEntityEvent(this.kirin, Kirin.SLAM_STEP_EVENT);
        }
        if (this.timer == 5) {
            this.kirin.setAnimationState(Kirin.JUMP_FALL_ANIMATION);
        }
        if (this.timer == 12) {
            this.kirin.setAnimationState(this.slamSecondSide > 0 ? Kirin.JUMP_MIDAIR_LEFT_ANIMATION : Kirin.JUMP_MIDAIR_RIGHT_ANIMATION);
        }
        if (this.timer == 13) {
            this.slamSecondStart = this.kirin.position();
            this.kirin.level().broadcastEntityEvent(this.kirin, Kirin.SLAM_STEP_EVENT);
        }
        if (this.timer == 18) {
            this.kirin.setAnimationState(Kirin.FAST_SLAM_START_ANIMATION);
        }
        if (this.timer == 30) {
            this.kirin.setAnimationState(Kirin.SLAM_ANIMATION);
        }
        if (this.timer < 28) { //bullshit for tracking
            this.lookAtTarget(target, 30.0F, 30.0F);
            this.faceTowards(target.position());
            Vec3 drift = Vec3.ZERO;
            if (this.timer > 1 && this.timer <= 13) {
                float progress = (this.timer - 1) / 12.0F;
                Vec3 desired = this.slamOrigin.lerp(this.slamFirstGoal, progress);
                drift = desired.subtract(this.kirin.position());
            } else if (this.timer > 13 && this.timer <= 18) {
                float progress = (this.timer - 13) / 5.0F;
                Vec3 desired = this.slamSecondStart.lerp(target.position(), this.easeOut(progress)).add(left.scale(this.slamSecondSide * Mth.sin(progress * Mth.PI) * 3.0D));
                drift = desired.subtract(this.kirin.position());
            } else if (this.timer > 18) {
                drift = toTarget.normalize().scale(Math.min(0.45D, toTarget.length()));
            }
            drift = drift.multiply(1.0D, 0.0D, 1.0D);
            if (drift.length() > 2.5D) {
                drift = drift.normalize().scale(2.5D);
            }
            this.kirin.setDeltaMovement(drift.x, this.slamStartY + this.slamHeight(this.timer * 32.0D / 13.0D) - this.kirin.getY(), drift.z);
        } else {
            this.slamFallSpeed = Math.min(this.slamFallSpeed + 0.25F, 2.5F);
            Vec3 drift = toTarget.normalize().scale(Math.min(0.1D, toTarget.length()));
            this.kirin.setDeltaMovement(drift.x, -0.2D - this.slamFallSpeed, drift.z);
            if (this.kirin.onGround() || this.timer >= 100) {
                this.kirin.setNoGravity(false);
                this.kirin.setAnimationState(Kirin.SLAM_END_ANIMATION);
                this.kirin.slamImpact();
                this.punishHealth = this.kirin.getHealth();
                this.setState(7);
            }
        }
    }

    private float easeOut(float progress) {
        float inverse = 1.0F - progress;
        return 1.0F - inverse * inverse * inverse;
    }

    private double slamHeight(double time) {
        double height = 0.0D;
        if (time > 3 && time <= 15) {
            double air = time - 3;
            height = 1.833D * air - 0.0764D * air * air;
        } else if (time > 15 && time <= 32) {
            double air = time - 15;
            height = 11.0D - 0.0329D * air * air;
        } else if (time > 32 && time <= 44) {
            double air = time - 32;
            height = 1.5D + Kirin.slamRise(air);
        } else if (time > 44) {
            double air = time - 44;
            height = 11.0D - 0.001D * air * air;
        }
        return height;
    }

    private void tickSlamEnd() {
        this.timer++;
        this.kirin.getNavigation().stop();
        this.kirin.setDeltaMovement(0.0D, this.kirin.getDeltaMovement().y, 0.0D);
        if (this.wasPunished()) {
            this.slamCooldown = this.cooldown(80);
            this.retreat();
        } else if (this.timer >= (this.kirin.isInTameTrial() ? 10 : 20)) {
            this.kirin.setAnimationState(0);
            this.slamCooldown = this.cooldown(80);
            this.teleportCooldown = 0;
            this.setState(0);
        }
    }

    private void teleportNear(LivingEntity target) {
        Vec3 forward = Vec3.directionFromRotation(0.0F, target.getYHeadRot());
        Vec3 side = new Vec3(-forward.z, 0.0D, forward.x);
        Vec3[] directions = {forward.reverse(), side, side.reverse()};
        int first = this.kirin.getRandom().nextInt(directions.length);
        boolean found = false;
        for (int i = 0; i < directions.length * 3 && !found; i++) {
            Vec3 direction = directions[(first + i) % directions.length];
            double distance = 6.0D - (i / directions.length) * 1.5D;
            Vec3 spot = this.findGround(target.position().add(direction.scale(distance)));
            if (spot != null) {
                this.kirin.teleportTo(spot.x, spot.y, spot.z);
                float yaw = (float) (Mth.atan2(target.getZ() - spot.z, target.getX() - spot.x) * Mth.RAD_TO_DEG) - 90.0F;
                this.kirin.setYRot(yaw);
                this.kirin.setYBodyRot(yaw);
                this.kirin.setYHeadRot(yaw);
                found = true;
            }
        }
    }

    private Vec3 findGround(Vec3 position) {
        BlockPos start = BlockPos.containing(position.x, position.y + 3.0D, position.z);
        Vec3 ground = null;
        for (int i = 0; i <= 7 && ground == null; i++) {
            BlockPos pos = start.below(i);
            Vec3 spot = new Vec3(position.x, pos.getY(), position.z);
            boolean solidBelow = this.kirin.level().getBlockState(pos.below()).isFaceSturdy(this.kirin.level(), pos.below(), Direction.UP);
            boolean clear = this.kirin.level().noCollision(this.kirin, this.kirin.getBoundingBox().move(spot.subtract(this.kirin.position())));
            boolean dry = this.kirin.level().getFluidState(pos).isEmpty();
            if (solidBelow && clear && dry) {
                ground = spot;
            }
        }
        return ground;
    }

    private void clearStrikes() {
        this.trackedPlayers.clear();
        this.strikes.clear();
    }

    private void setState(int state) {
        this.attackState = state;
        this.timer = 0;
    }
}