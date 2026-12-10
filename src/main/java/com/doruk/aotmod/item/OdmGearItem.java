package com.doruk.aotmod.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public class OdmGearItem extends Item {
    private static final double MAX_HOOK_DISTANCE = 65.0;

    public OdmGearItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (activateHook(world, user, stack)) {
            return TypedActionResult.success(stack);
        }
        return TypedActionResult.pass(stack);
    }

    public static boolean activateHook(World world, PlayerEntity user, ItemStack stack) {
        if (stack.getDamage() >= stack.getMaxDamage() - 1) {
            return false; // Gaz bitti
        }

        Vec3d start = user.getEyePos();
        Vec3d look = user.getRotationVec(1.0F);
        Vec3d end = start.add(look.multiply(MAX_HOOK_DISTANCE));

        BlockHitResult hit = world.raycast(new RaycastContext(
                start, end,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                user
        ));

        if (hit.getType() == HitResult.Type.BLOCK) {
            Vec3d target = hit.getPos();
            Vec3d pullVector = target.subtract(user.getPos()).normalize();

            double speed = user.isSneaking() ? 2.4 : 1.75;
            Vec3d velocity = pullVector.multiply(speed).add(0, 0.35, 0);

            user.setVelocity(velocity);
            user.velocityModified = true;
            user.fallDistance = 0.0F;

            if (!world.isClient && world instanceof ServerWorld serverWorld) {
                spawnHookTrail(serverWorld, start, target);
                serverWorld.spawnParticles(ParticleTypes.CLOUD,
                        user.getX(), user.getY() + 1.0, user.getZ(),
                        12, 0.2, 0.2, 0.2, 0.08);

                world.playSound(null, user.getBlockPos(),
                        SoundEvents.ENTITY_FISHING_BOBBER_THROW,
                        SoundCategory.PLAYERS, 1.0F, 1.4F);
                world.playSound(null, user.getBlockPos(),
                        SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH,
                        SoundCategory.PLAYERS, 0.6F, 1.8F);

                if (!user.getAbilities().creativeMode) {
                    stack.setDamage(stack.getDamage() + 1);
                }
            }
            return true;
        }
        return false;
    }

    private static void spawnHookTrail(ServerWorld world, Vec3d start, Vec3d end) {
        double distance = start.distanceTo(end);
        Vec3d step = end.subtract(start).normalize();
        for (double d = 1.0; d < distance; d += 0.8) {
            Vec3d pos = start.add(step.multiply(d));
            world.spawnParticles(ParticleTypes.CRIT, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
        }
    }
}
